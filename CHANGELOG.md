# Changelog

## 2.6.9 hotfix — normal-device tab memory policy
- Fixed `DhyraTabMemoryPolicy.maxLiveWebViews()` so a normal 6 GiB device with 900 MiB available memory and a 256 MiB app memory class retains the two live WebViews required by `normalDevicesKeepTwoLiveWebViews`.
- Reduced the healthy-headroom threshold from 1,536 MiB to 768 MiB while retaining the independent 384 MiB emergency floor, Android low-memory signal, low-RAM-device guard, 6 GiB total-memory requirement and 256 MiB app memory-class requirement.
- Added a boundary regression test: 768 MiB available permits two live WebViews; 767 MiB falls back to one. High-RAM devices remain capped at two.

## 2.6.9 hotfix — generated Android resource reference
- Fixed the `space` erase button content description in `BrowserUi.kt` by using the fully-qualified generated Android resource class (`com.dhyra.browser.R`).
- Removed the unused wildcard import from the browser screen.
- Confirmed `space_erase_now` exists in the base, English, and Indonesian string resources.

## 2.6.9 — Focus-inspired privacy workflow and Shields refinement

- Added Fanboy’s Social Blocking List as a fifth HTTPS filter subscription alongside EasyList, EasyPrivacy, Fanboy’s Annoyance and ABPindo. This adds supported coverage for social widgets and social-media integrations without claiming full Firefox Focus parity.
- Deduplicated exact filter lines across bundled and downloaded subscriptions while preserving case-sensitive rules; this reduces repeated matcher entries and preserves `$match-case` semantics.
- Capped individual filter lines at 4,096 characters before parsing to bound pathological or malformed subscription input.
- Removed unscoped `smetrics.`, `pixel.` and `tracking.` substring rules and broad Google Tag Manager/Facebook SDK host blocks from the bundled starter list to reduce accidental first-party/site-feature breakage.
- Expanded the compact common-country suffix fallback for `$third-party` matching and added regression coverage for Indian `co.in` domains. This remains a fallback, not a full Public Suffix List.
- Added a one-tap erase control to the active `space` browser toolbar. It uses the existing close-all-space-tabs path; the last tab closure still triggers profile-scoped deletion before another `space` session can open.
- Updated the filter updater User-Agent and synchronized app version to 2.6.9 (`versionCode=42`) with GitHub Actions artifact names and source contracts.
- Removed stale, version-specific audit handoff files from the distributable source tree; retained the architecture, build, crash, privacy and manual test references.

## 2.6.8 — Resource and APK-size optimization

- Re-encoded all PNG raster assets as pixel-identical lossless WebP. Resource base names are preserved.
- Restricted packaged resource locales to `en` and `id`, matching the app's shipping localization.
- Removed the blanket ZXing keep rule so R8 can remove unreachable QR encoder classes while preserving directly referenced code.
- Added a GitHub Actions release APK size measurement against an 11,000,000-byte (11 MB) target and a run-summary table.
- Confirmed no Black API endpoint or homepage network API integration exists in this source archive. The JudolIntelligence module is a local URL heuristic and remains local; it is not removed.
- Retained Android System WebView, the named SPACE WebView profile, Shields/AdBlock, downloads, and translation.
- Version bumped to 2.6.8 (`versionCode=41`).

## 2.6.6 — Random-exit diagnostics and WebView crash hardening

