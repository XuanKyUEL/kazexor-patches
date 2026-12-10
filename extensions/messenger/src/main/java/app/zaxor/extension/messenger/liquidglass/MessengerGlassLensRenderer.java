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
import android.graphics.Color;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.os.Build;
import android.view.View;

import java.util.Arrays;

import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.extension.messenger.MessengerLogger;

/**
 * API 33+ single-pass AGSL {@link RuntimeShader} lens renderer for Messenger iOS 27.3 RC Liquid
 * Glass: rounded-box SDF, bevel refraction, chromatic dispersion, directional specular lobe,
 * touch bulge, vibrancy saturation, and GPU-blur driver safety guard.
 */
@TargetApi(Build.VERSION_CODES.TIRAMISU)
final class MessengerGlassLensRenderer {
    private static final String LENS_AGSL = ""
            + "uniform shader content;\n"
            + "uniform float  margin;\n"
            + "uniform float2 viewSize;\n"
            + "uniform float4 shape1;\n"
            + "uniform float4 radii1;\n"
            + "uniform float4 shape1L;\n"
            + "uniform float  rimSoft;\n"
            + "uniform float4 shape2;\n"
            + "uniform float  radius2;\n"
            + "uniform float  blendK;\n"
            + "uniform float  bevel;\n"
            + "uniform float  refractPx;\n"
            + "uniform float  falloff;\n"
            + "uniform float  refractDir;\n"
            + "uniform float2 sampleLo;\n"
            + "uniform float2 sampleHi;\n"
            + "uniform float  dispersion;\n"
            + "uniform float2 lightDir;\n"
            + "uniform float  specStrength;\n"
            + "uniform float  rimBandMax;\n"
            + "uniform float4 tintColor;\n"
            + "uniform float  adaptiveTint;\n"
            + "uniform float4 glassTint;\n"
            + "uniform float  dimAmount;\n"
            + "uniform float  satFactor;\n"
            + "uniform float  press;\n"
            + "uniform float2 touchPos;\n"
            + "uniform float  touchAmp;\n"
            + "float sdRoundedBox(float2 p, float2 b, float r) {\n"
            + "    float2 q = abs(p) - b + r;\n"
            + "    return length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - r;\n"
            + "}\n"
            + "float sdRoundedBox4(float2 p, float2 b, float4 r) {\n"
            + "    float rx = (p.x > 0.0) ? ((p.y > 0.0) ? r.z : r.y) : ((p.y > 0.0) ? r.w : r.x);\n"
            + "    float2 q = abs(p) - b + rx;\n"
            + "    return length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - rx;\n"
            + "}\n"
            + "float sminPoly(float a, float b, float k) {\n"
            + "    float h = clamp(0.5 + 0.5 * (b - a) / k, 0.0, 1.0);\n"
            + "    return mix(b, a, h) - k * h * (1.0 - h);\n"
            + "}\n"
            + "float lensSDF(float2 p) {\n"
            + "    float d = sdRoundedBox4(p - shape1L.xy, shape1L.zw, radii1);\n"
            + "    if (shape2.z > 0.5) {\n"
            + "        float d2 = sdRoundedBox(p - shape2.xy, shape2.zw, radius2);\n"
            + "        if (blendK > 0.5) {\n"
            + "            d = sminPoly(d, d2, blendK);\n"
            + "        } else {\n"
            + "            d = min(d, d2);\n"
            + "        }\n"
            + "    }\n"
            + "    return d;\n"
            + "}\n"
            + "half4 main(float2 coord) {\n"
            + "    float2 p = coord - float2(margin, margin);\n"
            + "    if (p.x < 0.0 || p.y < 0.0 || p.x > viewSize.x || p.y > viewSize.y) {\n"
            + "        return half4(0.0);\n"
            + "    }\n"
            + "    float d = lensSDF(p);\n"
            + "    float cov = clamp(0.5 - d / 1.5, 0.0, 1.0);\n"
            + "    if (cov <= 0.004) {\n"
            + "        return half4(0.0);\n"
            + "    }\n"
            + "    float2 n = float2(\n"
            + "        lensSDF(p + float2(1.0, 0.0)) - lensSDF(p - float2(1.0, 0.0)),\n"
            + "        lensSDF(p + float2(0.0, 1.0)) - lensSDF(p - float2(0.0, 1.0))\n"
            + "    );\n"
            + "    float nLen = length(n);\n"
            + "    if (nLen > 0.0001) {\n"
            + "        n = n / nLen;\n"
            + "    } else {\n"
            + "        n = float2(0.0, -1.0);\n"
            + "    }\n"
            + "    float t = clamp(-d / max(bevel, 1.0), 0.0, 1.0);\n"
            + "    float edge = 1.0 - t;\n"
            + "    float slope;\n"
            + "    if (falloff > 0.001) {\n"
            + "        float gB = pow(5.0, -falloff);\n"
            + "        slope = (pow(1.0 + 4.0 * t, -falloff) - gB) / (1.0 - gB);\n"
            + "    } else {\n"
            + "        slope = edge * edge;\n"
            + "    }\n"
            + "    float refr = refractPx * (1.0 + 0.6 * press);\n"
            + "    float2 offset = n * (refractDir * slope * refr);\n"
            + "    if (touchAmp > 0.001) {\n"
            + "        float2 tp = p - touchPos;\n"
            + "        float tr = length(tp);\n"
            + "        float sigma = max(max(shape1.z, shape1.w), 1.0);\n"
            + "        float bump = touchAmp * exp(-(tr * tr) / (sigma * sigma * 0.30));\n"
            + "        if (tr > 1.0) {\n"
            + "            offset -= (tp / tr) * (bump * refr * 0.5);\n"
            + "        }\n"
            + "    }\n"
            + "    float2 cR = coord + offset * (1.0 - dispersion * slope);\n"
            + "    float2 cG = coord + offset;\n"
            + "    float2 cB = coord + offset * (1.0 + dispersion * slope);\n"
            + "    float2 lo = sampleLo;\n"
            + "    float2 hi = sampleHi;\n"
            + "    cR = clamp(cR, lo, hi);\n"
            + "    cG = clamp(cG, lo, hi);\n"
            + "    cB = clamp(cB, lo, hi);\n"
            + "    float3 col = float3(\n"
            + "        content.eval(cR).r,\n"
            + "        content.eval(cG).g,\n"
            + "        content.eval(cB).b\n"
            + "    );\n"
            + "    float lum = dot(col, float3(0.2126, 0.7152, 0.0722));\n"
            + "    if (satFactor <= 1.0) {\n"
            + "        col = mix(float3(lum), col, satFactor);\n"
            + "    } else {\n"
            + "        float satNow = max(col.r, max(col.g, col.b)) - min(col.r, min(col.g, col.b));\n"
            + "        float room = 1.0 - smoothstep(0.2, 0.85, satNow);\n"
            + "        float hl = 1.0 - smoothstep(0.75, 0.98, lum);\n"
            + "        float amount = 1.0 + (satFactor - 1.0) * mix(0.3, 1.0, room * hl);\n"
            + "        col = clamp(mix(float3(lum), col, amount), float3(0.0), float3(1.0));\n"
            + "    }\n"
            + "    col = mix(col, tintColor.rgb, tintColor.a);\n"
            + "    col = col * (1.0 - dimAmount);\n"
            + "    float facing = dot(n, -lightDir);\n"
            + "    float lobeF = pow(max(facing, 0.0), 4.5);\n"
            + "    float lobeB = pow(max(-facing, 0.0), 4.5);\n"
            + "    float bandW = clamp(bevel * 0.3, 2.0, rimBandMax);\n"
            + "    float glowIn = clamp((-d - 1.0) / 2.0, 0.0, 1.0);\n"
            + "    float glow = glowIn * pow(clamp(1.0 - (-d - 3.0) / bandW, 0.0, 1.0), 1.5) * cov;\n"
            + "    float hair = clamp(1.0 - abs(d + 1.0) / 2.0, 0.0, 1.0) * cov;\n"
            + "    float spec = (hair * 0.70 * (lobeF + lobeB) + glow * 0.10 * lobeF)\n"
            + "                 * specStrength * (1.0 - 0.35 * press);\n"
            + "    col += float3(spec);\n"
            + "    col = clamp(col, float3(0.0), float3(1.0));\n"
            + "    return half4(half3(col * cov), half(cov));\n"
            + "}\n";

