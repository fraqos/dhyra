#!/usr/bin/env python3
"""Source-contract checks for DHYRA stability, UI, localization and CI integration."""
from pathlib import Path
import re
import sys
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]

def read(path: str) -> str:
    file = ROOT / path
    if not file.is_file():
        raise SystemExit(f"Required source file is missing: {path}")
    return file.read_text(encoding="utf-8")

main = read("app/src/main/java/com/dhyra/browser/ui/MainActivity.kt")
models = read("app/src/main/java/com/dhyra/browser/data/AppModels.kt")
home = read("app/src/main/java/com/dhyra/browser/ui/screens/HomeUi.kt")
settings = read("app/src/main/java/com/dhyra/browser/ui/screens/SettingsScreen.kt")
about = read("app/src/main/java/com/dhyra/browser/ui/screens/AboutScreen.kt")
settings_manager = read("app/src/main/java/com/dhyra/browser/core/settings/DhyraSettingsManager.kt")
theme = read("app/src/main/java/com/dhyra/browser/ui/theme/Theme.kt")
webview_policy = read("app/src/main/java/com/dhyra/browser/core/engine/DhyraWebViewController.kt")
mode_manager = read("app/src/main/java/com/dhyra/browser/core/network/WebViewModeManager.kt")
controller = read("app/src/main/java/com/dhyra/browser/browser/BrowserController.kt")
mark = read("app/src/main/java/com/dhyra/browser/ui/components/DhyraMark.kt")
build = read("app/build.gradle.kts")
manifest = read("app/src/main/AndroidManifest.xml")
workflow = read(".github/workflows/build.yml")
shields_engine = read("app/src/main/java/com/dhyra/browser/core/shields/ShieldsFilterEngine.kt")
shields_manager = read("app/src/main/java/com/dhyra/browser/core/shields/ShieldsFilterManager.kt")
shields_ui = read("app/src/main/java/com/dhyra/browser/ui/components/SheetsUi.kt")
shields_tests = read("app/src/test/java/com/dhyra/browser/ShieldsFilterEngineTest.kt")
judol_engine = read("app/src/main/java/com/dhyra/browser/core/shields/JudolIntelligence.kt")
judol_tests = read("app/src/test/java/com/dhyra/browser/JudolIntelligenceTest.kt")
strings_en = read("app/src/main/res/values-en/strings.xml")
strings_default = read("app/src/main/res/values/strings.xml")
strings_id = read("app/src/main/res/values-id/strings.xml")
locale_config = read("app/src/main/res/xml/locales_config.xml")
localized_text = read("app/src/main/java/com/dhyra/browser/ui/localization/LocalizedUiText.kt")
resolver_tests = read("app/src/test/java/com/dhyra/browser/BrowserAddressResolverTest.kt")
benchmark_source = read("benchmark/src/main/java/com/dhyra/browser/benchmark/DhyraMacrobenchmark.kt")
benchmark_gradle = read("benchmark/build.gradle.kts")
omnibox = read("app/src/main/java/com/dhyra/browser/ui/components/OmniboxUi.kt")
tab_memory_policy = read("app/src/main/java/com/dhyra/browser/core/tabs/DhyraTabMemoryPolicy.kt")
tab_memory_tests = read("app/src/test/java/com/dhyra/browser/TabMemoryPolicyTest.kt")

def xml(path: str):
    return ET.parse(ROOT / path).getroot()

