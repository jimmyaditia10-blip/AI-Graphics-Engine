package com.aigraphics.engine;

import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.content.ContentResolver;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import org.tensorflow.lite.Interpreter;

/** Runs a user-supplied TFLite SR model with NHWC float RGB input/output. */
public final class AiSuperResolution implements AutoCloseable {
    private final Interpreter interpreter;
    private final int inH, inW, outH, outW;

    public AiSuperResolution(Context context, Uri modelUri) throws Exception {
        File modelFile = new File(context.getCacheDir(), "sr_model.tflite");
        ContentResolver resolver = context.getContentResolver();
        try (InputStream in = resolver.openInputStream(modelUri); FileOutputStream out = new FileOutputStream(modelFile)) {
            if (in == null) throw new IllegalArgumentException("Cannot read model file");
            byte[] buffer = new byte[64 * 1024]; int n; long total = 0;
            while ((n = in.read(buffer)) != -1) {
                total += n;
                if (total > 512L * 1024L * 1024L) throw new IllegalArgumentException("Model file exceeds 512 MB limit");
                out.write(buffer, 0, n);
            }
        }
        Interpreter.Options options = new Interpreter.Options().setNumThreads(Math.max(2, Runtime.getRuntime().availableProcessors() / 2));
        interpreter = new Interpreter(modelFile, options);
        int[] input = interpreter.getInputTensor(0).shape();
        int[] output = interpreter.getOutputTensor(0).shape();
        if (input.length != 4 || output.length != 4 || input[0] != 1 || output[0] != 1 || input[3] != 3 || output[3] != 3)
            throw new IllegalArgumentException("Model must use [1,H,W,3] NHWC RGB tensors");
        inH = input[1]; inW = input[2]; outH = output[1]; outW = output[2];
        if (inH < 1 || inW < 1 || (long) inH * inW > 2_097_152L || outH < inH || outW < inW || (long)outH * outW > 4_194_304L)
            throw new IllegalArgumentException("Unsupported SR model dimensions (input max 2 MP, output max 4 MP)");
        if (interpreter.getInputTensor(0).dataType() != org.tensorflow.lite.DataType.FLOAT32 || interpreter.getOutputTensor(0).dataType() != org.tensorflow.lite.DataType.FLOAT32)
            throw new IllegalArgumentException("Model input and output must be float32");
    }

    public Bitmap run(Bitmap source) {
        Bitmap scaled = Bitmap.createScaledBitmap(source, inW, inH, true);
        ByteBuffer input = ByteBuffer.allocateDirect(inW * inH * 3 * 4).order(ByteOrder.nativeOrder());
        int[] pixels = new int[inW * inH]; scaled.getPixels(pixels, 0, inW, 0, 0, inW, inH);
        for (int c : pixels) { input.putFloat(((c >> 16) & 255) / 255f); input.putFloat(((c >> 8) & 255) / 255f); input.putFloat((c & 255) / 255f); }
        if (scaled != source) scaled.recycle();
        input.rewind();
        ByteBuffer output = ByteBuffer.allocateDirect(outW * outH * 3 * 4).order(ByteOrder.nativeOrder());
        interpreter.run(input, output); output.rewind();
        Bitmap result = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888);
        int[] outPixels = new int[outW * outH];
        for (int i = 0; i < outPixels.length; i++) {
            int r = Math.round(clamp(output.getFloat()) * 255f), g = Math.round(clamp(output.getFloat()) * 255f), b = Math.round(clamp(output.getFloat()) * 255f);
            outPixels[i] = 0xff000000 | (r << 16) | (g << 8) | b;
        }
        result.setPixels(outPixels, 0, outW, 0, 0, outW, outH);
        return result;
    }
    private static float clamp(float v) { return Math.max(0f, Math.min(1f, v)); }
    @Override public void close() { interpreter.close(); }
}
