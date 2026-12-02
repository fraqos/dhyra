#!/usr/bin/env python3
"""Static regression checks for random-exit diagnostics and WebView lifecycle safety."""
from pathlib import Path
import sys
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]

def read(path: str) -> str:
    file = ROOT / path
    if not file.is_file():
        raise SystemExit(f"Required crash-safety source is missing: {path}")
    return file.read_text(encoding="utf-8")

manifest = ET.parse(ROOT / "app/src/main/AndroidManifest.xml").getroot()
app = read("app/src/main/java/com/dhyra/browser/DhyraBrowserApplication.kt")
activity = read("app/src/main/java/com/dhyra/browser/ui/MainActivity.kt")
controller = read("app/src/main/java/com/dhyra/browser/browser/BrowserController.kt")
translation = read("app/src/main/java/com/dhyra/browser/core/translation/TranslationManager.kt")
translation_queue = read("app/src/main/java/com/dhyra/browser/core/translation/TranslationQueue.kt")
translation_bridge = read("app/src/main/java/com/dhyra/browser/core/translation/TranslationBridge.kt")
webview_controller = read("app/src/main/java/com/dhyra/browser/core/engine/DhyraWebViewController.kt")
workflow = read(".github/workflows/build.yml")
diagnostics = read("docs/CRASH_DIAGNOSTICS.md")

