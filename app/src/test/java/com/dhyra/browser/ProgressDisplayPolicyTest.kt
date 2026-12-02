package com.dhyra.browser

import com.dhyra.browser.core.performance.ProgressDisplayPolicy
import org.junit.Assert.assertEquals
import org.junit.Test

class ProgressDisplayPolicyTest {
    @Test
    fun bucketsIntermediateProgressAndPreservesBoundaries() {
        assertEquals(0, ProgressDisplayPolicy.bucket(-10))
        assertEquals(0, ProgressDisplayPolicy.bucket(4))
        assertEquals(5, ProgressDisplayPolicy.bucket(5))
        assertEquals(45, ProgressDisplayPolicy.bucket(49))
        assertEquals(95, ProgressDisplayPolicy.bucket(99))
        assertEquals(100, ProgressDisplayPolicy.bucket(100))
        assertEquals(100, ProgressDisplayPolicy.bucket(150))
    }

    @Test
    fun customStepRemainsSafe() {
        assertEquals(30, ProgressDisplayPolicy.bucket(39, step = 10))
        assertEquals(39, ProgressDisplayPolicy.bucket(39, step = 0))
    }
}