- Added API 30+ `ApplicationExitInfo` reporting at next process start to distinguish Java crash, native crash, ANR, low-memory kill, signal and other system exit reasons. Diagnostic records omit URLs, page text, cookies and credentials.
- Added Activity lifecycle, WebView provider, renderer-exit priority, renderer responsiveness, WebView creation/rollback, and recovery-policy Logcat events without logging visited URLs.
- Isolated unexpected browser background coroutine failures with explicit stack-trace logging; navigation Shields preparation now degrades safely when cosmetic-script generation fails while retaining network filtering.
- Made WebView teardown idempotent and removed unnecessary child-view clearing on renderer-gone destruction; a renderer-gone WebView is never reused.
- Wrapped the full WebView initialization path so provider/settings/profile/client `RuntimeException`s roll back the partial instance rather than escaping the Activity main thread.
- Made runtime settings reconfiguration and post-creation WebView lifecycle calls fail safely with explicit diagnostics.
- Added per-instance Activity/BrowserController identifiers, Android `ApplicationExitInfo` reason diagnostics, and WebView provider version logging to diagnose recreation, duplicate launches, Java/native crashes, ANRs, and system kills without recording browsing data.
- Made WebChrome file/permission/geolocation/fullscreen callbacks reject stale WebView instances; callback failures are logged as `RuntimeException` rather than swallowed broadly.
- Narrowed WebView teardown handling so provider runtime failures are logged while fatal `Error` types are not swallowed; renderer-gone cleanup remains exact-instance and idempotent.
- Fixed two remaining coroutine-cancellation paths in the translation manager/queue and guarded TranslationManager teardown during renderer recovery.
- Added `scripts/check-crash-safety.py` (29 checks) and `docs/CRASH_DIAGNOSTICS.md` with Logcat, `ApplicationExitInfo`, WebView provider and device capture instructions.
- Bumped app version to 2.6.6 (`versionCode=39`) and synchronized CI artifact names.
- No visual redesign, startup animation, homepage, news, or weather changes.

## 2.6.5 — AndroidX SplashScreen import correction

- Fixed `MainActivity.kt` to import `Activity.installSplashScreen()` from `SplashScreen.Companion`; the previous top-level package import was invalid.
- Corrected source-contract and CI preflight checks so they reject the invalid import before Gradle Kotlin compilation.
- Kept the already-valid `androidx.core:core-splashscreen:1.2.0` and `androidx.webkit:webkit:1.18.0` dependencies; no duplicate dependency declarations were added.
- Kept the existing instant splash removal behavior and did not add an intro or exit animation.
- Kept the WebViewCompat import and the CI dependencyInsight gate; the currently uploaded ZIP already contains both.
- Bumped app version to 2.6.5 (`versionCode=38`).

## 2.6.4 — AndroidX compile-classpath and source-selection fix

- Added the missing `androidx.webkit.WebViewCompat` import in `DhyraWebViewController`.
- Updated stable AndroidX WebKit to `1.18.0`; retained the stable `core-splashscreen:1.2.0` dependency. The SplashScreen extension import was corrected in 2.6.5.
- CI now prefers exactly one committed Android source ZIP over any stale Android project tree at repository root.
- Added dependencyInsight gates to confirm WebKit and SplashScreen artifacts are resolved on `:app:debugCompileClasspath` before Kotlin compilation.
- Bumped app version to 2.6.4 (`versionCode=37`).

## 2.6.3 — Renderer monitoring, safer recovery and instant startup

- Fixed the GitHub Actions Kotlin compilation failure in `MainActivity.kt`: explicitly typed the SplashScreen exit callback parameter as `SplashScreenViewProvider`, matching the AndroidX Core SplashScreen 1.2.0 API. The callback still removes the splash immediately without an exit animation.
- Updated the source-contract check to require the explicit callback type and import, preventing the inference regression.
- Added feature-gated `WebViewRenderProcessClient` monitoring for renderer unresponsive/responsive events. DHYRA observes stalls but does not terminate a potentially shared renderer.
- Limited automatic renderer recovery to one attempt per tab within the recovery window to reduce repeated crash loops; manual reload remains available.
- Added main-frame HTTP error handling and Safe Browsing response handling. SSL certificate failures continue to be cancelled, never bypassed.
- Ignored stale page-start/page-finish/network-error callbacks from replaced WebViews or URLs that are no longer current; pending asynchronous Shields preparation is invalidated by Stop/Reload and the newest requested URL wins.
- Cleared renderer-client, WebChromeClient and WebViewClient references during WebView teardown, including renderer-gone cleanup.
- Removed the cold-start logo intro and configured splash-screen removal without an exit animation.
- Added AndroidX Core SplashScreen 1.2.0 for consistent splash behavior on supported Android versions.
- Updated app version to 2.6.3 (versionCode 36).
- Kept the existing UI layout, browser features, privacy profiles, and Home without news/weather.

## 2.6.2 — WebView lifecycle, desktop compatibility and safer callbacks

