# DHYRA 2.6.6 — Random-exit diagnostics

## Purpose and limits

This build adds structured Logcat events and, on Android 11/API 30+, reads Android's historical process-exit records on the next launch. It does not claim the random exit is fixed without the device's Logcat/exit record. Android may terminate a process without running Activity lifecycle callbacks; `ApplicationExitInfo` can distinguish Java crash, native crash, ANR, low-memory kill, signal, and other reasons when the platform reports them.

No visited URL, page text, cookie, password, form value, token, or URL query is written by these diagnostics.

## Logcat tags

- `DhyraExitInfo`: previous process name/PID, exit reason and raw reason code, status/signal, importance, sampled RSS in kB, timestamp, and whether the device supports dedicated low-memory-kill reporting.
- `DhyraLifecycle`: Activity instance identity, create/new-intent/resume/pause/destroy, task ID, configuration-recreation flag, trim-memory level, WebView provider package/version. `DhyraBrowser` records BrowserController instance identity at create/destroy to distinguish reuse from replacement.
- `DhyraBrowser`: WebView create/rollback, renderer unresponsive/responsive/gone, renderer priority at exit, recovery decisions, navigation-preparation failures.
- `DhyraUiTask`: asynchronous UI persistence and uncaught UI coroutine failures.
- `AndroidRuntime`: fatal Java/Kotlin exception stack traces.
- `ActivityManager` / `ActivityTaskManager` / `lmkd`: system process death, ANR and low-memory evidence.

## Capture on Windows (PowerShell)

1. Connect the Android device with USB debugging enabled.
2. Clear old logs: `adb logcat -c`
3. Launch DHYRA and reproduce the random exit once.
4. Reopen DHYRA once after the exit. On Android 11/API 30+, this lets `DhyraExitInfo` read the previous process-exit record. Do not reproduce the problem again before collecting the logs.
5. Capture all buffers:

```powershell
adb logcat -d -b all -v threadtime > dhyra-logcat.txt
```

6. Also capture the recent system exit summary:

```powershell
adb shell dumpsys activity exit-info com.dhyra.browser
```

7. Capture Android and WebView provider information:

```powershell
adb shell getprop ro.build.version.release
adb shell getprop ro.build.version.sdk
adb shell dumpsys webviewupdate
```

8. Send `dhyra-logcat.txt`, the `exit-info` output, and provider information. Keep the first `FATAL EXCEPTION` line and its complete stack trace, plus any `DhyraExitInfo` and `RENDERER_EXIT` entries. Redact any unrelated personal or authentication data that may appear in system logs.

## Capture live (optional)

```powershell
adb logcat -v threadtime AndroidRuntime:E DhyraExitInfo:W DhyraLifecycle:I DhyraBrowser:V DhyraUiTask:E ActivityManager:I ActivityTaskManager:I lmkd:I *:S
```

## Interpretation

- `JAVA_CRASH` / `AndroidRuntime FATAL EXCEPTION`: inspect the first app-owned stack frame; this is the primary source-level crash evidence.
- `NATIVE_CRASH`: inspect tombstone/native stack and WebView provider version; Kotlin `try/catch` cannot catch native process crashes.
- `ANR`: inspect the ANR trace and main-thread stack; do not classify it as OOM without memory evidence.
- `LOW_MEMORY`: system low-memory kill was reported. `rssKb` is the last sampled process RSS, not a precise measurement at the instant of death.
- `SIGNALED`: inspect `status` for the signal and `lowMemoryKillReportingSupported`. Android documents that devices without dedicated low-memory-kill reporting may report a memory kill as `SIGKILL`; that is a clue, not proof by itself.
- `RENDERER_EXIT didCrash=false`: the WebView renderer was killed; it is separate from an app-process exit and should be handled by the tab recovery path.
- `activity_onDestroy finishing=false changingConfigurations=true`: Activity recreation is occurring; compare with `activity_onCreate restored=true`. Different Activity instance IDs with the same task ID help identify recreation versus another Activity instance; matching Activity and BrowserController IDs indicate reuse rather than duplicate construction.

## What was statically corrected in source

- BrowserController's IO/Default Shields snapshot jobs previously had no local failure path. A `RuntimeException` during cosmetic filter/script construction could escape a root coroutine and reach the process uncaught handler. It is now logged and gracefully skips only cosmetic injection; network filtering remains active.
- WebView creation previously caught exceptions only around `WebView(...)`; later setup (profile attachment, settings, translation bridge and client wiring) could throw on the main thread. The complete setup is now guarded, and partially initialized WebViews are released before returning failure.
- Renderer-gone teardown is now idempotent for duplicate/stale callbacks and does not invoke extra renderer/settings operations on the dead instance.
- Runtime settings and recreation lifecycle errors produce stack traces and a safe failure result instead of propagating through the UI callback.
- WebChrome permission, geolocation, file chooser and fullscreen callbacks reject stale WebView instances and log provider `RuntimeException` failures. Tab identity is checked by the actual WebView object, not just a reusable tab ID.
- WebView teardown logs each provider `RuntimeException` separately and continues releasing remaining resources without swallowing fatal `Error` types.
- Translation coroutines now rethrow `CancellationException`; the translation queue and per-batch worker no longer treat cancellation as an ordinary translation failure. Translation-manager teardown from renderer recovery is logged and bounded to the affected tab.
- Activity and BrowserController instance IDs are logged to distinguish Activity recreation, `onNewIntent`, and duplicate instance construction without logging the browsed URL.

These are source-level risk reductions, not proof that this was the user's observed crash. The actual root cause requires the device log/exit record.
