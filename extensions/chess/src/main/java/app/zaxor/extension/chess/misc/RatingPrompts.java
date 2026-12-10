/*
 * Derived from hyzor/hyzor-morphe-patches & ImNoammm/Noams-Morphe-Patches (GPL-3.0) and adapted for KazeXor Chess X0R.
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 */
package app.zaxor.extension.chess.misc;

import app.zaxor.extension.chess.Features;

public final class RatingPrompts {
    private RatingPrompts() {}

    /** False while No rating prompts is on: the app then never decides to ask. */
    public static boolean allowed() {
        return !(Features.noRatingPromptsPatched() && Features.isEnabled(Features.NO_RATING_PROMPTS));
    }
}