    static final class LensParams {
        float blurRadius;
        float shapeCX, shapeCY, shapeHW, shapeHH;
        float radiusTL, radiusTR, radiusBR, radiusBL;
        float bevel, refract, falloff, rimBandMax, dispersion;
        float lightX, lightY, spec;
        int tint;
        float saturation;
        float press, touchX, touchY, touchAmp;

        private float[] values() {
            return new float[] {
                    blurRadius, shapeCX, shapeCY, shapeHW, shapeHH, radiusTL, radiusTR, radiusBR, radiusBL,
                    bevel, refract, falloff, rimBandMax, dispersion, lightX, lightY, spec,
                    Float.intBitsToFloat(tint), saturation, press, touchX, touchY, touchAmp,
            };
        }
    }

    private final RenderNode renderNode = new RenderNode("MessengerLiquidGlassLens");
    private final MessengerBackdropCapture backdropCapture = new MessengerBackdropCapture();
    private final int[] location = new int[2];
    private final int[] parentLocation = new int[2];

    private RuntimeShader shader;
    private boolean shaderBroken;
    private float[] lastValues;
    private int lastWidth;
    private int lastHeight;
    private int lastMargin = -1;

    boolean isAvailable() {
        return !shaderBroken;
    }

    boolean draw(Canvas canvas, MessengerLiquidGlassView glass, LensParams params, int margin) {
        if (shaderBroken || !canvas.isHardwareAccelerated()) return false;
        View source = glass.backdropView();
        int width = glass.getWidth();
        int height = glass.getHeight();
        if (source == null || width <= 0 || height <= 0) return false;

        RuntimeShader runtimeShader = shader;
        if (runtimeShader == null) {
            try {
                runtimeShader = new RuntimeShader(LENS_AGSL);
                shader = runtimeShader;
            } catch (RuntimeException failure) {
                shaderBroken = true;
                MessengerLogger.w("MessengerGlassLensRenderer compile failed, falling back: " + failure.getMessage());
                return false;
            }
        }

        glass.getLocationOnScreen(location);
        source.getLocationOnScreen(parentLocation);
        float offsetX = location[0] - parentLocation[0];
        float offsetY = glass.backdropOffsetY(location[1] - parentLocation[1]);
        int recordWidth = width + 2 * margin;
        int recordHeight = height + 2 * margin;

        float[] values = params.values();
        if (!Arrays.equals(values, lastValues) || width != lastWidth || height != lastHeight || margin != lastMargin) {
            try {
                renderNode.setRenderEffect(buildEffect(runtimeShader, params, margin, width, height));
            } catch (RuntimeException failure) {
                shaderBroken = true;
                MessengerLogger.w("MessengerGlassLensRenderer effect build failed, falling back: " + failure.getMessage());
                return false;
            }
            lastValues = values;
            lastWidth = width;
            lastHeight = height;
            lastMargin = margin;
        }

        renderNode.setPosition(-margin, -margin, width + margin, height + margin);
        Canvas recording = renderNode.beginRecording(recordWidth, recordHeight);
        try {
            if (glass.backdropBaseColor() != 0) recording.drawColor(glass.backdropBaseColor());
            recording.translate(margin - offsetX, margin - offsetY);
            glass.setCapturingBackdrop(true);
            try {
                backdropCapture.draw(recording, source, glass);
            } finally {
                glass.setCapturingBackdrop(false);
            }
        } finally {
            renderNode.endRecording();
        }
        canvas.drawRenderNode(renderNode);
        return true;
    }