- Fixed a Kotlin compilation error in `BrowserController.kt`: `DESKTOP_VIEWPORT_SCRIPT` is now a `val` because its raw string initializer calls `trimIndent()`, which is a runtime function and cannot initialize a `const val`.
- Added a source-contract regression check to prevent this invalid `const val` declaration from returning.

- Enabled BackForwardCache and algorithmic darkening only when the installed WebView provider reports support.
- Limited offscreen pre-raster to the selected WebView to avoid raising memory use across background tabs.
- Paused WebView timers only when the whole Activity leaves the foreground; resumed them with the Activity. Tab switches continue to pause/resume only the corresponding WebView because `pauseTimers()` affects every WebView in the process.
- Desktop mode now aligns User-Agent Client Hints with its Linux desktop User-Agent, restores original per-tab hints when returning to mobile, and applies a guarded 980px viewport override after desktop pages finish loading.
- Hardened file chooser, web permission, fullscreen and download callbacks during Activity teardown.
- Added `sms:`, `smsto:`, `geo:` and `market:` to the safe external URI schemes.
- Keeps Android DownloadManager completion notifications and removes the unused app-level notification permission/settings row.
- Removes the unreferenced legacy launcher XML and its duplicate brand bitmap.
- Added defensive BrowserController cleanup in `MainActivity.onDestroy()`.
- Updated app version to 2.6.2 (versionCode 35), the filter updater User-Agent and CI artifact names.
- Kept Android System WebView, existing privacy profiles, Google search defaults, no ads/donations, and a Home page without news or weather.

## 2.6.1 — codebase cleanup and smoother Compose updates

- Split Activity, browser orchestration and app data models into `ui/`, `browser/` and `data/` packages.
- Consolidated three duplicate localized Compose `Text` wrappers into one shared implementation.
- Split the large screens source into Settings, Saved Entries, Downloads and About files.
- Removed unused DNS-over-HTTPS provider presets, no-op download pause/resume APIs, a tab compatibility alias and the unused ProfileInstaller dependency.
- Coalesced WebView progress updates and cached the debug frame budget to reduce repeated work.
- Removed a duplicate brand artwork asset and unused screen imports.
- Updated the release metadata and GitHub Actions APK artifact names to version 2.6.1 (versionCode 34).

## 2.6.0 — renderer recovery, adaptive tab memory, security and benchmarks

- Aligned `:benchmark` Java source/target compatibility and Kotlin `jvmTarget` to JVM 17, matching `:app`.
- Kept the CI Gradle runtime on JDK 21; runtime JDK and emitted bytecode target are intentionally separate.
- Added CI preflight assertions and explicit Java/Kotlin Macrobenchmark compile tasks before assembling the instrumentation APK.

- Fixed `BrowserController.kt` compilation by invoking Android `WebResourceRequest.hasGesture()` as a method (`request.hasGesture()`); retained Kotlin synthetic-property access for `isRedirect`. Updated source-contract regression coverage and API documentation.
- Added exact-instance renderer teardown and bounded automatic recovery for the active tab; manual Reload now rebuilds crashed/hibernated WebViews through the standard navigation and Shields pipeline.
- Replaced the fixed four-WebView cap with an adaptive one-to-three live-WebView policy based on low-RAM device status, process memory headroom and memory class. Inactive tabs use LRU eviction; saved Bundles are discarded under critical/background pressure.
- Sensitive Web permissions now require HTTPS or loopback HTTP origins. Existing SSL cancellation, file access denial, mixed-content blocking, Safe Browsing and SPACE profile isolation remain in place.
- Added debug-only local Activity `FrameMetrics` diagnostics and an opt-in AndroidX Macrobenchmark module for cold/warm startup and frame timing.
- Added an optional GitHub Actions physical-device Macrobenchmark job; normal ZIP-based CI still extracts, tests, lints, builds and repackages on the hosted runner.
- Updated app versionCode 33 / versionName 2.6.0 and synchronized the filter updater User-Agent, CI artifact names and documentation.

## 2.5.4 — local Judol Intelligence and ZIP-first build workflow