checks = {
    "orchestration, UI and data models live in dedicated packages": (
        "package com.dhyra.browser.browser" in controller
        and "package com.dhyra.browser.ui" in main
        and "package com.dhyra.browser.data" in models
        and 'android:name=".ui.MainActivity"' in manifest
    ),
    "WebView progress updates are bucketed before publishing Compose state": (
        "ProgressDisplayPolicy.bucket(newProgress)" in controller
        and "class ProgressDisplayPolicyTest" in read("app/src/test/java/com/dhyra/browser/ProgressDisplayPolicyTest.kt")
    ),
    "debug frame monitor caches refresh-rate frame budget": (
        "frameBudgetNanos" in read("app/src/main/java/com/dhyra/browser/core/performance/DhyraFrameMetricsMonitor.kt")
        and "display?.refreshRate" not in read("app/src/main/java/com/dhyra/browser/core/performance/DhyraFrameMetricsMonitor.kt").split("private val frameListener")[1].split("fun start")[0]
    ),
    "unsupported no-op DNS and download pause APIs are removed": (
        "DnsOverHttpsProvider" not in read("app/src/main/java/com/dhyra/browser/core/network/PrivacyHeaders.kt")
        and "DownloadActions" not in read("app/src/main/java/com/dhyra/browser/core/downloads/DownloadSupport.kt")
        and not (ROOT / "app/src/main/java/com/dhyra/browser/core/tabs/TabSelection.kt").exists()
    ),
    "unused ProfileInstaller dependency is removed without claiming a Baseline Profile": (
        "profileinstaller" not in build.lower()
    ),
    "omnibox submits from IME Go and physical keyboard Enter": (
        "KeyboardActions(onGo = { onSubmit() })" in omnibox
        and "ImeAction.Go" in omnibox
        and "Key.Enter" in omnibox
        and "KeyEventType.KeyUp" in omnibox
        and ".onPreviewKeyEvent" in omnibox
    ),
    "cold launch has no logo intro overlay": (
        "showOpeningIntro" not in main
        and "DhyraMark(size = 64.dp)" not in main
        and "private fun DhyraApplication()" in main
        and "installSplashScreen().setOnExitAnimationListener { splashView: SplashScreenViewProvider ->" in main
        and "import androidx.core.splashscreen.SplashScreenViewProvider" in main
        and "splashView.remove()" in main
    ),
    "Composable body does not reference Activity savedInstanceState out of scope": (
        "if (savedInstanceState == null)" not in main
        and "savedInstanceState" not in main.split("private fun DhyraApplication()", 1)[1]
    ),
    "theme unit tests assert the current Light Dark and System default values": all(
        value in resolver_tests for value in (
            'normalizeTheme(null) == "System default"',
            'normalizeTheme("System") == "System default"',
            'normalizeTheme("Light") == "Light"',
            'normalizeTheme("Dark") == "Dark"',
        )
    ),
    "obsolete homepage RSS repository is not referenced by JVM tests": "HomeFeedRepository" not in resolver_tests,
    "homepage is native Compose and contains the three expected sections": all(
        item in home for item in ("R.string.search_or_enter_address", "R.string.speed_dial", "R.string.recently_visited")
    ),
    "homepage shows a compact dhyra brand header and cached site favicons": (
        "DhyraMark(size = 28.dp)" in home
        and "faviconForUrl(site.url)" in home
        and "faviconForUrl(entry.url)" in home
        and "faviconForUrl = controller::faviconForUrl" in main
    ),
    "favicon cache is bounded, host keyed and excludes space profile": (
        "faviconsByHost" in controller
        and "size > 64" in controller
        and "!isPrivate && icon != null" in controller
        and "override fun onReceivedIcon" in controller
    ),
    "cached site favicons are downscaled to limit bitmap memory": (
        "private fun compactFavicon(bitmap: Bitmap): Bitmap" in controller
        and "maxDimension <= 128" in controller
        and "Bitmap.createScaledBitmap(bitmap, width, height, true)" in controller
    ),
    "weather/news UI and feed service have been removed": (
        "weather" not in home.lower() and "news" not in home.lower()
        and not (ROOT / "app/src/main/java/com/dhyra/browser/core/home/HomeFeedRepository.kt").exists()
        and "HomeFeedRepository" not in main
    ),
    "recently visited deduplicates by normalized domain": all(
        value in home for value in ("dedupeRecentByDomain(recent)", "Uri.parse(entry.url).host", "www.", "removePrefix(prefix)")
    ),
    "recently visited is rendered in one single bordered card with row dividers": all(
        value in home for value in ("RoundedCornerShape(12.dp)", "BorderStroke(0.5.dp", "HorizontalDivider(", "uniqueRecent.take(5)")
    ),
    "six speed dial colors and labels are flat and rotated sequentially": all(
        value in home for value in (
            "0xFFE6F1FB", "0xFF0C447C", "0xFFFAECE7", "0xFF712B13",
            "0xFFF1EFE8", "0xFF444441", "0xFFEEEDFE", "0xFF3C3489",
            "0xFFE1F5EE", "0xFF085041", "0xFFFBEAF0", "0xFF72243E",
            "SPEED_DIAL_PALETTE[index % SPEED_DIAL_PALETTE.size]", ".size(54.dp)"
        )
    ),
    "speed dial dark colors use a separate high-contrast variant": "fun forMode(dark: Boolean)" in home and "Color(0xFF21364B)" in home,
    "homepage vertical rhythm and horizontal margins are 16/24dp": "padding(horizontal = 16.dp)" in home and "Arrangement.spacedBy(24.dp)" in home,
    "theme selector contains only Light, Dark and System default": 'THEME_OPTIONS = listOf("Light", "Dark", "System default")' in models,
    "theme normalization migrates previous System and AMOLED values": all(
        value in settings_manager for value in ('"Light" -> "Light"', '"Dark", "AMOLED" -> "Dark"', '"System", "System default"')
    ),
    "theme changes stay in Compose and do not recreate the Activity or destroy WebViews": (
        "DhyraTheme(state.theme)" in main
        and "Theme changes are rendered by DhyraTheme without AppCompatDelegate recreation" in main
        and "AppCompatDelegate.setDefaultNightMode" not in main
        and "animateColorAsState" in theme
        and "tween(180" in theme
    ),
    "Compose theme uses explicit Light Dark and system fallback": '"Light" -> false' in theme and '"Dark" -> true' in theme and 'isSystemInDarkTheme()' in theme,
    "Settings app language picker offers system English and Indonesian with search": all(
        value in settings for value in ("AppLanguageDialog", '"system" to stringResource', '"en" to stringResource', '"id" to stringResource', "R.string.search_languages")
    ),
    "application locale is set and auto-persisted via AppCompatDelegate": all(
        value in main for value in ("AppCompatDelegate.setApplicationLocales", "LocaleListCompat.forLanguageTags", 'key == "app_language"')
    ),
    "AppCompatActivity uses the backward-compatible locale storage service": "AppCompatActivity" in main and "AppLocalesMetadataHolderService" in manifest and "autoStoreLocales" in manifest,
    "supported language configuration is explicit": 'android:localeConfig="@xml/locales_config"' in manifest and '<locale android:name="en"' in locale_config and '<locale android:name="id"' in locale_config,
    "English and Indonesian string resource files are present": 'name="search_or_enter_address"' in strings_en and 'name="search_or_enter_address"' in strings_id and 'name="settings"' in strings_id and 'name="app_name">dhyra<' in strings_default,
    "Compose Text surfaces resolve localized Android resources": "internal fun Text(" in localized_text and "localizeUiText(text)" in localized_text and not (ROOT / "app/src/main/java/com/dhyra/browser/LocalizedText.kt").exists() and not (ROOT / "app/src/main/java/com/dhyra/browser/ui/screens/LocalizedText.kt").exists() and not (ROOT / "app/src/main/java/com/dhyra/browser/ui/components/LocalizedText.kt").exists() and "localizePlainUiText" in main,
    "all private-mode user-facing labels keep space lowercase": not re.search(r'"[^"\\n]*\\b(?:SPACE|Space)\\b[^"\\n]*"', main + settings + home + read("app/src/main/java/com/dhyra/browser/ui/screens/TabsUi.kt") + read("app/src/main/java/com/dhyra/browser/ui/components/SheetsUi.kt")),
    "Settings sections are grouped into subtle cards": all(
        value in settings for value in ("private fun SettingsGroup", "RoundedCornerShape(12.dp)", "BorderStroke(0.5.dp", "padding(top = 24.dp")
    ),
    "overflow menu keeps Settings fixed outside the scroll list": (
        "LazyColumn(" in read("app/src/main/java/com/dhyra/browser/ui/components/SheetsUi.kt")
        and "MenuRow(Icons.Outlined.Settings, \"Settings\", emphasized = true)" in read("app/src/main/java/com/dhyra/browser/ui/components/SheetsUi.kt")
    ),
    "browser navigation, tabs, omnibox and menu use outlined icon variants": all(
        "Icons.Default." not in read(path) and "material.icons.filled" not in read(path)
        for path in (
            "app/src/main/java/com/dhyra/browser/ui/screens/BrowserUi.kt",
            "app/src/main/java/com/dhyra/browser/ui/screens/TabsUi.kt",
            "app/src/main/java/com/dhyra/browser/ui/components/OmniboxUi.kt",
            "app/src/main/java/com/dhyra/browser/ui/components/SheetsUi.kt",
        )
    ),
    "Settings uses outlined icons and the shared theme accent": all(
        value in settings for value in ("Icons.Outlined.Download", "Icons.Outlined.Search", "tint = cs.primary", "checkedThumbColor = cs.primary")
    ),
    "Settings rows have natural press feedback and switches do not double-toggle": (
        ".clickable(onClick = onClick)" in settings
        and ".toggleable(" in settings
        and "onValueChange = onChange" in settings
        and "onCheckedChange = null" in settings
        and "indication = null" not in settings
    ),
    "Settings category order places privacy directly after general": (
        settings.index('SettingsGroup("General"') < settings.index('SettingsGroup("Privacy and security"')
        < settings.index('SettingsGroup("Languages"')
    ),
    "theme is in General and language is a searchable Languages dialog": 'SettingRow(Icons.Outlined.Brightness6, "Theme"' in settings and "AppLanguageDialog(" in settings and 'SettingsGroup("Languages"' in settings,
    "startup uses the existing transparent brand asset without a Compose intro animation": (
        "dhyra_brand_art_transparent" in mark
        and "showOpeningIntro" not in main
        and "DhyraMark(size = 64.dp)" not in main
    ),
    "launcher art is transparent and density-aware": all(
        (ROOT / f"app/src/main/res/drawable-{density}/dhyra_launcher_foreground.webp").is_file()
        for density in ("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi")
    ) and "<monochrome android:drawable=\"@drawable/dhyra_launcher_monochrome\"" in read("app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml"),
    "splash art is transparent and density-aware in day and night resources": all(
        (ROOT / f"app/src/main/res/drawable-{density}/dhyra_splash_logo.webp").is_file()
        for density in ("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi")
    ) and all("@drawable/dhyra_splash_logo" in read(f"app/src/main/res/{folder}/styles.xml") for folder in ("values-v31", "values-night-v31")),
    "app uses the user logo as canonical About artwork": "dhyra_brand_art_transparent" in about and "ContentScale.Fit" in about,
    "unused legacy launcher bitmap and XML wrapper are removed": not Path("app/src/main/res/drawable/ic_launcher_legacy.xml").exists() and not Path("app/src/main/res/drawable-nodpi/dhyra_brand_art.png").exists(),
    "light/dark brand colors have dedicated accessible variants": (
        "LightBrandViolet = Color(0xFF6F68C8)" in theme
        and "DarkBrandViolet = Color(0xFFAAA4FF)" in theme
        and "#6F68C8" in read("app/src/main/res/values/colors.xml")
        and "#AAA4FF" in read("app/src/main/res/values-night/colors.xml")
    ),
    "WebView uses normal cache and disables deprecated Web SQL Database": "cacheMode = if (isPrivate) WebSettings.LOAD_NO_CACHE else WebSettings.LOAD_DEFAULT" in webview_policy and "databaseEnabled = false" in webview_policy and "domStorageEnabled = true" in webview_policy,
    "inactive WebView tabs receive onPause and selected tab resumes": "runCatching { previousView.onPause() }" in controller and "runCatching { it.onResume() }" in controller,
    "WebView BFCache and algorithmic darkening use runtime feature checks": (
        "WebViewFeature.BACK_FORWARD_CACHE" in webview_policy
        and "WebSettingsCompat.setBackForwardCacheEnabled" in webview_policy
        and "WebViewFeature.ALGORITHMIC_DARKENING" in webview_policy
        and "WebSettingsCompat.setAlgorithmicDarkeningAllowed" in webview_policy
    ),
    "offscreen pre-raster is limited to the selected WebView": (
        "WebViewFeature.OFF_SCREEN_PRERASTER" in webview_policy
        and "setOffscreenPreRaster(view.settings, enabled)" in webview_policy
        and "setActiveRenderingHints(previousView, enabled = false)" in controller
        and "setActiveRenderingHints(it, enabled = true)" in controller
    ),
    "host pause/resume pairs process-wide WebView timers only at Activity lifecycle": (
        "process-wide across every WebView" in controller
        and "it.pauseTimers()" in controller
        and "it.resumeTimers()" in controller
    ),
    "desktop mode aligns UA Client Hints and restores per-tab defaults": (
        "WebViewFeature.USER_AGENT_METADATA" in mode_manager
        and "UserAgentMetadata.Builder(defaults)" in mode_manager
        and '.setMobile(false)' in mode_manager
        and '.setPlatform("Linux")' in mode_manager
        and "defaultMetadataByTab.remove(tabId)" in mode_manager
    ),
    "desktop mode applies a guarded 980px viewport only on desktop pages": (
        "DESKTOP_VIEWPORT_SCRIPT" in controller
        and "meta.setAttribute('content', 'width=980')" in controller
        and "?.isDesktop == true && isWebUrl(finalUrl)" in controller
    ),
    "desktop viewport script is a runtime val because trimIndent is not a const initializer": (
        'private val DESKTOP_VIEWPORT_SCRIPT = """' in controller
        and 'private const val DESKTOP_VIEWPORT_SCRIPT' not in controller
        and '""".trimIndent()' in controller
    ),
    "file chooser and permission callbacks fail safely during Activity teardown": (
        "activity.isFinishing || activity.isDestroyed" in controller
        and "filePathCallback.onReceiveValue(null)" in controller
        and "callback.invoke(origin, false, false)" in controller
    ),
    "DownloadManager owns completion notifications without unused app permission or settings UI": (
        "setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)" in read("app/src/main/java/com/dhyra/browser/core/downloads/DhyraDownloadManager.kt")
        and "POST_NOTIFICATIONS" not in manifest
        and "onNotifications" not in main
        and "notificationRows" not in read("app/src/main/java/com/dhyra/browser/ui/screens/SettingsScreen.kt")
    ),
    "external links support common contact and geo schemes": all(
        scheme in controller for scheme in ("mailto", "tel", "sms", "smsto", "geo", "market")
    ),
    "activity teardown defensively destroys its browser controller": (
        "browserController?.destroy()" in main
    ),
    "activity hardware acceleration remains enabled": 'android:hardwareAccelerated="true"' in manifest,
    "app version and build artifact are synchronized": 'versionName = "2.6.9"' in build and 'versionCode = 42' in build and "dhyra-v2.6.9.apk" in workflow,
    "release version omits debug suffix and shrinker remains enabled": 'versionNameSuffix = ""' in build and 'versionNameSuffix = "-debug"' in build and 'isMinifyEnabled = true' in build and 'isShrinkResources = true' in build,
    "Gradle wrapper is generated in real extracted project root": "Generate and verify Gradle Wrapper in the real dhyra project" in workflow and "gradle --no-daemon --stacktrace wrapper" in workflow and "TEMP_WRAPPER_DIR" not in workflow,
    "workflow uses one manual trigger to prevent duplicate push and manual builds": (
        "workflow_dispatch:" in workflow
        and "  push:" not in workflow
        and "  pull_request:" not in workflow
    ),
    "workflow extracts ZIP safely and finds Android root": all(
        value in workflow for value in ("zipfile.ZipFile", "archive_has_android_root", "AndroidManifest.xml", "Unsafe ZIP entry")
    ),
    "CI explicitly compiles Kotlin before tests lint and APK": all(task in workflow for task in (":app:compileDebugKotlin", ":app:compileDebugUnitTestKotlin", "testDebugUnitTest", "lintDebug", "assembleDebug")),
    "workflow uploads APK source archive and checksums": all(
        value in workflow for value in ("dhyra-source.zip", "SHA256SUMS.txt", "actions/upload-artifact@v7.0.2", "if-no-files-found: error")
    ),
    "release signing remains opt-in and secret-backed": all(
        value in workflow for value in ("DHYRA_RELEASE_KEYSTORE_BASE64", "DHYRA_RELEASE_STORE_PASSWORD", "DHYRA_RELEASE_KEY_ALIAS", "DHYRA_RELEASE_KEY_PASSWORD")
    ) and "DHYRA_RELEASE_STORE_FILE" in build,
    "ABP popup rules are scoped to the first popup document and regex filters use the bounded matcher": (
        "ResourceType.POPUP" in shields_engine
        and "isPopup: Boolean = false" in shields_engine
        and "popupTabIds.remove(id)" in controller
        and "popupTabIds.add(newId)" in controller
        and "popupOpenerUrls[newId]" in controller
        and "filteringPageUrl(sourcePageUrl, openerUrl, popupNavigation)" in controller
        and "fun filteringPageUrl(" in shields_engine
        and "popupBlocker || !isUserGesture" in controller
        and "patternPart.startsWith('/') && patternPart.endsWith('/')" in shields_engine
        and "popupRulesOnlyApplyToTheFirstPopupDocumentAndRegexIsSupported" in shields_tests
    ),
    "Shields immutable engine snapshot is safely published across WebView request threads": "@Volatile private var shieldsFilterEngine" in controller,
    "Shields immutable engine snapshot uses exactly one non-repeatable Volatile annotation": (
        "@Volatile private var shieldsFilterEngine" in re.sub(r"\s+", " ", controller)
        and "@Volatile @Volatile private var shieldsFilterEngine" not in re.sub(r"\s+", " ", controller)
    ),
    "Popup opener context is cleared on tab release, controller teardown and non-HTTP navigation": all(
        value in controller for value in (
            "popupOpenerUrls.remove(tab.id)", "popupTabIds.clear()", "popupOpenerUrls.clear()",
            "isAboutBlankBootstrap", "popupOpenerUrls.remove(id)"
        )
    ),
    "Shields parser supports host/path anchors, wildcards, and ABP separator": all(
        value in shields_engine for value in ("startsWith(\"||\")", "globMatches", "pattern[p] == '*'", "pattern[p] == '^'")
    ),
    "Shields parser supports exceptions, resource types, third-party and domain scopes": all(
        value in shields_engine for value in ("exception", "includedTypes", "excludedTypes", "thirdParty", "domainScope", "domain=", "important")
    ),
    "Shields parser has generic-rule indexing and CSS cosmetic filters": all(
        value in shields_engine for value in ("genericByThreeCharKey", "genericByFourCharKey", "packChars", "cosmeticByDomain", "cosmeticCssFor", "MAX_COSMETIC_SELECTORS_PER_PAGE", "#@#")
    ),
    "Shields manager downloads EasyList, EasyPrivacy, Fanboy Annoyance and ABPindo over HTTPS": all(
        value in shields_manager for value in (
            "https://easylist.to/easylist/easylist.txt",
            "https://easylist.to/easylist/easyprivacy.txt",
            "https://secure.fanboy.co.nz/fanboy-annoyance.txt",
            "https://raw.githubusercontent.com/ABPindo/indonesianadblockrules/master/subscriptions/abpindo.txt",
            "HttpURLConnection",
        )
    ),
    "Filter updates are size-limited, validated and atomically stored": all(
        value in shields_manager for value in ("MAX_LIST_BYTES", "MIN_RULE_LINES", "[Adblock Plus", ".tmp", "Files.move", "ATOMIC_MOVE", "REPLACE_EXISTING", "READ_TIMEOUT_MS")
    ),
    "Automatic filter updates are restricted to unmetered networks and four-day cadence": all(
        value in shields_manager for value in ("NET_CAPABILITY_NOT_METERED", "UPDATE_INTERVAL_MILLIS", "updateIfDue")
    ),
    "Shields controller initializes its coroutine scope and request state before launching updates": (
        controller.index("private val shieldsUpdateScope") < controller.index("init {")
        and controller.index("private val pageUrls") < controller.index("init {")
        and controller.index("@Volatile var trackingProtection = true") < controller.index("init {")
        and "shieldsUpdateScope.launch" in controller
        and "catch (cancelled: CancellationException)" in controller
    ),
    "Shields request interception classifies resource type and page context": all(
        value in controller for value in (
            "classifyRequest(", "shieldsFilterEngine.shouldBlock(",
            "ShieldsFilterEngine.filteringPageUrl(sourcePageUrl, openerUrl, popupNavigation)",
            "popupOpenerUrls.remove(id)", "popupTabIds.remove(id)", "documentUrl = if (request.isForMainFrame) url else filterPageUrl"
        )
    ),
    "Shields injects document-start CSS and bounded destination content script": all(
        value in controller for value in (
            "cosmeticCssFor(pageUrl)", "ShieldsContentScript.build(",
            "WebViewCompat.addDocumentStartJavaScript", "WebViewFeature.DOCUMENT_START_SCRIPT",
            "applyCosmeticFilters(id, view, finalUrl, isPrivate)"
        )
    ),
    "Shields document-start content script is local-only and frame-batched": all(
        value in read("app/src/main/java/com/dhyra/browser/core/shields/ShieldsContentScript.kt")
        for value in ("MutationObserver", "requestAnimationFrame", "document.createTreeWalker", "document.createTreeWalker(root, NodeFilter.SHOW_ELEMENT)", "data-dhyra-shields-hidden")
    ) and all(
        value not in read("app/src/main/java/com/dhyra/browser/core/shields/ShieldsContentScript.kt")
        for value in ("fetch(", "XMLHttpRequest", "sendBeacon(", "addJavascriptInterface")
    ),
    "Blocked main-frame navigation exposes continue-once and session whitelist actions": all(
        value in controller for value in (
            "dhyra-shields://continue", "dhyra-shields://whitelist",
            "bypassMainFrameOnce[tabId] = targetUrl", "overrides[host] = false",
            "wasRedirect = request.isRedirect", "hasUserGesture = request.hasGesture()"
        )
    ),
    "WebResourceRequest.hasGesture is invoked as a method, not a synthetic property": (
        controller.count("val hasUserGesture = request.hasGesture()") == 1
        and "val hasUserGesture = request.hasGesture\n" not in controller
    ),
    "Cosmetic rules prioritize site selectors and emit bounded valid CSS": (
        "MAX_COSMETIC_CSS_BYTES = 64 * 1024" in shields_engine
        and "pageRules.addAll(genericCosmeticRules)" in shields_engine
        and "selectors.append(declaration)" in shields_engine
        and "selector.none" in shields_engine
    ),
    "Blocked-request counter UI updates are coalesced during resource bursts": (
        "pendingShieldCounterUpdates" in controller
        and "SHIELDS_COUNTER_UI_INTERVAL_MS = 250L" in controller
        and "scheduleShieldCounterUiUpdate(id)" in controller
    ),
    "Shields sheet exposes rule counts, last update and manual list refresh": all(
        value in shields_ui for value in ("Protection lists", "networkRuleCount", "cosmeticRuleCount", "Update protection lists", "onUpdateLists")
    ),
    "Adblock unit tests cover resource type, exceptions, domain rules, wildcards and cosmetics": all(
        value in shields_tests for value in (
            "supportsResourceTypeOptionsAndNegations",
            "exceptionsOverrideBlockingRulesRegardlessOfOrder",
            "importantBlockingRulesCannotBeOverriddenByExceptions",
            "badfilterPreservesCaseForMatchCaseRules",
            "domainCosmeticRulesAreIndexedAndRespectSubdomains",
            "supportsCosmeticRulesAndDomainExceptions",
            "classifiesCommonWebViewRequestTypes",
            "cosmeticSelectorsAreCombinedIntoValidCssAndSupportChildCombinators",
            "siteSpecificCosmeticsArePrioritizedBeforeLargeGenericLists",
        )
    ),
    "App version and CI artifact names are synchronized for 2.6.9": (
        'versionName = "2.6.9"' in build and "versionCode = 42" in build and "dhyra-v2.6.9.apk" in workflow
    ),
    "renderer recovery cleans the failed WebView and rate-limits automatic reloads": (
        "onRenderProcessGone" in controller
        and "releaseAfterRendererGone" in controller
        and "RendererRecoveryPolicy" in controller
        and "loadInitialUrl = true" in controller
    ),
    "renderer responsiveness is monitored with AndroidX feature detection": (
        "WEB_VIEW_RENDERER_CLIENT_BASIC_USAGE" in controller
        and "import androidx.webkit.WebViewRenderProcess" in controller
        and "onRenderProcessUnresponsive" in controller
        and "onRenderProcessResponsive" in controller
        and "without killing the renderer" in controller
    ),
    "main-frame HTTP and Safe Browsing errors are handled explicitly": (
        "onReceivedHttpError" in controller
        and "handleMainFrameHttpError" in controller
        and "onSafeBrowsingHit" in controller
        and "backToSafety(true)" in controller
    ),
    "stale WebView callbacks are rejected": (
        "isCurrentPageCallback" in controller
        and "webViews[tabId] !== view" in controller
    ),
    "newest navigation wins while asynchronous Shields scripts are prepared": (
        "pendingNavigationTargets[tabId] = targetUrl" in controller
        and "isExpectedNavigationCallback" in controller
        and "navigationGenerations.getOrPut(tabId)" in controller
        and "fun stop()" in controller
        and "pendingNavigationTargets.remove(tabId)" in controller
    ),
    "WebView teardown clears renderer and host callback references": (
        "setWebViewRenderProcessClient(view, null)" in webview_policy
        and "view.webChromeClient = null" in webview_policy
        and "view.destroy()" in webview_policy
    ),
    "AndroidX WebKit dependency is declared and WebViewCompat is imported by controller": (
        'implementation("androidx.webkit:webkit:1.18.0")' in build
        and "import androidx.webkit.WebViewCompat" in read("app/src/main/java/com/dhyra/browser/core/engine/DhyraWebViewController.kt")
        and "WebViewCompat.setWebViewRenderProcessClient" in read("app/src/main/java/com/dhyra/browser/core/engine/DhyraWebViewController.kt")
    ),
    "SplashScreen dependency and extension import are both present": (
        'implementation("androidx.core:core-splashscreen:1.2.0")' in build
        and "import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen" in main
        and "import androidx.core.splashscreen.installSplashScreen" not in main
        and "installSplashScreen().setOnExitAnimationListener" in main
    ),
    "CI verifies AndroidX artifacts on the app compile classpath before Kotlin compilation": (
        "Verify required AndroidX dependencies on app compile classpath" in workflow
        and "androidx.webkit:webkit:1.18.0" in workflow
        and "androidx.core:core-splashscreen:1.2.0" in workflow
        and workflow.index("Verify required AndroidX dependencies on app compile classpath") < workflow.index(":app:compileDebugKotlin")
    ),
    "CI prefers a committed project ZIP over a possibly stale extracted repository root": (
        "Prefer exactly one committed Android source ZIP when one exists" in workflow
        and "prioritizing the committed source ZIP" in workflow
        and "repository root (no project ZIP found)" in workflow
    ),
    "splash screen is removed without an exit animation": (
        "installSplashScreen().setOnExitAnimationListener { splashView: SplashScreenViewProvider ->" in main
        and "import androidx.core.splashscreen.SplashScreenViewProvider" in main
        and "splashView.remove()" in main
        and 'android:theme="@style/AppTheme.Starting"' in manifest
        and 'name="AppTheme.Starting" parent="Theme.SplashScreen"' in read("app/src/main/res/values/styles.xml")
        and 'name="postSplashScreenTheme">@style/AppTheme</item>' in read("app/src/main/res/values/styles.xml")
        and 'windowSplashScreenAnimationDuration">0</item>' in read("app/src/main/res/values-v31/styles.xml")
        and 'windowSplashScreenAnimationDuration">0</item>' in read("app/src/main/res/values-night-v31/styles.xml")
    ),
    "tab WebView limit adapts to device memory and evicts inactive LRU tabs": (
        "DhyraTabMemoryPolicy.maxLiveWebViews" in controller
        and "DhyraTabMemoryPolicy.evictionOrder" in controller
        and "TRIM_MEMORY_RUNNING_LOW" in controller
    ),
    "normal devices keep two live WebViews at 768 MiB headroom without weakening emergency guards": (
        "availableMemoryBytes >= 768L * MIB" in tab_memory_policy
        and "availableMemoryBytes < 384L * MIB" in tab_memory_policy
        and "isLowRamDevice || lowMemory || memoryClassMb < 192" in tab_memory_policy
        and "normalDeviceKeepsTwoLiveWebViewsAtTheDocumentedHeadroomBoundary" in tab_memory_tests
        and "availableMemoryBytes = 767L * mib" in tab_memory_tests
    ),
    "sensitive web permissions require secure origins": (
        "canRequestSensitiveWebFeature(request.origin?.toString())" in controller
        and "canRequestSensitiveWebFeature(origin)" in controller
    ),
    "frame timing is measured locally in debug builds": (
        "DhyraFrameMetricsMonitor" in main
        and "WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG)" in main
        and "FrameMetrics.TOTAL_DURATION" in read("app/src/main/java/com/dhyra/browser/core/performance/DhyraFrameMetricsMonitor.kt")
    ),
    "macrobenchmark module provides startup and frame timing measurements": (
        ':benchmark' in read("settings.gradle.kts")
        and "StartupTimingMetric" in read("benchmark/src/main/java/com/dhyra/browser/benchmark/DhyraMacrobenchmark.kt")
        and "FrameTimingMetric" in read("benchmark/src/main/java/com/dhyra/browser/benchmark/DhyraMacrobenchmark.kt")
    ),
    "Macrobenchmark 1.5 uses MacrobenchmarkRule member measureRepeated without invalid top-level import": (
        "import androidx.benchmark.macro.junit4.MacrobenchmarkRule" in benchmark_source
        and not any(
            line.strip() == "import androidx.benchmark.macro.junit4.measureRepeated"
            for line in benchmark_source.splitlines()
        )
        and benchmark_source.count("benchmarkRule.measureRepeated(") == 3
        and 'androidx.benchmark:benchmark-macro-junit4:1.5.0' in benchmark_gradle
    ),
    "Macrobenchmark Java and Kotlin compile to the same JVM 17 bytecode target": all(
        value in read("benchmark/build.gradle.kts") for value in (
            "sourceCompatibility = JavaVersion.VERSION_17",
            "targetCompatibility = JavaVersion.VERSION_17",
            "jvmTarget.set(JvmTarget.JVM_17)",
        )
    ),
    "GitHub Actions offers optional physical-device Macrobenchmark execution": (
        "run_macrobenchmark" in workflow
        and "runs-on: [self-hosted, linux, android-physical]" in workflow
        and ":benchmark:connectedBenchmarkAndroidTest" in workflow
        and "ro.kernel.qemu" in workflow
        and "android.experimental.self-instrumenting" in read("benchmark/build.gradle.kts")
        and "profileinstaller" not in read("app/build.gradle.kts").lower()
        and "<profileable android:shell=\"true\" />" in read("app/src/benchmark/AndroidManifest.xml")
    ),
    "ShieldsFilterEngineTest exposes runChecks for BrowserLogicChecks and invokes all JUnit tests": (
        "ShieldsFilterEngineTest().runChecks()" in read("app/src/test/java/com/dhyra/browser/BrowserLogicChecks.kt")
        and len(re.findall(r"(?m)^    @Test\s+    fun ([A-Za-z0-9_]+)\(", shields_tests)) >= 31
        and all(
            f"{name}()" in re.search(r"(?ms)^    fun runChecks\(\)\s*\{(.*?)^    \}", shields_tests).group(1)
            for name in re.findall(r"(?m)^    @Test\s+    fun ([A-Za-z0-9_]+)\(", shields_tests)
        )
    ),
    "ShieldsContentScriptTest is included in the standalone JVM regression runner": (
        "ShieldsContentScriptTest().runChecks()" in read("app/src/test/java/com/dhyra/browser/BrowserLogicChecks.kt")
        and "fun runChecks()" in read("app/src/test/java/com/dhyra/browser/ShieldsContentScriptTest.kt")
    ),
    "Judol intelligence blocks only high-confidence host signals and not ambiguous path-only terms": (
        "hasDomainAnchor && score >= blockThreshold" in judol_engine
        and "URL path/query context can raise REVIEW but never independently produce BLOCK" in judol_engine
        and "slot-ambiguous" in judol_engine
        and "toto" not in judol_engine.lower()
    ),
    "Judol allowlist overrides exact blocklist and heuristic matching": (
        "matchesDomain(host, allowedDomains)" in judol_engine
        and "matchesDomain(host, blockedDomains)" in judol_engine
        and judol_engine.index("allowedDomains)") < judol_engine.index("blockedDomains)")
    ),
    "Judol heuristic runs only for top-level navigation and has a user preference": (
        "request.isForMainFrame && siteJudolEnabled" in controller
        and "private fun judolEnabledForSite" in controller
        and "judolProtection = initialPreferences[JUDOL_PROTECTION_KEY] ?: true" in main
        and "Block high-confidence gambling sites" in shields_ui
    ),
    "Judol local domain files are bundled and no remote list URL is configured": (
        (ROOT / "app/src/main/assets/judol_domains.txt").is_file()
        and (ROOT / "app/src/main/assets/judol_allowlist.txt").is_file()
        and "https://" not in read("app/src/main/assets/judol_domains.txt")
    ),
    "Judol regression cases cover ambiguity, exact domain scope and IDN": all(
        case in judol_tests for case in (
            "ambiguousTermsDoNotBlockLegitimateDestinations",
            "urlPathAloneCannotCauseAutomaticBlock",
            "suffixLookalikesDoNotMatchCuratedDomainEntries",
            "parserAcceptsIdnDomainsAndRejectsInvalidHosts",
            "allowlistOverridesHeuristicsAndExactBlocklist",
        )
    ) and "JudolIntelligenceTest().runChecks()" in read("app/src/test/java/com/dhyra/browser/BrowserLogicChecks.kt"),
}

