// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/sleeptimer/SleepTimerMenuItem.java
// Java / Android API 26+ / TrackMenuItem subclass for Sleep Timer entry
// Derived from 2kshoka/morphe-patches (GPL-3.0).
// Modified by https://github.com/k4z3x0r/kazexor-patches

package app.zaxor.extension.soundcloud.sleeptimer;

import com.soundcloud.android.features.bottomsheet.track.TrackMenuItem;

public final class SleepTimerMenuItem extends TrackMenuItem {
    public SleepTimerMenuItem() {
        super(SleepTimerIds.sleepTitleId(), SleepTimerIds.sleepIconId(), true, null, null, 0x7c);
    }
}