checks = {
    "Application installs the process-exit diagnostics class": manifest.find("application").get("{http://schemas.android.com/apk/res/android}name") == ".DhyraBrowserApplication",
    "historical process exits are queried only on Android 11+": "Build.VERSION.SDK_INT < Build.VERSION_CODES.R" in app and "getHistoricalProcessExitReasons" in app,
    "process exit reasons distinguish Java, native, ANR, memory and signal": all(name in app for name in ("REASON_CRASH", "REASON_CRASH_NATIVE", "REASON_ANR", "REASON_LOW_MEMORY", "REASON_SIGNALED")),
    "process-exit diagnostics record process identity and sampled RSS in kB": all(value in app for value in ("process=${info.processName}", "pid=${info.pid}", "rssKb=${info.rss}")),
    "process-exit diagnostics avoid descriptions, traces and browsing data": "info.description" not in app and "traceInputStream" not in app and "info.getTraceInputStream" not in app,
    "Activity lifecycle and WebView provider include per-instance identity without URL data": all(value in activity for value in ("activity_onCreate", "activity_onNewIntent", "activity_onResume", "activity_onPause", "activity_onDestroy", "System.identityHashCode(this)", "webview_provider")),
    "Activity and BrowserController instance IDs are logged to diagnose duplicate launches": all(value in controller for value in ("CONTROLLER_CREATE controller=${System.identityHashCode(this)}", "CONTROLLER_DESTROY controller=${System.identityHashCode(this)}")) and "Different Activity instance IDs" in diagnostics,
    "browser-owned coroutine scopes have an exception handler": controller.count("+ browserCoroutineExceptionHandler") >= 2 and "CoroutineExceptionHandler" in controller,
    "Shields coroutine cancellation is propagated instead of swallowed": controller.count("catch (cancelled: CancellationException)") >= 2,
    "Translation batch coroutines propagate cancellation": translation.count("catch (cancelled: CancellationException)") >= 2 and translation_queue.count("catch (cancelled: CancellationException)") >= 1,
    "Translation bridge narrows provider and malformed-message failures": "catch (error: RuntimeException)" in translation_bridge and "catch (error: JSONException)" in translation_bridge and "runCatching" not in translation_bridge,
    "Renderer recovery and tab teardown log translation-manager cleanup failures": "private fun destroyTranslationManager" in controller and "Translation manager cleanup failed for tab=$tabId" in controller,
    "cosmetic filter failures do not cancel top-level navigation": "continuing without cosmetic script" in controller and "snapshot?.first.orEmpty()" in controller,
    "WebView creation setup is transactionally guarded and partially released": "private fun buildWebView" in controller and "catch (error: RuntimeException)" in controller and "WEBVIEW_CREATE_FAILED" in controller and "webViewController.release(partial, clearHistory = false)" in controller,
    "settings updates return a safe failure result": "private fun configureSettings(view: WebView, tabId: Int, isPrivate: Boolean): Boolean" in controller and "WebView settings configuration failed" in controller,
    "renderer exit logs didCrash and priority and handles exact instance": "RENDERER_EXIT tab=$id didCrash=$didCrash priorityAtExit=$priorityAtExit" in controller and "webViews[tabId] === failedView" in controller,
    "renderer callback reports handled after exact-instance cleanup": "onRenderProcessGone(view: WebView?, detail: RenderProcessGoneDetail?): Boolean" in controller and "return true" in controller.split("override fun onRenderProcessGone", 1)[1].split("\n                }", 1)[0],
    "renderer responsiveness is feature-gated and logs unresponsive/responsive": "WEB_VIEW_RENDERER_CLIENT_BASIC_USAGE" in controller and "RENDERER_UNRESPONSIVE" in controller and "RENDERER_RESPONSIVE" in controller,
    "WebView cleanup logs RuntimeException without swallowing fatal Errors": "safeWebViewOperation" in webview_controller and "catch (error: RuntimeException)" in webview_controller and "runCatching" not in webview_controller,
    "memory-pressure lifecycle callbacks log RuntimeException": "browser memory-trim callback failed" in activity and "browser low-memory cleanup failed" in activity,
    "renderer teardown is idempotent for duplicate callbacks": "releasedViews" in webview_controller and webview_controller.count("if (!markReleased(view)) return") >= 2,
    "renderer-gone cleanup only detaches and destroys the dead WebView": (
        "fun releaseAfterRendererGone" in webview_controller
        and "view.destroy()" in webview_controller.split("fun releaseAfterRendererGone", 1)[1].split("fun release(", 1)[0]
        and "view.settings" not in webview_controller.split("fun releaseAfterRendererGone", 1)[1].split("fun release(", 1)[0]
        and "view.webViewClient" not in webview_controller.split("fun releaseAfterRendererGone", 1)[1].split("fun release(", 1)[0]
    ),
    "Chrome callbacks ignore destroyed controller and stale WebView instances": all(value in controller for value in ("destroyed || view == null || webViews[id] !== view", "destroyed || webView == null || webViews[id] !== webView", "destroyed || activity.isFinishing || activity.isDestroyed ||")),
    "WebChrome permission and geolocation callbacks reject stale WebViews": controller.count("destroyed || webViews[id] !== webView || activity.isFinishing || activity.isDestroyed") >= 3,
    "WebChrome callback guards catch RuntimeException and preserve fatal Errors": "private inline fun safelyInvokeWebCallback" in controller and "catch (error: RuntimeException)" in controller,
    "fullscreen teardown clears references before notifying WebView": controller.index("fullscreenView = null", controller.index("fun exitFullscreen")) < controller.index("callback?.onCustomViewHidden()", controller.index("fun exitFullscreen")),
    "CI runs random-exit safety checks before Gradle compilation": "Audit process exit diagnostics and WebView lifecycle guards" in workflow and "python3 scripts/check-crash-safety.py" in workflow,
    "diagnostic instructions capture Logcat and system exit history": "adb logcat -c" in diagnostics and "adb logcat -d -b all -v threadtime" in diagnostics and "dumpsys activity exit-info" in diagnostics,
    "diagnostic guidance explicitly avoids inferring RAM without exit evidence": "does not claim the random exit is fixed" in diagnostics and "do not classify it as OOM without memory evidence" in diagnostics,
}

failed = []
for name, passed in checks.items():
    print(f"{'PASS' if passed else 'FAIL'}: {name}")
    if not passed:
        failed.append(name)
if failed:
    print("Crash-safety source validation failed: " + "; ".join(failed), file=sys.stderr)
    sys.exit(1)
print(f"Crash-safety validation: PASS ({len(checks)} checks)")
