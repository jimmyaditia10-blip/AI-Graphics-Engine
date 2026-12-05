package com.aigraphics.engine;

import android.graphics.Bitmap;
import android.graphics.Color;

/** Memory-conscious conventional image pipeline. This is not a neural network. */
public final class ImageProcessor {
    private ImageProcessor() {}

    public static Bitmap resizeAndSharpen(Bitmap source, float scale, int maxDimension, float strength) {
        if (source == null) throw new IllegalArgumentException("Source image is null");
        if (scale < 1.0f || scale > 2.0f) throw new IllegalArgumentException("Scale must be 1.0–2.0");
        int sw = source.getWidth(), sh = source.getHeight();
        float factor = Math.min(scale, Math.min((float) maxDimension / sw, (float) maxDimension / sh));
        int width = Math.max(1, Math.round(sw * factor));
        int height = Math.max(1, Math.round(sh * factor));
        Bitmap scaled = (width == sw && height == sh) ? source : Bitmap.createScaledBitmap(source, width, height, true);
        if (strength <= 0f) return scaled;
        Bitmap output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        int[] above = new int[width], current = new int[width], below = new int[width];
        scaled.getPixels(current, 0, width, 0, 0, width, 1);
        if (height > 1) scaled.getPixels(below, 0, width, 0, 1, width, 1);
        int[] result = new int[width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int c = current[x];
                if (x == 0 || x == width - 1 || y == 0 || y == height - 1) {
                    result[x] = c;
                    continue;
                }
                int l = current[x - 1], r = current[x + 1], u = above[x], d = below[x];
                int red = sharpenChannel(Color.red(c), Color.red(l), Color.red(r), Color.red(u), Color.red(d), strength);
                int green = sharpenChannel(Color.green(c), Color.green(l), Color.green(r), Color.green(u), Color.green(d), strength);
                int blue = sharpenChannel(Color.blue(c), Color.blue(l), Color.blue(r), Color.blue(u), Color.blue(d), strength);
                result[x] = Color.argb(Color.alpha(c), red, green, blue);
            }
            output.setPixels(result, 0, width, 0, y, width, 1);
            if (y + 1 < height) {
                int[] tmp = above; above = current; current = below; below = tmp;
                if (y + 2 < height) scaled.getPixels(below, 0, width, 0, y + 2, width, 1);
            }
        }
        if (scaled != source) scaled.recycle();
        return output;
    }

    private static int sharpenChannel(int center, int left, int right, int up, int down, float strength) {
        int value = Math.round(center + strength * (4 * center - left - right - up - down));
        return Math.max(0, Math.min(255, value));
    }
}
