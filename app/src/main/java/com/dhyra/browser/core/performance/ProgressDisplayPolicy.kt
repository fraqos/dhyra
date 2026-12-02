package com.dhyra.browser.core.performance

/** Reduces hot WebView progress callbacks to a small set of Compose-observable updates. */
internal object ProgressDisplayPolicy {
    fun bucket(progress: Int, step: Int = 5): Int {
        val bounded = progress.coerceIn(0, 100)
        val increment = step.coerceIn(1, 100)
        return when (bounded) {
            0, 100 -> bounded
            else -> (bounded / increment) * increment
        }
    }
}
