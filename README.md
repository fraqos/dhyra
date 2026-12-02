# DHYRA Browser 2.6.9

DHYRA is an Android browser built on **Android System WebView** with native Jetpack Compose UI. It retains the existing multi-tab browser, a named-profile `space` session, and the Shields request filter. The privacy work in 2.6.9 takes inspiration from Firefox Focus’s principles—default-on tracking protection and a prominent one-tap erase action—without copying its UI or removing DHYRA’s regular browsing features.

## What matters in this source tree

- **Shields / AdBlock:** indexed Adblock Plus-compatible network rules, supported cosmetic selectors, site-level overrides, bounded matching, and five HTTPS subscriptions: EasyList, EasyPrivacy, Fanboy’s Annoyance, Fanboy’s Social and ABPindo.
- **space:** a dedicated AndroidX WebView profile; no persistent history/bookmarks/speed dial/session restore, no persistent downloads or device permissions, Autofill disabled, task snapshots protected, and profile browsing data deleted when the last `space` tab closes.
- **Crash and lifecycle safety:** bounded live WebViews, renderer-gone cleanup, bounded recovery and diagnostics without logging visited URLs.
- **Build:** ZIP-first GitHub Actions workflow, generated and checksum-pinned Gradle Wrapper, Kotlin compile/tests/lint and debug APK. Release build is an explicit manual input; its 11,000,000-byte size target is measured, not assumed.

## Start here

1. `BUILD_INSTRUCTIONS.md` — repository upload and GitHub Actions procedure.
2. `docs/README.md` — map of the documentation.
3. `docs/FOCUS_PRIVACY_MODEL.md` — privacy model, Shields scope and known WebView limits.
4. `docs/CRASH_DIAGNOSTICS.md` — how to collect evidence for random exits.
5. `docs/MANUAL_TEST_CHECKLIST.md` — device-level test checklist before release.

## Important limitations

Shields is an in-app Adblock Plus-compatible **subset**, not a full uBlock Origin or browser-extension engine. WebView does not expose every network primitive to `shouldInterceptRequest`; some WebSocket, ping, WebRTC, first-party and scriptlet-based behavior cannot be guaranteed. The compact public-suffix fallback is not the full Public Suffix List. `space` isolation depends on the installed WebView provider supporting AndroidX multi-profile and browsing-data deletion; DHYRA fails closed and disables `space` when those capabilities are unavailable.

A successful source check is not a successful Android build. Use the GitHub Actions result and physical-device QA as the release gates.
