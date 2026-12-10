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
import android.graphics.RenderNode;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import java.util.ArrayList;

/**
 * Draws the backdrop source into a GPU recording canvas while excluding the glass view itself and
 * isolating Android 12+ overscroll stretch effects inside a per-frame throwaway {@link RenderNode}.
 */
@TargetApi(Build.VERSION_CODES.S)
final class MessengerBackdropCapture {
    private static int depth;

    private final int[] hostLocation = new int[2];
    private final int[] childLocation = new int[2];
    private final ArrayList<View> nestedHidden = new ArrayList<>();

    void draw(Canvas canvas, View source, View glass) {
        drawLevel(canvas, source, glass);
    }

    private void drawLevel(Canvas canvas, View host, View glass) {
        View branch = childOnPathTo(host, glass);
        drawContent(canvas, host, branch != null ? branch : glass);
        if (branch == null || branch == glass) return;

        host.getLocationOnScreen(hostLocation);
        branch.getLocationOnScreen(childLocation);
        float dx = childLocation[0] - hostLocation[0];
        float dy = childLocation[1] - hostLocation[1];
        boolean clip = !(host instanceof ViewGroup) || ((ViewGroup) host).getClipChildren();

        int save = canvas.save();
        if (clip) canvas.clipRect(0f, 0f, host.getWidth(), host.getHeight());
        canvas.translate(dx, dy);
        if (clip) canvas.clipRect(0f, 0f, branch.getWidth(), branch.getHeight());
        drawLevel(canvas, branch, glass);
        canvas.restoreToCount(save);
    }

    private void drawContent(Canvas canvas, View host, View hidden) {
        int save = canvas.save();
        hidden.setTransitionVisibility(View.INVISIBLE);
        boolean nested = depth > 0;
        if (nested) hideOtherGlass(host, hidden);
        depth++;
        try {
            drawHost(canvas, host);
        } finally {
            depth--;
            if (nested) {
                for (int i = 0; i < nestedHidden.size(); i++) {
                    nestedHidden.get(i).setTransitionVisibility(View.VISIBLE);
                }
                nestedHidden.clear();
            }
            hidden.setTransitionVisibility(View.VISIBLE);
            canvas.restoreToCount(save);
        }
    }

    private static void drawHost(Canvas canvas, View host) {
        int width = host.getWidth();
        int height = host.getHeight();
        float dx = -host.getScrollX();
        float dy = -host.getScrollY();
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || !canvas.isHardwareAccelerated()
                || width <= 0 || height <= 0) {
            canvas.translate(dx, dy);
            host.draw(canvas);
            return;
        }
        RenderNode scratch = new RenderNode("MessengerLiquidGlassCapture");
        scratch.setPosition(0, 0, width, height);
        scratch.setClipToBounds(false);
        Canvas recording = scratch.beginRecording(width, height);
        try {
            recording.translate(dx, dy);
            host.draw(recording);
        } finally {
            scratch.endRecording();
        }
        canvas.drawRenderNode(scratch);
    }

    private void hideOtherGlass(View host, View except) {
        if (!(host instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) host;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child == except || !(child instanceof MessengerLiquidGlassView)) continue;
            if (child.getVisibility() == View.VISIBLE) {
                child.setTransitionVisibility(View.INVISIBLE);
                nestedHidden.add(child);
            }
        }
    }

    private static View childOnPathTo(View host, View descendant) {
        View child = descendant;
        ViewParent parent = descendant.getParent();
        while (parent instanceof View) {
            if (parent == host) return child;
            child = (View) parent;
            parent = parent.getParent();
        }
        return null;
    }
}
