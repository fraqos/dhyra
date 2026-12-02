package com.dhyra.browser.core.tabs

import com.dhyra.browser.browser.*

/** Lifecycle labels used by diagnostics and policy tests; WebView references remain in BrowserController. */
enum class DhyraTabLifecycleState {
    ACTIVE,
    BACKGROUND,
    HIBERNATING,
    RESTORING,
    CRASHED,
    DESTROYED
}

/** Device-aware policy for limiting simultaneously live WebViews. */
object DhyraTabMemoryPolicy {
    private const val MIB = 1024L * 1024L
    private const val GIB = 1024L * MIB

    /**
     * Returns a conservative live-WebView cap. Renderer memory is mostly native and can grow
     * independently of the app Java heap. Keep at most two live renderers; additional tabs retain
     * URL/session metadata and are recreated lazily. A normal device needs at least 6 GiB total
     * RAM, 768 MiB currently available, and a 256 MiB app heap to keep two renderers. The lower
     * 384 MiB emergency guard and ActivityManager low-memory signal always take precedence.
     */
    fun maxLiveWebViews(
        totalMemoryBytes: Long,
        availableMemoryBytes: Long,
        isLowRamDevice: Boolean,
        lowMemory: Boolean,
        memoryClassMb: Int
    ): Int {
        if (isLowRamDevice || lowMemory || memoryClassMb < 192 || availableMemoryBytes < 384L * MIB) {
            return 1
        }
        val healthyHeadroom = totalMemoryBytes >= 6L * GIB &&
            availableMemoryBytes >= 768L * MIB && memoryClassMb >= 256
        return if (healthyHeadroom) 2 else 1
    }

    /** Least-recently-used inactive tabs, oldest first. Active tab is never a victim. */
    fun evictionOrder(
        tabIds: List<Int>,
        activeTabId: Int,
        lastAccessedAt: Map<Int, Long>
    ): List<Int> = tabIds
        .asSequence()
        .filter { it != activeTabId }
        .distinct()
        .sortedWith(compareBy<Int> { lastAccessedAt[it] ?: Long.MIN_VALUE }.thenBy { it })
        .toList()

    /** Drop saved WebView Bundles only under meaningful memory pressure/backgrounding. */
    fun shouldDiscardSavedState(trimLevel: Int): Boolean =
        trimLevel >= 15 && trimLevel < 20 || trimLevel >= 40

    /**
     * Bound saved WebView Bundles aggressively. A Bundle may contain a sizeable navigation
     * snapshot and is not the source of truth (the tab URL is). Keep at most two globally,
     * and only one while background hibernating.
     */
    fun maxSavedStateSnapshots(liveWebViewLimit: Int, trimLevel: Int): Int = when {
        shouldDiscardSavedState(trimLevel) -> 0
        shouldHibernateInactiveTabs(trimLevel) -> 1
        else -> liveWebViewLimit.coerceIn(1, 2)
    }

    /** When the app is no longer visible, hibernate all inactive WebViews. */
    fun shouldHibernateInactiveTabs(trimLevel: Int): Boolean = trimLevel >= 20
}