# Verify XML documents parse, plus the theme/splash resources refer to existing colors.
xml_files = [
    "app/src/main/AndroidManifest.xml",
    "app/src/main/res/values/strings.xml",
    "app/src/main/res/values-en/strings.xml",
    "app/src/main/res/values-id/strings.xml",
    "app/src/main/res/values-en/strings.xml",
    "app/src/main/res/xml/locales_config.xml",
    "app/src/main/res/values/styles.xml",
    "app/src/main/res/values-night/styles.xml",
    "app/src/main/res/values-v31/styles.xml",
    "app/src/main/res/values-night-v31/styles.xml",
    "app/src/main/res/values-v27/styles.xml",
    "app/src/main/res/values-v28/styles.xml",
    "app/src/main/res/values-night-v27/styles.xml",
    "app/src/main/res/values-night-v28/styles.xml",
]
for path in xml_files:
    try:
        xml(path)
        checks[f"XML parses: {path}"] = True
    except ET.ParseError as error:
        checks[f"XML parses: {path}"] = False
        print(f"XML parse error in {path}: {error}", file=sys.stderr)

# Keep the same resource keys in the shipped English and Indonesian catalogues.
try:
    resource_sets = []
    for folder in ("values", "values-en", "values-id"):
        resource_sets.append({item.attrib["name"] for item in xml(f"app/src/main/res/{folder}/strings.xml").findall("string")})
    checks["string resource key parity across default/en/id"] = resource_sets[0] == resource_sets[1] == resource_sets[2]
