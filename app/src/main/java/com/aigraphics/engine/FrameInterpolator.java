package com.aigraphics.engine;

import android.graphics.Bitmap;

/** Low-memory temporal midpoint blend. This is not optical flow or neural frame generation. */
public final class FrameInterpolator {
    private static final int MAX_SIDE = 1280;
    private FrameInterpolator() {}

    public static Bitmap midpoint(Bitmap a, Bitmap b) {
        if (a == null || b == null || a.isRecycled() || b.isRecycled())
            throw new IllegalArgumentException("Two valid frames are required");
        int sourceW = Math.min(a.getWidth(), b.getWidth());
        int sourceH = Math.min(a.getHeight(), b.getHeight());
        float scale = Math.min(1f, Math.min((float) MAX_SIDE / sourceW, (float) MAX_SIDE / sourceH));
        int w = Math.max(1, Math.round(sourceW * scale));
        int h = Math.max(1, Math.round(sourceH * scale));
        Bitmap aa = Bitmap.createScaledBitmap(a, w, h, true);
        Bitmap bb = Bitmap.createScaledBitmap(b, w, h, true);
        Bitmap result = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        int[] pa = new int[w], pb = new int[w], po = new int[w];
        try {
            for (int y = 0; y < h; y++) {
                aa.getPixels(pa, 0, w, 0, y, w, 1);
                bb.getPixels(pb, 0, w, 0, y, w, 1);
                for (int x = 0; x < w; x++) {
                    int ca = pa[x], cb = pb[x];
                    int alpha = (((ca >>> 24) & 255) + ((cb >>> 24) & 255)) >>> 1;
                    int red = ((((ca >>> 16) & 255) + ((cb >>> 16) & 255)) >>> 1);
                    int green = ((((ca >>> 8) & 255) + ((cb >>> 8) & 255)) >>> 1);
                    int blue = (((ca & 255) + (cb & 255)) >>> 1);
                    po[x] = (alpha << 24) | (red << 16) | (green << 8) | blue;
                }
                result.setPixels(po, 0, w, 0, y, w, 1);
            }
            return result;
        } catch (RuntimeException e) {
            result.recycle();
            throw e;
        } finally {
            if (aa != a && !aa.isRecycled()) aa.recycle();
            if (bb != b && !bb.isRecycled()) bb.recycle();
        }
    }
}
