/*
 * Derived from Liquid-Glass-Android (https://github.com/QWEA0/Liquid-Glass-Android): ported to
 * pure Java for the Zaxor Messenger iOS 27.3 RC Liquid Glass GPU pipeline.
 *
 * MIT License — Copyright (c) 2025-2026 pandadog
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 */
package app.zaxor.extension.messenger.liquidglass;

import android.annotation.TargetApi;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Path;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.os.Build;
import android.view.View;

import app.zaxor.aurora.AuroraGraphics;

/**
 * API 31+ hardware GPU backdrop blur + saturation pipeline for Messenger Liquid Glass, guarded
 * by {@link AuroraGraphics#isGpuBlurOperational()} so broken drivers never render blank surfaces.
 */
@TargetApi(Build.VERSION_CODES.S)
final class MessengerHardwareBackdropBlur {
    private final RenderNode renderNode = new RenderNode("MessengerLiquidGlassBackdrop");
    private final MessengerBackdropCapture backdropCapture = new MessengerBackdropCapture();
    private final int[] location = new int[2];
    private final int[] parentLocation = new int[2];

    private float lastBlurRadius = Float.NaN;
    private float lastSaturation = Float.NaN;
    private boolean effectBuilt;

    boolean draw(Canvas canvas, MessengerLiquidGlassView glass, float blurRadius, float saturation, Path clipPath) {
        if (!canvas.isHardwareAccelerated()) return false;
        if (blurRadius > 0f && !AuroraGraphics.isGpuBlurOperational()) return false;
        View source = glass.backdropView();
        int width = glass.getWidth();
        int height = glass.getHeight();
        if (source == null || width <= 0 || height <= 0) return false;

        if (!effectBuilt || blurRadius != lastBlurRadius || saturation != lastSaturation) {
            renderNode.setRenderEffect(buildEffect(blurRadius, saturation));
            lastBlurRadius = blurRadius;
            lastSaturation = saturation;
            effectBuilt = true;
        }

        glass.getLocationOnScreen(location);
        source.getLocationOnScreen(parentLocation);
        float offsetX = location[0] - parentLocation[0];
        float offsetY = glass.backdropOffsetY(location[1] - parentLocation[1]);

        renderNode.setPosition(0, 0, width, height);
        Canvas recording = renderNode.beginRecording(width, height);
        try {
            if (glass.backdropBaseColor() != 0) recording.drawColor(glass.backdropBaseColor());
            recording.translate(-offsetX, -offsetY);
            glass.setCapturingBackdrop(true);
            try {
                backdropCapture.draw(recording, source, glass);
            } finally {
                glass.setCapturingBackdrop(false);
            }
        } finally {
            renderNode.endRecording();
        }

        int save = canvas.save();
        canvas.clipPath(clipPath);
        canvas.drawRenderNode(renderNode);
        canvas.restoreToCount(save);
        return true;
    }

    private static RenderEffect buildEffect(float blurRadius, float saturation) {
        RenderEffect effect = blurRadius > 0f
                ? RenderEffect.createBlurEffect(blurRadius, blurRadius, Shader.TileMode.CLAMP) : null;
        if (saturation != 100f) {
            ColorMatrix matrix = new ColorMatrix();
            matrix.setSaturation(saturation / 100f);
            RenderEffect saturate = RenderEffect.createColorFilterEffect(new ColorMatrixColorFilter(matrix));
            effect = effect != null ? RenderEffect.createChainEffect(saturate, effect) : saturate;
        }
        return effect;
    }

    void release() {
        renderNode.discardDisplayList();
        effectBuilt = false;
    }
}