except (KeyError, ET.ParseError):
    checks["string resource key parity across default/en/id"] = False

# Android 8+ supports WebP drawables; all shipped raster assets are lossless WebP.
for relative in (
    "app/src/main/res/drawable-nodpi/dhyra_brand_art_transparent.webp",
    "app/src/main/res/drawable-nodpi/dhyra_launcher_monochrome.webp",
    "app/src/main/res/drawable-xxxhdpi/dhyra_launcher_foreground.webp",
    "app/src/main/res/drawable-xxxhdpi/dhyra_splash_logo.webp",
):
    file = ROOT / relative
    data = file.read_bytes() if file.is_file() else b""
    checks[f"WebP asset: {relative}"] = len(data) > 32 and data[:4] == b"RIFF" and data[8:12] == b"WEBP"

# Optimisation/security contracts added for the 2.6.9 maintenance release.
proguard_rules = read("app/proguard-rules.pro")
engine_facade = read("app/src/main/java/com/dhyra/browser/core/engine/DhyraEngine.kt")
space_profile = read("app/src/main/java/com/dhyra/browser/core/tabs/SpaceWebViewProfile.kt")
permission_manager = read("app/src/main/java/com/dhyra/browser/core/security/DhyraPermissionManager.kt")
checks.update({
    "R8 can tree-shake unreachable ZXing classes": (
        "QRCodeWriter()" in models and "-keep class com.google.zxing" not in proguard_rules
    ),
    "only supported app locales are packaged": 'resourceConfigurations += listOf("en", "id")' in build,
    "renderer remains Android System WebView without bundled custom engine": (
        "WebView(activityContext)" in engine_facade and "Android System WebView" in engine_facade
    ),
    "space requires named WebView profile and data deletion support": (
        "WebViewFeature.MULTI_PROFILE" in space_profile
        and "WebViewFeature.DELETE_BROWSING_DATA" in space_profile
        and "WebViewCompat.setProfile(webView, PROFILE_NAME)" in space_profile
        and "if (!isSupported || !isReady) return false" in space_profile
    ),
    "sensitive web permissions are allowlisted": (
        "RESOURCE_VIDEO_CAPTURE" in permission_manager
        and "RESOURCE_AUDIO_CAPTURE" in permission_manager
        and "distinct().toTypedArray()" in permission_manager
    ),
    "release CI measures the 11 MiB APK budget": (
        "Report release APK size against 11 MB target" in workflow
        and "11_000_000" in workflow
        and "dhyra-v2.6.9-release.apk" in workflow
    ),
    "Shields includes official Fanboy Social coverage and de-duplicates rule lines": (
        "fanboy-social.txt" in read("app/src/main/java/com/dhyra/browser/core/shields/ShieldsFilterManager.kt")
        and "LinkedHashSet<String>" in read("app/src/main/java/com/dhyra/browser/core/shields/ShieldsFilterManager.kt")
        and "Keep case intact" in read("app/src/main/java/com/dhyra/browser/core/shields/ShieldsFilterManager.kt")
        and "\nsmetrics.\n" not in read("app/src/main/assets/shields_blocklist.txt")
        and "\npixel.\n" not in read("app/src/main/assets/shields_blocklist.txt")
        and "\ntracking.\n" not in read("app/src/main/assets/shields_blocklist.txt")
        and "||googletagmanager.com^" not in read("app/src/main/assets/shields_blocklist.txt")
        and "||connect.facebook.net^" not in read("app/src/main/assets/shields_blocklist.txt")
    ),
    "Shields rejects pathological oversized rules and tests common ccTLD scoping": (
        "MAX_RULE_LINE_LENGTH = 4_096" in shields_engine
        and "recognizesCommonIndianSecondLevelDomainsAsSeparateSites" in read("app/src/test/java/com/dhyra/browser/ShieldsFilterEngineTest.kt")
        and "ignoresOversizedFilterLinesWithoutBreakingValidRules" in read("app/src/test/java/com/dhyra/browser/ShieldsFilterEngineTest.kt")
    ),
    "space has one-tap toolbar erase while retaining the named-profile wipe path": (
        "onBurnSpace = onBurnSpace" in read("app/src/main/java/com/dhyra/browser/ui/screens/BrowserUi.kt")
        and "Icons.Outlined.DeleteSweep" in read("app/src/main/java/com/dhyra/browser/ui/screens/BrowserUi.kt")
        and "stringResource(R.string.space_erase_now)" in read("app/src/main/java/com/dhyra/browser/ui/screens/BrowserUi.kt")
        and "space_erase_now" in read("app/src/main/res/values-id/strings.xml")
        and "onBurnSpace = { burnPrivateSession() }" in main
        and "closeAllTabs(onlyPrivate = true)" in main
    ),
})
failed = [name for name, passed in checks.items() if not passed]
for name, passed in checks.items():
    print(("PASS" if passed else "FAIL") + ": " + name)
if failed:
    print("Source contract validation failed: " + "; ".join(failed), file=sys.stderr)
    raise SystemExit(1)
print(f"All {len(checks)} source contract checks passed.")
