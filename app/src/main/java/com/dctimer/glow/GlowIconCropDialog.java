package com.dctimer.glow;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.dctimer.util.BackgroundCrop;
import com.dctimer.util.Utils;

/**
 * 1:1 icon cropper with drag + pinch zoom. Only Apply writes the cropped PNG;
 * Cancel leaves the previous icon untouched.
 */
public class GlowIconCropDialog extends Dialog {
    public interface OnIconSavedListener { void onIconSaved(Bitmap icon); }

    private static final int OUTPUT_SIZE = 512;
    private final Uri uri;
    private final OnIconSavedListener listener;
    private final BackgroundCrop crop = new BackgroundCrop(0.5f, 0.5f, 1f);
    private Bitmap source;
    private Preview preview;
    private Button applyButton;
    private TextView hint;

    public GlowIconCropDialog(Context context, Uri uri, OnIconSavedListener listener) {
        super(context);
        this.uri = uri;
        this.listener = listener;
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        if (getWindow() != null) {
            getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        float d = getContext().getResources().getDisplayMetrics().density;
        LinearLayout root = new LinearLayout(getContext());
        root.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable card = new GradientDrawable();
        card.setColor(0xFFFFF7FC);
        card.setCornerRadius(24 * d);
        card.setStroke(Math.round(d), 0x33FF7EB6);
        root.setBackgroundDrawable(card);
        int pad = Math.round(20 * d);
        root.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(getContext());
        title.setText("✂  裁切应用图标");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        title.setTextColor(0xFF4A2A57);
        title.setTypeface(GlowTheme.typeface(getContext(), GlowTheme.FONT_ZCOOL));
        root.addView(title);

        hint = new TextView(getContext());
        hint.setText("正在读取图片…");
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        hint.setTextColor(0xFF796680);
        hint.setPadding(0, Math.round(6 * d), 0, Math.round(12 * d));
        root.addView(hint);

        preview = new Preview(getContext());
        preview.setContentDescription("图标裁切预览，可拖动和双指缩放");
        root.addView(preview, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView tip = new TextView(getContext());
        tip.setText("单指拖动调整位置 · 双指捏合缩放 · 圆角预览即桌面图标形状");
        tip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tip.setTextColor(0xFF8E7B95);
        tip.setPadding(0, Math.round(8 * d), 0, Math.round(10 * d));
        root.addView(tip);

        LinearLayout buttons = new LinearLayout(getContext());
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        addButton(buttons, "取消", 0xFF8E7B95, v -> dismiss());
        addButton(buttons, "重置", 0xFF7C6BA8, v -> {
            crop.centerX = 0.5f;
            crop.centerY = 0.5f;
            crop.zoom = 1f;
            preview.invalidate();
        });
        applyButton = addButton(buttons, "保存图标", 0xFFFF6FAE, v -> saveIcon());
        applyButton.setEnabled(false);
        root.addView(buttons);
        setContentView(root);
        if(com.dctimer.activity.ListGlass.on(root)){
            root.setBackgroundColor(0x00000000);
            com.dctimer.activity.GlassDialogBuilder.attach(this);
        }
        setOnDismissListener(dialog -> {
            if (source != null) {
                source.recycle();
                source = null;
            }
        });

        new Thread(() -> {
            Bitmap loaded = null;
            try {
                loaded = Utils.loadBackgroundSource(getContext(), uri.toString(), "");
            } catch (Exception | OutOfMemoryError ignored) {
            }
            final Bitmap result = loaded;
            new Handler(Looper.getMainLooper()).post(() -> {
                if (!isShowing()) {
                    if (result != null) result.recycle();
                    return;
                }
                source = result;
                boolean ok = result != null;
                applyButton.setEnabled(ok);
                applyButton.setAlpha(ok ? 1f : 0.45f);
                hint.setText(ok ? "拖动取景框中的图片，选出你喜欢的头像吧 ✨" : "图片读取失败，请换一张试试");
                preview.invalidate();
            });
        }, "glow-icon-loader").start();
    }

    private Button addButton(LinearLayout row, String label, int color, View.OnClickListener click) {
        Button button = new Button(getContext());
        button.setText(label);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        button.setTextColor(color);
        button.setAllCaps(false);
        button.setBackgroundDrawable(null);
        button.setOnClickListener(click);
        row.addView(button, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return button;
    }

    private void saveIcon() {
        if (source == null) return;
        try {
            Bitmap output = Bitmap.createBitmap(OUTPUT_SIZE, OUTPUT_SIZE, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(output);
            float[] bounds = crop.bounds(source.getWidth(), source.getHeight(), OUTPUT_SIZE, OUTPUT_SIZE);
            Matrix matrix = new Matrix();
            matrix.setRectToRect(new RectF(bounds[0], bounds[1], bounds[2], bounds[3]),
                    new RectF(0, 0, OUTPUT_SIZE, OUTPUT_SIZE), Matrix.ScaleToFit.FILL);
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            canvas.drawBitmap(source, matrix, paint);
            if (!GlowIconManager.save(getContext(), output)) {
                Toast.makeText(getContext(), "图标保存失败，请检查存储空间", Toast.LENGTH_SHORT).show();
                output.recycle();
                return;
            }
            GlowTheme.customIcon = true;
            if (listener != null) listener.onIconSaved(output);
            dismiss();
        } catch (Exception | OutOfMemoryError error) {
            Toast.makeText(getContext(), "裁切失败，请换一张小一点的图片", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void show() {
        super.show();
        if (getWindow() != null) {
            getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private class Preview extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final RectF viewport = new RectF();
        private final RectF guideRect = new RectF();
        private final Path clip = new Path();
        private final ScaleGestureDetector scaleDetector;
        private float lastX, lastY;
        private boolean dragging;

        Preview(Context context) {
            super(context);
            scaleDetector = new ScaleGestureDetector(context, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                @Override
                public boolean onScale(ScaleGestureDetector detector) {
                    if (source == null || viewport.isEmpty()) return false;
                    crop.scale(detector.getScaleFactor(),
                            (detector.getFocusX() - viewport.left) / viewport.width(),
                            (detector.getFocusY() - viewport.top) / viewport.height(),
                            source.getWidth(), source.getHeight(), viewport.width(), viewport.height());
                    invalidate();
                    return true;
                }
            });
            setPadding(0, 0, 0, 0);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int width = MeasureSpec.getSize(widthMeasureSpec);
            if (width <= 0) width = Math.round(280 * getResources().getDisplayMetrics().density);
            int height = width;
            int maxHeight = Math.round(getResources().getDisplayMetrics().heightPixels * 0.52f);
            if (height > maxHeight) {
                height = maxHeight;
                width = height;
            }
            setMeasuredDimension(width, height);
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            int size = Math.min(w, h);
            float left = (w - size) / 2f;
            float top = (h - size) / 2f;
            viewport.set(left, top, left + size, top + size);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float d = getResources().getDisplayMetrics().density;
            float radius = viewport.width() * 0.22f;
            // Pastel tile behind the preview.
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0xFFF2E6FF);
            canvas.drawRoundRect(viewport, radius, radius, paint);
            if (source == null || viewport.isEmpty()) return;
            canvas.save();
            clip.reset();
            clip.addRoundRect(viewport, radius, radius, Path.Direction.CW);
            canvas.clipPath(clip);
            float[] b = crop.bounds(source.getWidth(), source.getHeight(), viewport.width(), viewport.height());
            Matrix matrix = new Matrix();
            matrix.setRectToRect(new RectF(b[0], b[1], b[2], b[3]), viewport, Matrix.ScaleToFit.FILL);
            canvas.drawBitmap(source, matrix, paint);
            canvas.restore();

            // Rounded-square outline + soft circle hint (launcher masks vary).
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(2f, 2f * d));
            paint.setColor(0x99FF7EB6);
            canvas.drawRoundRect(viewport, radius, radius, paint);
            paint.setStrokeWidth(Math.max(1f, d));
            paint.setColor(0x55FFFFFF);
            float inset = viewport.width() * 0.06f;
            guideRect.set(viewport.left + inset, viewport.top + inset,
                    viewport.right - inset, viewport.bottom - inset);
            canvas.drawOval(guideRect, paint);
            paint.setStyle(Paint.Style.FILL);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (source == null || viewport.isEmpty()) return true;
            scaleDetector.onTouchEvent(event);
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    dragging = viewport.contains(event.getX(), event.getY());
                    lastX = event.getX();
                    lastY = event.getY();
                    break;
                case MotionEvent.ACTION_MOVE:
                    if (dragging && event.getPointerCount() == 1 && !scaleDetector.isInProgress()) {
                        crop.drag(event.getX() - lastX, event.getY() - lastY,
                                source.getWidth(), source.getHeight(), viewport.width(), viewport.height());
                        invalidate();
                    }
                    lastX = event.getX();
                    lastY = event.getY();
                    break;
                case MotionEvent.ACTION_POINTER_UP:
                    int remaining = event.getActionIndex() == 0 ? 1 : 0;
                    lastX = event.getX(remaining);
                    lastY = event.getY(remaining);
                    break;
                case MotionEvent.ACTION_UP:
                    performClick();
                case MotionEvent.ACTION_CANCEL:
                    dragging = false;
                    break;
            }
            return true;
        }

        @Override
        public boolean performClick() {
            super.performClick();
            return true;
        }
    }
}
