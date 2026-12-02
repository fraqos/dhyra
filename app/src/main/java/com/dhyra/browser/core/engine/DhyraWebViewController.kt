package com.dhyra.browser.core.engine

import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.util.Log
import android.view.ViewGroup
import java.util.Collections
import java.util.WeakHashMap
import com.dhyra.browser.core.network.WebViewModeManager
import com.dhyra.browser.core.storage.DhyraCookieManager
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature

/** Applies dhyra's common security/rendering policy and owns deterministic WebView teardown. */
class DhyraWebViewController(
    private val modeManager: WebViewModeManager
) {
    private companion object {
        const val TAG = "DhyraWebView"
    }

    // WebView destruction may be requested by a renderer callback and again during Activity
    // teardown. Weak keys make release idempotent without retaining destroyed WebViews.
    private val releasedViews = Collections.newSetFromMap(WeakHashMap<WebView, Boolean>())

    @Synchronized
    private fun markReleased(view: WebView): Boolean = releasedViews.add(view)
    fun configure(
        view: WebView,
        tabId: Int,
        isPrivate: Boolean,
        popupBlocker: Boolean,
        trackingProtection: Boolean,
        profileCookies: CookieManager?,
        onDesktopModeRejected: () -> Unit
    ): Boolean {
        view.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            // Web SQL Database is deprecated; DOM storage remains enabled for modern sites.
            databaseEnabled = false
            setGeolocationEnabled(!isPrivate)
            loadsImagesAutomatically = true
            // Never permit script-created windows without a gesture. When the user disables
            // the popup blocker, user-gesture popups are still handled by onCreateWindow.
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(true)
            setSupportZoom(true)
            useWideViewPort = true
            builtInZoomControls = true
            displayZoomControls = false
            allowFileAccess = false
            allowFileAccessFromFileURLs = false
            allowUniversalAccessFromFileURLs = false
            // Android system document pickers return content:// URIs after an explicit user grant.
            // Top-level content:// navigation remains blocked by BrowserController.
            allowContentAccess = true
            // Follow browser defaults: media with sound requires an explicit user gesture.
            mediaPlaybackRequiresUserGesture = true
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            cacheMode = if (isPrivate) WebSettings.LOAD_NO_CACHE else WebSettings.LOAD_DEFAULT
            safeBrowsingEnabled = true
        }

        // Newer WebView providers expose these optimizations independently of Android OS.
        // Catch provider RuntimeExceptions, but never swallow fatal Errors such as OOM.
        safeWebViewOperation("enable BackForwardCache") {
            if (WebViewFeature.isFeatureSupported(WebViewFeature.BACK_FORWARD_CACHE)) {
                WebSettingsCompat.setBackForwardCacheEnabled(view.settings, true)
            }
        }
        safeWebViewOperation("enable algorithmic darkening") {
            if (WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)) {
                WebSettingsCompat.setAlgorithmicDarkeningAllowed(view.settings, true)
            }
        }
        setActiveRenderingHints(view, enabled = false)

        val modeApplied = modeManager.applyCurrentMode(view, tabId)
        if (!modeApplied) {
            modeManager.enableMobileMode(view, tabId)
            onDesktopModeRejected()
        }
        val cookies = if (isPrivate) {
            // A private WebView must never silently inherit the default profile's cookies.
            DhyraCookieManager(requireNotNull(profileCookies) {
                "Private WebView configuration requires its named profile CookieManager."
            })
        } else {
            DhyraCookieManager(profileCookies ?: CookieManager.getInstance())
        }
        cookies.configureThirdPartyCookies(view, enabled = !isPrivate && !trackingProtection)
        return modeApplied
    }

    /** Enable pre-raster only for the selected tab to avoid multiplying tile memory usage. */
    fun setActiveRenderingHints(view: WebView, enabled: Boolean) {
        safeWebViewOperation("set offscreen pre-raster=$enabled") {
            if (WebViewFeature.isFeatureSupported(WebViewFeature.OFF_SCREEN_PRERASTER)) {
                WebSettingsCompat.setOffscreenPreRaster(view.settings, enabled)
            }
        }
    }

    /**
     * A renderer-gone WebView is unusable. Do not call load/reload/saveState on it; detach and
     * destroy only this instance, as required by WebViewClient.onRenderProcessGone.
     */
    fun releaseAfterRendererGone(view: WebView) {
        // A renderer-gone WebView is unusable. Avoid calling back into its settings/client
        // APIs: detach this exact instance and destroy it once, as the platform requires.
        if (!markReleased(view)) return
        safeWebViewOperation("detach renderer-gone WebView") {
            (view.parent as? ViewGroup)?.removeView(view)
        }
        safeWebViewOperation("destroy renderer-gone WebView") { view.destroy() }
    }

    /** Detaches callbacks and the parent before destroy, reducing stale renderer references. */
    fun release(view: WebView, clearHistory: Boolean) {
        if (!markReleased(view)) return
        safeWebViewOperation("remove renderer client") {
            if (WebViewFeature.isFeatureSupported(WebViewFeature.WEB_VIEW_RENDERER_CLIENT_BASIC_USAGE)) {
                WebViewCompat.setWebViewRenderProcessClient(view, null)
            }
        }
        safeWebViewOperation("pause WebView before release") { view.onPause() }
        safeWebViewOperation("stop WebView loading") { view.stopLoading() }
        if (clearHistory) safeWebViewOperation("clear WebView history") { view.clearHistory() }
        safeWebViewOperation("clear WebChromeClient") { view.webChromeClient = null }
        safeWebViewOperation("clear WebViewClient") { view.webViewClient = WebViewClient() }
        safeWebViewOperation("detach WebView") { (view.parent as? ViewGroup)?.removeView(view) }
        safeWebViewOperation("destroy WebView") { view.destroy() }
    }

    /** Cleanup must continue after provider RuntimeExceptions, but must not swallow fatal Errors. */
    private inline fun safeWebViewOperation(label: String, operation: () -> Unit) {
        try {
            operation()
        } catch (error: RuntimeException) {
            Log.w(TAG, "$label failed during WebView lifecycle cleanup", error)
        }
    }
}