    private static RenderEffect buildEffect(RuntimeShader sh, LensParams p, int margin, int width, int height) {
        sh.setFloatUniform("margin", margin);
        sh.setFloatUniform("viewSize", width, height);
        sh.setFloatUniform("shape1", p.shapeCX, p.shapeCY, p.shapeHW, p.shapeHH);
        sh.setFloatUniform("radii1", p.radiusTL, p.radiusTR, p.radiusBR, p.radiusBL);
        sh.setFloatUniform("shape1L", p.shapeCX, p.shapeCY, p.shapeHW, p.shapeHH);
        sh.setFloatUniform("rimSoft", 0f);
        sh.setFloatUniform("shape2", 0f, 0f, 0f, 0f);
        sh.setFloatUniform("radius2", 0f);
        sh.setFloatUniform("blendK", 0f);
        sh.setFloatUniform("bevel", p.bevel);
        sh.setFloatUniform("refractPx", p.refract);
        sh.setFloatUniform("falloff", p.falloff);
        sh.setFloatUniform("refractDir", -1f);
        sh.setFloatUniform("sampleLo", margin + 1f, margin + 1f);
        sh.setFloatUniform("sampleHi", margin + width - 1f, margin + height - 1f);
        sh.setFloatUniform("dispersion", p.dispersion);
        sh.setFloatUniform("lightDir", p.lightX, p.lightY);
        sh.setFloatUniform("specStrength", p.spec);
        sh.setFloatUniform("rimBandMax", p.rimBandMax);
        sh.setFloatUniform("tintColor", Color.red(p.tint) / 255f, Color.green(p.tint) / 255f,
                Color.blue(p.tint) / 255f, Color.alpha(p.tint) / 255f);
        sh.setFloatUniform("adaptiveTint", 0f);
        sh.setFloatUniform("glassTint", 0f, 0f, 0f, 0f);
        sh.setFloatUniform("dimAmount", 0f);
        sh.setFloatUniform("satFactor", p.saturation / 100f);
        sh.setFloatUniform("press", p.press);
        sh.setFloatUniform("touchPos", p.touchX, p.touchY);
        sh.setFloatUniform("touchAmp", p.touchAmp);

        RenderEffect lens = RenderEffect.createRuntimeShaderEffect(sh, "content");
        if (p.blurRadius > 0.01f && AuroraGraphics.isGpuBlurOperational()) {
            return RenderEffect.createChainEffect(lens,
                    RenderEffect.createBlurEffect(p.blurRadius, p.blurRadius, Shader.TileMode.CLAMP));
        }
        return lens;
    }

    void release() {
        renderNode.discardDisplayList();
        shader = null;
        lastValues = null;
    }
}
