# dhyra — Manual QA Checklist

Run on at least one Android 14+ phone, one Android 16 device/emulator, and one tablet/foldable window size. Also test at least two Android System WebView provider versions where possible.

## Build and startup
- [ ] Install debug APK from CI.
- [ ] Cold start and warm start do not crash.
- [ ] App opens a usable start page.
- [ ] External HTTP/HTTPS intent opens in dhyra.
- [ ] App survives Activity recreation and process death for regular tabs.

## Address bar and navigation
- [ ] Address bar remains above WebView on every screen size.
- [ ] Omnibox focus does not jump/resize the page unexpectedly.
- [ ] URL and search input resolve correctly.
- [ ] Autocomplete uses local history/bookmark data.
- [ ] Back/forward/reload/stop work.
- [ ] HTTPS-first and TLS certificate cancellation work; invalid certificates are never bypassed.
- [ ] Redirects, JavaScript and viewport rendering work on representative sites.

## Tabs and lifecycle
- [ ] Open, switch, close, duplicate/restore flows behave as implemented.
- [ ] Swipe between tabs does not conflict with page horizontal gestures.
- [ ] Tab switcher adapts to compact and expanded windows.
- [ ] 5, 10 and 20 tab sessions do not leak WebViews or freeze the UI.
- [ ] Background/foreground lifecycle pauses/resumes visible WebView safely.
- [ ] Renderer crash recovery returns to a usable state.

## SPACE profile isolation — P0
- [ ] Confirm the test WebView provider supports MULTI_PROFILE and DELETE_BROWSING_DATA.
- [ ] Open a regular site and set a regular-profile test cookie and localStorage key.
- [ ] Open a SPACE tab for the same origin; verify regular cookie and localStorage values are absent.
- [ ] Set distinct private cookie and localStorage key; verify regular tab cannot read them.
- [ ] Open multiple SPACE tabs and verify they share the SPACE session profile.
- [ ] Close one SPACE tab; remaining SPACE tabs continue to work.
- [ ] Close the final SPACE tab; close and reopen SPACE; verify private cookie, cache and localStorage are gone.
- [ ] Verify regular cookies/cache/localStorage and login remain intact after private cleanup.
- [ ] Kill the app with SPACE tabs open, relaunch, and verify SPACE profile is cleared before new SPACE is enabled.
- [ ] On unsupported WebView provider, SPACE remains disabled and never falls back to regular profile.
- [ ] Verify private downloads are refused with a clear explanation.
- [ ] Verify bookmark and speed-dial actions are blocked from SPACE tabs and do not write the URL to regular DataStore.
- [ ] Verify per-site Shields toggles in SPACE tabs do not alter the same site's regular-profile setting.
- [ ] Verify Android Autofill and view-state saving are disabled for private WebViews.
- [ ] Verify on-device ML Kit translation in a private HTTPS tab: language model download, tab-scoped restore, and no URL or page text sent to an external translation website.

## Desktop / mobile rendering and address modes
- [ ] Open the same responsive website in Mobile and Desktop modes and confirm each tab keeps its own mode.
- [ ] Switch mode while a page is loaded; confirm it reloads with the new UA and wide-viewport policy without losing the active tab.
- [ ] Check mode persistence through refresh, Back/Forward, tab freeze/restore and Activity recreation.
- [ ] Check a site with a desktop-only navigation menu, a wide table/dashboard and horizontal overflow; verify zoom and both-axis scrolling remain usable.
- [ ] Confirm sites that explicitly force a mobile viewport remain mobile-like; this is an expected backend/site limitation, not a dhyra override failure.

## Translation
- [ ] Translate a supported HTTPS page with automatic source-language detection and a downloaded ML Kit model.
- [ ] Translate with a manually selected source and target language.
- [ ] Pause/resume translation, switch tabs, navigate away and restore original text.
- [ ] Simulate no network, unavailable language pair and model download failure; confirm an actionable status appears.
- [ ] Verify forms, password fields, editable text, images, video, buttons and cross-origin iframe content are not destructively rewritten.

## Website permissions
- [ ] Camera and microphone prompt shows requesting origin and resource.
- [ ] Deny and grant flows both work.
- [ ] Android runtime permission denial is handled safely.
- [ ] Geolocation prompt shows origin; denial is propagated.
- [ ] File picker respects MIME type and single/multiple mode, including user-granted `content://` URIs in regular and supported SPACE tabs.
- [ ] Pending permissions/file chooser are cancelled when Activity is disposed.