- Added an on-device `JudolIntelligence` detector with weighted hostname signals, conservative high-confidence threshold, local exact blocklist/allowlist, IDN normalization, bounded URL input, and explainable assessments. Ambiguous words and path/query terms cannot independently cause automatic blocking.
- Integrated automatic detection only for top-level HTTP(S) documents and popup main-frame destinations; network subresource blocking remains the responsibility of the ABP matcher. Added a persistent Shields-sheet toggle, enabled by default, so users can disable heuristic navigation protection independently of general tracker filtering.
- Added `judol_domains.txt` and `judol_allowlist.txt` local assets. They contain instructions only; no unverified active gambling domains or third-party feed URLs are shipped.
- Added eight Judol Intelligence regression cases and included them in both JUnit and the standalone JVM logic runner.
- Updated the app to versionCode 32 / versionName 2.5.4 and synchronized updater User-Agent and CI artifact names.
- Documented ZIP-only GitHub Actions usage: upload one source ZIP and the workflow YAML separately; the runner safely unpacks, compiles, tests, lints, builds, validates the APK, and uploads APK + clean source ZIP + SHA-256 checksums. Local extraction is not required.

## 2.5.3 — Shields JVM test runner compile fix

- Added `ShieldsFilterEngineTest.runChecks()` as the standalone `BrowserLogicChecks` entry point, invoking all 21 existing JUnit test methods without duplicating JUnit discovery.
- Added an explicit `:app:compileDebugUnitTestKotlin` CI step before `testDebugUnitTest`, so test-source compilation failures are reported as a distinct build stage.
- Added a source-contract regression check that verifies the helper exists and covers every `@Test` method.

- Fixed `BrowserController.kt` compilation: removed the duplicate `@Volatile` annotation on `shieldsFilterEngine`; the property remains volatile for safe publication of immutable filter-engine snapshots across WebView request threads.
- Added a source-contract regression check that fails if the `shieldsFilterEngine` property receives duplicate `@Volatile` annotations.
- Updated the application to versionCode 31 / versionName 2.5.3 and synchronized the filter updater User-Agent, workflow APK names, and documentation.

## 2.5.1 CI workflow audit

- Added `scripts/validate-ci-config.py`, which fails early when Gradle, AGP, Kotlin, JDK, compile SDK, Android Build Tools, wrapper distribution checksum or APK artifact naming drift away from the project configuration.
- The workflow now clears the artifact staging `dist/` directory before copying build outputs, preventing stale APKs or unrelated files from being included in the upload.
- Kept the Android project toolchain pinned to AGP 9.3.1, Kotlin Gradle Plugin 2.4.21, Gradle 9.5.1, JDK 21, Android SDK Platform 37.1 and Build Tools 36.0.0.
- The workflow and embedded copy in the source ZIP are byte-for-byte identical.

## 2.5.1 — regional filter coverage and popup-context correctness

- Added ABPindo as a fourth HTTPS subscription for Indonesian and Malay site coverage, alongside EasyList, EasyPrivacy and Fanboy’s Annoyance List.
- Added `$popup` resource-type handling for the first HTTP(S) document request created through `WebChromeClient.onCreateWindow`; matching uses the opener page's origin for `$third-party` and `domain=` conditions, then drops the popup context so later manual navigation is treated as a normal document.
- Clears popup context on tab release, controller teardown and non-web navigation to prevent stale classification; a blocked popup tab is closed on the UI thread so it does not remain as an empty foreground tab.
- Added a validated filter-context helper and JVM regression coverage for popup resource matching, opener-site domain scope, first/third-party behavior and unsupported regular-expression filters.
- Publishes the immutable filter-engine snapshot through a volatile reference because `shouldInterceptRequest` may execute on WebView background request threads.
- Updated source, updater User-Agent, UI subscription label, CI artifacts and documentation to versionCode 29 / versionName 2.5.1.

## 2.5.0 — expanded Shields ad, tracker and annoyance protection

