/*
 * Derived from Liquid-Glass-Android (https://github.com/QWEA0/Liquid-Glass-Android): ported to
 * pure Java for the Zaxor Messenger iOS 27.3 RC Liquid Glass GPU pipeline.
 *
 * MIT License — Copyright (c) 2025-2026 pandadog
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 */
package app.zaxor.extension.messenger.liquidglass;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.List;

/**
 * Hardware-accelerated iOS 27.3 RC Liquid Glass surface for Messenger:
 * <ul>
 *   <li>API 33+: {@link MessengerGlassLensRenderer} (AGSL SDF refraction, dispersion & specular rim).</li>
 *   <li>API 31–32: {@link MessengerHardwareBackdropBlur} (GPU blur + vibrancy tint + hairline).</li>
 *   <li>API 26–30: multi-stop specular translucent frosted fallback with crisp rim.</li>
 * </ul>
 * Redraws on pre-draw strictly when the sibling backdrop source is dirty (0% idle GPU spin).
 */
public class MessengerLiquidGlassView extends FrameLayout {
    private static final float ADAPTIVE_REF_DP = 110f;
    private static final float ADAPTIVE_BEVEL_RATIO = 0.3f;
    private static final float ADAPTIVE_REFRACT_RATIO = 0.7f;
    private static final float ADAPTIVE_RIM_RATIO = 0.05f;
    private static final float RIM_BAND_MAX_PX = 6f;
    private static final float LIGHT_X = 0.866f;
    private static final float LIGHT_Y = 0.5f;

    private View backdropSource;
    private boolean capturingBackdrop;
    private boolean dynamicBackground;
    private boolean sampleBelowSource;
    private boolean sampleNearestSourceEdge;
    private boolean blurOnly;
    private boolean pressEffect = true;
    private boolean observerCapturedTouch;

    private float cornerRadius = 999f;
    private float blurRadius;
    private float saturation = 160f;
    private float bevelWidth = 48f;
    private float refractionHeight = 64f;
    private float refractionFalloff = 1.5f;
    private float dispersion = 0.50f;
    private float specStrength = 1f;
    private boolean adaptiveLens = false;
    private boolean lensHairline = true;
    private final List<OnTouchListener> touchObservers = new ArrayList<>(2);
    private int glassTint = 0x48181D27;
    private int flatTint = 0xE6181D27;
    private int hairlineColor = 0x55FFFFFF;
    private int backdropBaseColor = Color.TRANSPARENT;

    private float pressDepth;
    private float touchX;
    private float touchY;
    private boolean pressed;
    private ValueAnimator pressAnimator;

    private MessengerGlassLensRenderer lensRenderer;
    private MessengerHardwareBackdropBlur hardwareBlur;
    private final MessengerGlassLensRenderer.LensParams lensParams = new MessengerGlassLensRenderer.LensParams();
    private final Path clipPath = new Path();
    private final RectF rect = new RectF();
    private final Paint tintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hairlinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final GradientDrawable outlineBackground = new GradientDrawable();
    private int lastSheenW = -1;
    private int lastSheenH = -1;

    private final ViewTreeObserver.OnPreDrawListener preDrawListener = () -> {
        View source = backdropView();
        if (dynamicBackground && getVisibility() == VISIBLE && source != null && source.isDirty()) {
            invalidate();
        }
        return true;
    };
    private ViewTreeObserver registeredObserver;

