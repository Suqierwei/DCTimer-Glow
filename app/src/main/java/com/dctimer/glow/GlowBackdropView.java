package com.dctimer.glow;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.widget.FrameLayout;
import android.widget.ImageView;
import java.io.InputStream;
import java.io.IOException;

/** Two layers derived from the same static illustration. Resize the image matrix, not the bitmap. */
public final class GlowBackdropView extends FrameLayout {
    private final ImageView sky, portrait;
    private int current = -1;
    private Bitmap scene;
    private final Matrix placement = new Matrix();

    public GlowBackdropView(Context ctx) {
        super(ctx);
        sky = new ImageView(ctx);
        sky.setScaleType(ImageView.ScaleType.FIT_XY);
        portrait = new ImageView(ctx);
        portrait.setScaleType(ImageView.ScaleType.MATRIX);
        addView(sky, new LayoutParams(-1,-1));
        addView(portrait, new LayoutParams(-1,-1));
    }

    static Bitmap decode(Context context, String path) {
        try (InputStream in = context.getAssets().open(path)) {
            Bitmap pic = BitmapFactory.decodeStream(in);
            if (pic != null) pic.setDensity(Bitmap.DENSITY_NONE);
            return pic;
        } catch (IOException | OutOfMemoryError ignored) { return null; }
    }

    public void setPreset(int id) {
        if (id == current) return;
        GlowSet set = GlowSet.of(id);
        current = set.id;
        setBackgroundColor(set.paper);
        sky.setImageBitmap(id == 0 ? null : decode(getContext(),set.art("sky")));
        scene = id == 0 ? null : decode(getContext(),set.art("scene"));
        if (id != 0 && scene == null) scene = decode(getContext(),set.art("cover"));
        portrait.setImageBitmap(scene);
        place(getWidth(),getHeight());
    }

    @Override protected void onSizeChanged(int w,int h,int oldW,int oldH) {
        super.onSizeChanged(w,h,oldW,oldH);
        place(w,h);
    }

    private void place(int w,int h) {
        if (scene == null || w < 1 || h < 1) return;
        float scale = Math.min(h/(float)scene.getHeight(), w*1.12f/scene.getWidth());
        float spare = w - scene.getWidth()*scale;
        placement.setScale(scale,scale);
        placement.postTranslate(w>h ? spare : spare*.5f,h-scene.getHeight()*scale);
        portrait.setImageMatrix(placement);
    }
}