- Replaced the starter host-only filter matcher with an indexed Adblock Plus subset supporting host/path anchors, wildcards, separator tokens, exceptions, resource types, third-party rules, and domain scopes.
- Added supported domain-scoped and generic CSS cosmetic filtering on completed pages; cosmetic rules are indexed by domain to avoid scanning the full list on every navigation.
- Implemented `$important` precedence and canonicalized `$badfilter` option signatures so exception/disable semantics do not depend on list order or option spacing; `$match-case` signatures retain case sensitivity.
- Added HTTPS subscriptions for EasyList, EasyPrivacy and the official Fanboy’s Annoyance List, bounded downloads, header/size validation, atomic storage, and four-day update cadence on unmetered connections. Manual refresh is available in the Shields sheet.
- Added request-resource classification, filter rule counters, update status, and JVM regression tests for supported syntax, `$important`, `$badfilter`, ID shorthand selectors, child combinators and domain-indexed cosmetic rules.
- Reduced per-request work by indexing generic filters with packed 3/4-character keys, deriving host path/query once, bounding URL matching and cosmetic CSS (64 KiB/page), indexing cosmetic rules by domain, and reusing a static common-suffix table for best-effort first/third-party classification. Site-specific cosmetic selectors take priority over generic selectors.
- Moved Shields controller startup after all dependent properties are initialized and added cancellation/error handling so filter-list failures cannot crash controller construction or leave the update control busy. Blocked-request counter UI updates are coalesced during high-volume request bursts.
- Preserved per-site Shields controls, global tracking protection, popup blocking, and third-party cookie restrictions.
- VersionCode 28 / versionName 2.5.0.

# Changelog

## 2.5.3 — Stage 3 cosmetic and navigation protection (working tree)

- Added `ShieldsContentScript`, a local-only document-start content script gated by `WebViewFeature.DOCUMENT_START_SCRIPT`, with an `onPageFinished` fallback for providers without the feature.
- Injects existing bounded cosmetic CSS before page scripts when supported; uses a MutationObserver and requestAnimationFrame batching, incrementally walking a bounded number of nodes per frame and observing open shadow roots.
- Added destination host hints separated by document/popup, subdocument and image resource types. Anchors (including named browsing targets), iframes and images (using `currentSrc`/`src`) are hidden by destination host rather than generated CSS classes; nearby ad containers are selected only within bounded ancestor/size/text limits.
- Added native top-level destination checks and a DHYRA-controlled blocked page with Continue once and session-only host whitelist actions. Popup creation rejects non-gesture windows and respects the popup-blocker setting; first popup navigation retains opener context for `$popup` rules.
- Kept the script free of JavaScript-to-native bridges and network/storage calls. Added source-contract and JVM tests for typed destination hints and content-script limits.
- Documented runtime feature checks, provider caveats, navigation callback limits, test fixtures and known false-positive/coverage risks in `docs/SHIELDS_STAGE3.md`.
- This is a working-tree Stage 3 change; full Android Gradle tests, lint and APK build must be run before release.

## 2.5.3 — Stage 2 Shields network matcher hardening (working tree)

- Added bounded slash-delimited network regex matching using RE2/J 1.9, with a maximum pattern length, rule-count cap and mandatory-literal indexing. Expressions that cannot be indexed safely are skipped instead of triggering per-request full regex scans.
- Corrected `@@...$document` to act as a page-wide exception, while exception-only modifiers on blocking rules remain no-ops; cosmetic-only exceptions cannot accidentally become network allow rules.
- Merged repeated `domain=` options and retained all included/excluded domains.
- Stopped inferring XHR from POST/PUT/PATCH alone; `Sec-Fetch-Dest` and conservative Accept/URL hints now drive request-type classification.
- Preserved the original three-argument matcher API and existing `BrowserController.shouldInterceptRequest` hook; added an overload to separate popup opener policy context from the actual document URL for `$document` exceptions. Added focused regression tests and `docs/SHIELDS_STAGE2.md` describing syntax coverage, WebView limits, and verification steps.
- Added the RE2/J dependency and its Go License notice. This is a working-tree Stage 2 change; full Gradle/Android build verification remains required before release.


## 2.4.9 — native UI polish, stable theme transitions and favicon-backed homepage

