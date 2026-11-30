package com.personal.keywordalarm

/**
 * In-memory state shared between [KeywordAccessibilityService] and [AlarmService]
 * (they run in the same process). This prevents the alarm from immediately
 * re-triggering while it is already sounding, and adds a short grace period after
 * the user stops it so the still-visible keyword doesn't instantly fire again.
 */
object AlarmState {

    /** Grace period after a manual stop before a new alarm may fire (ms). */
    private const val STOP_GRACE_MS = 15_000L

    @Volatile
    private var active = false

    @Volatile
    private var suppressUntil = 0L

    /** True while an alarm is currently sounding. */
    fun isActive(): Boolean = active

    /** Called by AlarmService when the alarm starts. */
    fun onAlarmStarted() {
        active = true
    }

    /**
     * Called when the alarm is stopped (by the user or the app). Arms a grace
     * period so the keyword that is still on screen does not re-trigger at once.
     */
    fun onAlarmStopped() {
        active = false
        suppressUntil = System.currentTimeMillis() + STOP_GRACE_MS
    }

    /**
     * Whether a new alarm is allowed to fire right now. Blocked while an alarm is
     * already active or during the post-stop grace period.
     */
    fun canTrigger(): Boolean {
        if (active) return false
        return System.currentTimeMillis() >= suppressUntil
    }
}
