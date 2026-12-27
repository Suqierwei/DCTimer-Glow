package com.dctimer.glow;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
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

    @Override protected void dispatchDraw(Canvas canvas) {
        super.dispatchDraw(canvas);
        if (current > 0 && current < GlowTheme.PRESET_COUNT) drawThemeSkin(canvas, GlowSet.of(current));
    }

    /**
     * Lightweight per-set interface ornament. It is painted behind the timer
     * text and controls, giving each art movement its own frame language
     * without replacing the native touch surface. Original Sunburst sets use
     * skin 0 and remain unchanged.
     */
    private void drawThemeSkin(Canvas canvas, GlowSet set) {
        if (set.skin == 0) return;
        int w = getWidth(), h = getHeight();
        if (w < 2 || h < 2) return;
        float unit = Math.min(w, h) / 360f;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        int a = set.accent, hi = set.highlight;
        float cx = w * .5f, cy = h * (h > w ? .31f : .42f);
        float rx = w * (h > w ? .33f : .16f);
        switch (set.skin) {
            case 1: { // orbit sigils around the reading field
                p.setColor(withAlpha(a, 46)); p.setStrokeWidth(unit * 1.1f);
                canvas.drawArc(new RectF(cx-rx, cy-rx*.72f, cx+rx, cy+rx*.72f), 200, 140, false, p);
                canvas.drawArc(new RectF(cx-rx*.86f, cy-rx*.6f, cx+rx*.86f, cy+rx*.6f), 20, 140, true, p);
                p.setColor(withAlpha(hi, 92));
                canvas.drawCircle(cx+rx, cy, unit*2.1f, p);
                canvas.drawCircle(cx-rx*.86f, cy-rx*.25f, unit*1.4f, p);
                break;
            }
            case 2: { // rain-noir diagonal rules
                p.setStrokeWidth(unit * 1.2f);
                for (int i = 0; i < 5; i++) {
                    p.setColor(withAlpha(i == 1 ? hi : a, i == 1 ? 74 : 44));
                    float y = h*.055f + i*unit*5.5f;
                    canvas.drawLine(w*.07f, y, w*.42f, y - h*.028f, p);
                }
                p.setColor(withAlpha(a, 82)); p.setStrokeWidth(unit*1.5f);
                canvas.drawLine(w*.06f, h*.14f, w*.06f, h*.07f, p);
                canvas.drawLine(w*.06f, h*.07f, w*.18f, h*.07f, p);
                break;
            }
            case 3: { // cinnabar seal + slanted brush rule
                float sx = w - unit*35, sy = h*.075f, s = unit*17;
                p.setColor(withAlpha(a, 112)); p.setStrokeWidth(unit*1.7f);
                canvas.drawRoundRect(new RectF(sx, sy, sx+s, sy+s), unit*3, unit*3, p);
                canvas.drawLine(sx+s*.23f, sy+s*.34f, sx+s*.77f, sy+s*.34f, p);
                canvas.drawLine(sx+s*.52f, sy+s*.22f, sx+s*.52f, sy+s*.78f, p);
                canvas.drawLine(w*.08f, h*.116f, w*.32f, h*.108f, p);
                p.setColor(withAlpha(hi, 80)); p.setStrokeWidth(unit*.8f);
                canvas.drawLine(w*.08f, h*.124f, w*.25f, h*.118f, p);
                break;
            }
            case 4: { // leafy frame around the reading field
                p.setColor(withAlpha(a, 54)); p.setStrokeWidth(unit*1.15f);
                canvas.drawArc(new RectF(cx-rx*1.06f, cy-rx*.82f, cx+rx*1.06f, cy+rx*.82f), 195, 70, false, p);
                canvas.drawArc(new RectF(cx-rx*1.06f, cy-rx*.82f, cx+rx*1.06f, cy+rx*.82f), 275, 70, false, p);
                p.setColor(withAlpha(hi, 98));
                for (int i = 0; i < 4; i++) {
                    float x = cx-rx*.82f + i*rx*.54f, y = cy + rx*.77f;
                    canvas.drawCircle(x, y, unit*1.6f, p);
                }
                break;
            }
            case 5: { // celestial orbit and star points
                p.setColor(withAlpha(a, 45)); p.setStrokeWidth(unit*.9f);
                canvas.drawOval(new RectF(cx-rx*1.25f, cy-rx*.3f, cx+rx*1.25f, cy+rx*.3f), p);
                canvas.save(); canvas.rotate(-26, cx, cy);
                p.setColor(withAlpha(hi, 80)); p.setStrokeWidth(unit*1.1f);
                canvas.drawOval(new RectF(cx-rx*1.13f, cy-rx*.34f, cx+rx*1.13f, cy+rx*.34f), p);
                canvas.restore();
                p.setColor(withAlpha(hi, 118));
                canvas.drawCircle(cx-rx*1.13f, cy, unit*1.8f, p);
                break;
            }
            case 6: { // tide lines under the reading field
                p.setColor(withAlpha(a, 48)); p.setStrokeWidth(unit*1.2f);
                Path wave = new Path();
                float y = cy + rx*.76f;
                wave.moveTo(w*.05f, y);
                for (int i = 0; i < 4; i++) {
                    float x = w*.05f + i*w*.225f;
                    wave.quadTo(x + w*.112f, y - rx*.16f, x + w*.225f, y);
                }
                canvas.drawPath(wave, p);
                p.setColor(withAlpha(hi, 86));
                canvas.drawCircle(cx + rx, cy - rx*.4f, unit*2.1f, p);
                canvas.drawCircle(cx - rx*1.1f, cy + rx*.42f, unit*1.25f, p);
                break;
            }
            case 7: { // Gothic pointed tracery
                p.setColor(withAlpha(a, 58)); p.setStrokeWidth(unit*1.4f);
                Path arch = new Path();
                arch.moveTo(cx, cy - rx*.7f);
                arch.quadTo(cx - rx*.42f, cy - rx*.4f, cx - rx, cy + rx*.42f);
                arch.lineTo(cx - rx, cy + rx*.76f);
                arch.lineTo(cx + rx, cy + rx*.76f);
                arch.lineTo(cx + rx, cy + rx*.42f);
                arch.quadTo(cx + rx*.42f, cy - rx*.4f, cx, cy - rx*.7f);
                canvas.drawPath(arch, p);
                p.setColor(withAlpha(hi, 88)); p.setStrokeWidth(unit*.85f);
                canvas.drawLine(cx, cy - rx*.53f, cx, cy + rx*.58f, p);
                canvas.drawCircle(cx - rx*.68f, cy + rx*.42f, unit*2f, p);
                canvas.drawCircle(cx + rx*.68f, cy + rx*.42f, unit*2f, p);
                break;
            }
            case 8: { // notebook grid and sticker tabs
                p.setStrokeWidth(unit*.55f); p.setColor(withAlpha(a, 26));
                for (int i = 1; i < 12; i++) {
                    float x = w * i / 12f;
                    canvas.drawLine(x, h*.045f, x, h*.57f, p);
                }
                for (int i = 1; i < 8; i++) {
                    float y = h * i / 14f;
                    canvas.drawLine(w*.04f, y, w*.96f, y, p);
                }
                p.setColor(withAlpha(hi, 118)); p.setStrokeWidth(unit*1.1f);
                canvas.drawRoundRect(new RectF(w*.065f, h*.08f, w*.23f, h*.095f), unit*2, unit*2, p);
                canvas.drawRoundRect(new RectF(w*.76f, h*.07f, w*.93f, h*.082f), unit*2, unit*2, p);
                break;
            }
            case 9: { // HUD corner brackets + scan bar
                p.setColor(withAlpha(a, 104)); p.setStrokeWidth(unit*1.8f);
                float m = w*.065f, len = w*.075f, top = h*.085f, bottom = h*.18f;
                canvas.drawLine(m, top+len, m, top, p); canvas.drawLine(m, top, m+len, top, p);
                canvas.drawLine(w-m, top+len, w-m, top, p); canvas.drawLine(w-m, top, w-m-len, top, p);
                canvas.drawLine(m, bottom-len*.45f, m, bottom, p); canvas.drawLine(m, bottom, m+len*.55f, bottom, p);
                p.setColor(withAlpha(hi, 95)); p.setStrokeWidth(unit*.95f);
                canvas.drawLine(cx-rx*.5f, top, cx+rx*.5f, top, p);
                for (int i = 0; i < 4; i++) canvas.drawRect(cx+rx*.5f + i*unit*5f, top-unit, cx+rx*.5f + i*unit*5f + unit*2.4f, top+unit, p);
                break;
            }
            case 10: { // candy bubbles around reading field
                p.setColor(withAlpha(a, 52)); p.setStrokeWidth(unit*1.1f);
                for (int i = 0; i < 7; i++) {
                    double ang = Math.PI * (1.08 + i * .13);
                    canvas.drawCircle(cx + (float)Math.cos(ang)*rx*1.03f, cy + (float)Math.sin(ang)*rx*.66f, unit*(1.4f + (i%2)*1.0f), p);
                }
                p.setColor(withAlpha(hi, 95));
                canvas.drawCircle(cx - rx*.98f, cy - rx*.34f, unit*1.8f, p);
                canvas.drawCircle(cx + rx*.94f, cy + rx*.1f, unit*2.3f, p);
                break;
            }
            case 11: { // comic speed lines + slanted band
                p.setStrokeWidth(unit*.75f);
                for (int i = 0; i < 10; i++) {
                    p.setColor(withAlpha(i%3 == 0 ? hi : a, i%3 == 0 ? 82 : 40));
                    float y = h*.075f + i*unit*4.2f;
                    canvas.drawLine(w*.04f, y + unit*6f, w*.48f, y - unit*2.5f, p);
                }
                p.setStrokeWidth(unit*2.4f); p.setColor(withAlpha(hi, 76));
                canvas.drawLine(w*.56f, h*.068f, w*.94f, h*.062f, p);
                p.setStrokeWidth(unit*.8f); p.setColor(withAlpha(a, 100));
                canvas.drawLine(w*.58f, h*.076f, w*.86f, h*.071f, p);
                break;
            }
            default:
                break;
        }
    }

    private static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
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
