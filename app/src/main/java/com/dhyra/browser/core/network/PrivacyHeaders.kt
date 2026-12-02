package com.dhyra.browser.core.network

/** Headers added to navigations initiated by the browser (WebView cannot rewrite every subresource request). */
object PrivacyHeaders {
    fun browserNavigationHeaders(): Map<String, String> = mapOf(
        "DNT" to "1",
        "Sec-GPC" to "1"
    )
}