- Standardized browser controls, tab overview, omnibox and overflow-menu icons on Compose Material Icons Outlined.
- Kept Settings pinned at the bottom of the overflow sheet, outside the scrollable action list, so it remains discoverable on compact screens.
- Restored default Material press feedback on Settings rows and changed switch rows to one parent toggle interaction to prevent double toggles.
- Reordered Settings categories to General, Privacy and security, Languages, Downloads, Notifications, Advanced and About.
- Removed Activity-recreating AppCompat night-mode switching; Light/Dark/System default now update the Compose theme in place with 180 ms color transitions, keeping Activity-owned WebViews attached.
- Added a bounded regular-profile favicon cache keyed by normalized host and show available favicons in homepage speed dial/recently visited rows; private-profile icons are not copied into the shared cache. Cached images are scaled to a maximum 128px dimension to limit memory use.
- Updated typography and brand surface tokens with matched light/dark violet accents.
- Updated to versionCode 26 / versionName 2.4.9 and synchronized CI artifact names.

## 2.4.7 — Compose saved-state compile fix

- Fixed the Kotlin compilation error caused by referencing `savedInstanceState` inside the top-level `DhyraApplication()` composable.
- `MainActivity.onCreate()` now passes `isColdLaunch = savedInstanceState == null` into the Compose root; the startup reveal uses that explicit parameter.
- Added source-contract regression checks for Activity-to-Compose saved-state flow and absence of out-of-scope Bundle references.
- CI now runs `:app:compileDebugKotlin` as a dedicated step before unit tests, lint and APK assembly.
- Updated to versionCode 25 / versionName 2.4.7.

## 2.4.6 — homepage, Settings, language and transparent branding

- Rebuilt homepage as a minimal native Compose surface: search/address, speed dial and recently visited only.
- Removed weather/news homepage cards and the associated feed repository.
- Added six rotating flat speed-dial color pairs, dark variants, 54dp tiles and host-based recent-visit deduplication.
- Added three explicit theme choices: Light, Dark and System default, applied via AppCompatDelegate.
- Added searchable app-language choices: System default, English and Bahasa Indonesia. Added locale configuration and resource catalogues; native Compose text and Toasts use the active app locale.
- Replaced logo image assets with the user-provided D/globe/orbit mark on transparent canvases. Reduced adaptive icon/splash occupancy and added a monochrome launcher layer.
- Aligned Settings sections, row touch targets, outlined icons, card borders and accent `#7F77DD`.
- Updated to versionCode 24 / versionName 2.4.6.
- Updated CI to generate Gradle Wrapper in the actual Android project root and accept any source ZIP filename.

## 2.4.5 and earlier

See repository history for previous browser engine, tab management, translation, download and security changes.

## CI hotfix — Macrobenchmark build type lookup

- Fixed `:benchmark` configuration failure caused by `initWith(getByName("release"))` in the `com.android.test` module.
- Defined the instrumentation `benchmark` build type directly; it no longer assumes the app module's build types are shared with the test module.
- Removed the Microbenchmark-only `androidx.benchmark` Gradle plugin from the Macrobenchmark module and root plugin declarations. The `benchmark-macro-junit4` dependency remains.
- Extended CI preflight checks to detect this regression before Gradle configuration.

## Macrobenchmark API import fix

- Removed the invalid `androidx.benchmark.macro.junit4.measureRepeated` import from `DhyraMacrobenchmark.kt`. In Macrobenchmark 1.5.0, `measureRepeated` is a member of `MacrobenchmarkRule`; the call sites remain `benchmarkRule.measureRepeated(...)`.
- Kept `benchmark-macro-junit4:1.5.0` and the `com.android.test` module's `implementation` configuration unchanged: the benchmark rule and metrics already resolved during the reported compile, and the failing symbol was only the nonexistent top-level import.
- Added a source-contract regression check that rejects the invalid import and verifies all three benchmark call sites.


## 2.6.8 — crash-resilience hardening
- Cap simultaneously live WebView instances at two even on high-RAM devices; additional tabs are hibernated and reconstructed lazily.
- Bound in-memory WebView navigation snapshots to a maximum of two globally and one during background hibernation; discard snapshots under memory pressure.
- Keep tab URL/session metadata as the recovery fallback; this reduces retained Bundle pressure without deleting tabs.
- Preserve per-WebView renderer termination cleanup and bounded automatic recovery; do not reuse a renderer-dead WebView.
- Updated app version to 2.6.8 (`versionCode=41`) and synchronized CI artifact names.
- A full Android build/device soak test is still required; zero-crash behavior cannot be guaranteed for all WebView providers, websites, Android builds, and hardware.