    public MessengerLiquidGlassView(Context context) {
        super(context);
        setWillNotDraw(false);
        float density = context.getResources().getDisplayMetrics().density;
        blurRadius = 8f * density;
        hairlinePaint.setStyle(Paint.Style.STROKE);
        hairlinePaint.setStrokeWidth(Math.max(1f, density * 0.85f));
        outlineBackground.setColor(Color.TRANSPARENT);
        setBackground(outlineBackground);
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), effectiveRadius());
            }
        });
        setClipToOutline(true);
    }

    public void setBackdropSource(View source) {
        if (source == this || isDescendant(source)) return;
        backdropSource = source;
        invalidate();
    }

    public void setCornerRadius(float radius) {
        cornerRadius = Math.max(0f, radius);
        outlineBackground.setCornerRadius(effectiveRadius());
        updateClipPath();
        invalidateOutline();
        invalidate();
    }

    public void setSampleBelowSource(boolean enabled) {
        sampleBelowSource = enabled;
        invalidate();
    }

    public void setSampleNearestSourceEdge(boolean enabled) {
        sampleNearestSourceEdge = enabled;
        invalidate();
    }

    public void setBlurOnly(boolean enabled) {
        blurOnly = enabled;
        invalidate();
    }

    /** Pure clamping helper for backdrop Y offset (exposed for unit tests). */
    public static float computeBackdropOffsetY(
            float rawOffsetY,
            boolean sampleNearestEdge,
            boolean sampleBelow,
            int sourceHeight,
            int glassHeight
    ) {
        if (sampleNearestEdge && sourceHeight > 0) {
            float maxOffset = Math.max(0f, sourceHeight - glassHeight);
            return Math.max(0f, Math.min(rawOffsetY, maxOffset));
        }
        if (sampleBelow) {
            return Math.max(0f, rawOffsetY);
        }
        return rawOffsetY;
    }

    float backdropOffsetY(float rawOffsetY) {
        int sourceHeight = backdropSource != null ? backdropSource.getHeight() : 0;
        return computeBackdropOffsetY(
                rawOffsetY, sampleNearestSourceEdge, sampleBelowSource, sourceHeight, getHeight());
    }

    public void setDynamicBackground(boolean enabled) {
        dynamicBackground = enabled;
        if (enabled) invalidate();
    }

    public void setPressEffect(boolean enabled) {
        pressEffect = enabled;
        if (!enabled && (pressed || pressDepth > 0f)) {
            pressed = false;
            animatePress(false);
        }
    }

    public void setLens(float bevelPx, float refractPx, float falloff, float dispersionValue) {
        bevelWidth = Math.max(2f, bevelPx);
        refractionHeight = Math.max(0f, refractPx);
        refractionFalloff = Math.max(0f, falloff);
        dispersion = Math.max(0f, dispersionValue);
        invalidate();
    }

    public void setAdaptiveLens(boolean enabled) {
        adaptiveLens = enabled;
        invalidate();
    }

    public void setLensHairline(boolean enabled) {
        lensHairline = enabled;
        invalidate();
    }

    public void setSaturation(float value) {
        saturation = Math.max(0f, value);
        invalidate();
    }

    public void setSpecular(float strength) {
        specStrength = Math.max(0f, strength);
        invalidate();
    }

    public void setBlurRadius(float radiusPx) {
        blurRadius = Math.max(0f, radiusPx);
        invalidate();
    }

    public void setTints(int glass, int flat, int hairline) {
        glassTint = glass;
        flatTint = flat;
        hairlineColor = hairline;
        invalidate();
    }

    public void setBackdropBaseColor(int color) {
        backdropBaseColor = color;
        invalidate();
    }

    public void addTouchObserver(OnTouchListener observer) {
        if (observer != null && !touchObservers.contains(observer)) {
            touchObservers.add(observer);
        }
    }

    int backdropBaseColor() {
        return backdropBaseColor;
    }

    View backdropView() {
        if (backdropSource != null) return backdropSource;
        ViewParent parent = getParent();
        return parent instanceof View ? (View) parent : null;
    }

    void setCapturingBackdrop(boolean capturing) {
        capturingBackdrop = capturing;
    }

    private boolean isDescendant(View view) {
        if (view == null) return false;
        ViewParent parent = view.getParent();
        while (parent != null) {
            if (parent == this) return true;
            parent = parent.getParent();
        }
        return false;
    }

    private float effectiveRadius() {
        int w = getWidth();
        int h = getHeight();
        return w > 0 && h > 0 ? Math.min(cornerRadius, Math.min(w, h) / 2f) : cornerRadius;
    }

    private void updateClipPath() {
        clipPath.reset();
        if (getWidth() <= 0 || getHeight() <= 0) return;
        rect.set(0f, 0f, getWidth(), getHeight());
        float radius = effectiveRadius();
        clipPath.addRoundRect(rect, radius, radius, Path.Direction.CW);
    }

    @Override
    public void draw(Canvas canvas) {
        if (capturingBackdrop) return;
        super.draw(canvas);
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        if (changed) invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        outlineBackground.setCornerRadius(effectiveRadius());
        updateClipPath();
        invalidateOutline();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (getWidth() <= 0 || getHeight() <= 0) return;
        if (!blurOnly && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && tryDrawLens(canvas)) {
            if (lensHairline) drawHairline(canvas);
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && tryDrawBlur(canvas)) {
            fillShape(canvas, glassTint);
            drawSpecularSheen(canvas);
            drawHairline(canvas);
            return;
        }
        fillShape(canvas, flatTint);
        drawSpecularSheen(canvas);
        drawHairline(canvas);
    }

    private boolean tryDrawBlur(Canvas canvas) {
        if (hardwareBlur == null) hardwareBlur = new MessengerHardwareBackdropBlur();
        return hardwareBlur.draw(canvas, this, quantize(blurRadius, 2f), saturation, clipPath);
    }

    private boolean tryDrawLens(Canvas canvas) {
        if (lensRenderer == null) lensRenderer = new MessengerGlassLensRenderer();
        if (!lensRenderer.isAvailable()) return false;
        float w = getWidth();
        float h = getHeight();
        float halfW = Math.max(1f, w / 2f);
        float halfH = Math.max(1f, h / 2f);
        float radius = Math.max(0f, Math.min(cornerRadius, Math.min(halfW, halfH)));

        float minDim = 2f * Math.min(halfW, halfH);
        float refPx = ADAPTIVE_REF_DP * getResources().getDisplayMetrics().density;
        float refractCap = ADAPTIVE_REFRACT_RATIO * minDim * Math.min(1f, minDim / refPx);

        MessengerGlassLensRenderer.LensParams p = lensParams;
        p.blurRadius = quantize(blurRadius, 2f);
        p.shapeCX = w / 2f;
        p.shapeCY = h / 2f;
        p.shapeHW = halfW;
        p.shapeHH = halfH;
        p.radiusTL = radius;
        p.radiusTR = radius;
        p.radiusBR = radius;
        p.radiusBL = radius;
        if (adaptiveLens) {
            p.bevel = Math.max(2f, Math.min(bevelWidth, minDim * ADAPTIVE_BEVEL_RATIO));
            p.refract = Math.min(refractionHeight, refractCap);
            p.rimBandMax = Math.max(2f, Math.min(RIM_BAND_MAX_PX, minDim * ADAPTIVE_RIM_RATIO));
        } else {
            p.bevel = Math.max(2f, Math.min(bevelWidth, minDim * 0.5f));
            p.refract = refractionHeight;
            p.rimBandMax = RIM_BAND_MAX_PX;
        }
        p.falloff = quantize(refractionFalloff, 100f);
        p.dispersion = dispersion;
        p.lightX = LIGHT_X;
        p.lightY = LIGHT_Y;
        p.spec = specStrength;
        p.tint = glassTint;
        p.saturation = saturation;
        float press = quantize(pressDepth, 100f);
        p.press = press;
        p.touchAmp = pressed || press > 0f ? press : 0f;
        p.touchX = quantize(touchX, 2f);
        p.touchY = quantize(touchY, 2f);

        int margin = lensMargin(p.blurRadius);
        return lensRenderer.draw(canvas, this, p, margin);
    }

    private static int lensMargin(float blur) {
        float need = Math.max(blur * 3f, 32f);
        return Math.max(32, (((int) need + 15) / 16) * 16);
    }

    private static float quantize(float value, float steps) {
        return ((int) (value * steps)) / steps;
    }

    private void fillShape(Canvas canvas, int color) {
        if (Color.alpha(color) == 0) return;
        tintPaint.setColor(color);
        canvas.drawPath(clipPath, tintPaint);
    }

    private void drawSpecularSheen(Canvas canvas) {
        int w = getWidth();
        int h = getHeight();
        if (w != lastSheenW || h != lastSheenH) {
            lastSheenW = w;
            lastSheenH = h;
            sheenPaint.setShader(new LinearGradient(
                    0f, 0f, 0f, h,
                    new int[] { 0x26FFFFFF, 0x05FFFFFF, 0x10FFFFFF },
                    new float[] { 0f, 0.48f, 1f },
                    Shader.TileMode.CLAMP));
        }
        canvas.drawPath(clipPath, sheenPaint);
    }

    private void drawHairline(Canvas canvas) {
        if (Color.alpha(hairlineColor) == 0) return;
        float inset = hairlinePaint.getStrokeWidth() / 2f;
        rect.set(inset, inset, getWidth() - inset, getHeight() - inset);
        float radius = Math.max(0f, effectiveRadius() - inset);
        hairlinePaint.setColor(hairlineColor);
        canvas.drawRoundRect(rect, radius, radius, hairlinePaint);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            observerCapturedTouch = false;
        }
        boolean anyCaptured = false;
        for (int i = 0; i < touchObservers.size(); i++) {
            if (touchObservers.get(i).onTouch(this, event)) {
                anyCaptured = true;
            }
        }
        if (anyCaptured && !observerCapturedTouch) {
            observerCapturedTouch = true;
            MotionEvent cancel = MotionEvent.obtain(event);
            cancel.setAction(MotionEvent.ACTION_CANCEL);
            super.dispatchTouchEvent(cancel);
            cancel.recycle();
        }
        if (pressEffect && isEnabled()) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    touchX = event.getX();
                    touchY = event.getY();
                    pressed = true;
                    animatePress(true);
                    break;
                case MotionEvent.ACTION_MOVE:
                    touchX = event.getX();
                    touchY = event.getY();
                    invalidate();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    pressed = false;
                    animatePress(false);
                    break;
                default:
                    break;
            }
        }
        return observerCapturedTouch || super.dispatchTouchEvent(event);
    }

    private void animatePress(boolean down) {
        if (pressAnimator != null) pressAnimator.cancel();
        ValueAnimator animator = ValueAnimator.ofFloat(pressDepth, down ? 1f : 0f);
        animator.setDuration(down ? 160L : 280L);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(animation -> {
            pressDepth = (Float) animation.getAnimatedValue();
            invalidate();
        });
        pressAnimator = animator;
        animator.start();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        ViewTreeObserver observer = getViewTreeObserver();
        if (observer != null && observer.isAlive()) {
            observer.addOnPreDrawListener(preDrawListener);
            registeredObserver = observer;
        }
        invalidate();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (registeredObserver != null && registeredObserver.isAlive()) {
            registeredObserver.removeOnPreDrawListener(preDrawListener);
        }
        registeredObserver = null;
        if (pressAnimator != null) pressAnimator.cancel();
        pressAnimator = null;
        pressDepth = 0f;
        pressed = false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && lensRenderer != null) {
            lensRenderer.release();
        }
        lensRenderer = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && hardwareBlur != null) {
            hardwareBlur.release();
        }
        hardwareBlur = null;
    }
}
