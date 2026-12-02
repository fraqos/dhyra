package com.dhyra.browser

import com.dhyra.browser.core.network.PrivacyHeaders
import org.junit.Assert.assertEquals
import org.junit.Test

class PrivacyHeadersTest {
    @Test
    fun browserNavigationSetsDntAndGpc() {
        assertEquals("1", PrivacyHeaders.browserNavigationHeaders()["DNT"])
        assertEquals("1", PrivacyHeaders.browserNavigationHeaders()["Sec-GPC"])
    }

}