## Shields and privacy
- [ ] In `space`, confirm the toolbar erase icon is visible; tap it and verify all `space` tabs close, normal browsing remains intact, and a new `space` session starts only after the profile wipe completes.
- [ ] After a manual list refresh, confirm the five subscriptions update or report individual failures without discarding the last valid copy.
- [ ] Verify Fanboy Social rules hide matched social widgets without breaking sign-in, share or embedded-media flows on the test sites; use per-site Shields exceptions only for confirmed breakage.
- [ ] Confirm bundled fallback filters contain no unscoped `pixel.`, `tracking.` or `smetrics.` generic tokens.
- [ ] Known blocklist test hosts/paths are intercepted.
- [ ] Non-matching resources continue to load.
- [ ] Per-site Shields toggle affects only that site's setting.
- [ ] Request counts reset for a new main-frame page and count only observed intercepted requests.
- [ ] UI does not claim byte savings.
- [ ] Clear regular browsing data does not clear SPACE profile data.
- [ ] Third-party cookies are blocked when protection is enabled.

## History, bookmarks, downloads
- [ ] Private pages are not saved to regular history or restored session JSON.
- [ ] Bookmark add/delete/import/export round-trips valid JSON.
- [ ] History/bookmark search works with URL and title.
- [ ] Downloads show current status/progress and system completion notification.
- [ ] Download list refresh pauses outside the visible lifecycle and slows while idle.
- [ ] Completed supported files open through a content URI permission grant.
- [ ] Audio/video playback starts after a user gesture and fullscreen controls restore browser/system bars cleanly.

## UI and accessibility
- [ ] Light, dark, dynamic and AMOLED themes cover dialogs/sheets/cards.
- [ ] AMOLED internal surfaces remain black/near black.
- [ ] Speed dial and tab grid adapt from phone to tablet.
- [ ] TalkBack labels and reading order are useful.
- [ ] Text scaling reaches 200% without clipping critical controls.
- [ ] Minimum touch areas are 48 dp.
- [ ] Reduced-motion/system animation scale does not make navigation unusable.

## Release checks
- [ ] `testDebugUnitTest` passes on CI.
- [ ] `lintDebug` passes with `abortOnError=true`.
- [ ] `assembleDebug` output installs and launches.
- [ ] Release AAB is signed through CI secrets and validated.
- [ ] Privacy policy, data safety, target API, store listing and third-party notices are reviewed.

## Tab group close regression checks (2.2.0)

- [ ] Open regular and SPACE tabs; close all regular tabs and confirm the last SPACE tab becomes active without creating a blank regular tab.
- [ ] Repeat in the opposite direction; closing all SPACE tabs returns to an existing regular tab.
- [ ] Close all regular tabs and use Undo; verify restored regular tabs are available and the last restored tab becomes active.
- [ ] Tap Close All in Private; cancel the confirmation and verify no tabs are removed.
- [ ] Confirm Close All in Private; verify every SPACE tab closes and no Undo action is offered.
- [ ] Start Close All with a tab search active; verify search clears and all tabs in the selected group animate and close.
- [ ] While the close cascade runs, verify tab selection, individual close gestures, mode switching and New Tab cannot race the operation.
- [ ] Repeat with 1, 8, 20 and 50 tabs; verify no stale active ID, blank screen, freeze or crash.


### Ad, tracker, annoyance and regional protection (2.5.1)
- [ ] Open Shields and confirm bundled network/cosmetic rule counts are shown.
- [ ] Manually refresh EasyList, EasyPrivacy, Fanboy’s Annoyance List and ABPindo on Wi-Fi and on a metered connection; confirm the UI state/message is clear.
- [ ] Confirm a failed feed refresh keeps the previously installed list active.
- [ ] Verify host, path, resource-type (including `$popup`), third-party, opener-domain scope, exception and important-rule behavior on controlled test pages.
- [ ] Trigger a popup with `window.open()` from a user gesture; confirm its first HTTP(S) document is evaluated as `$popup` using the opener page for `domain=`/`third-party`, and later manual navigation in that tab is classified as a normal document.
- [ ] Confirm a blocked popup rule closes only the popup tab, returns focus to its opener, and releases popup opener context.
- [ ] Test Indonesian/Malay ad test pages against ABPindo separately from EasyList to confirm the regional subscription is downloaded and active.
- [ ] Verify generic, ID (`###`), child-combinator and per-domain cosmetic selectors/exceptions on a controlled test page.
- [ ] Confirm site-specific cosmetic rules are retained when a page also matches many generic selectors.
- [ ] Toggle Shields globally and per-site, including in `space`, and verify the override does not leak between profiles.
- [ ] Confirm a page still loads when its required first-party resources are not covered by a blocking rule.
- [ ] Confirm blocked-request counts do not claim transferred bytes saved.
- [ ] Test sites with service workers, redirects, CSP, closed shadow roots, WebSocket handshakes and anti-adblock scripts; record when Android System WebView does not expose a request to `shouldInterceptRequest` rather than expecting extension-engine parity.
