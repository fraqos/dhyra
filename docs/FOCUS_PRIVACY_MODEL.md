# DHYRA privacy model — Focus-inspired, WebView-based

## Product approach

DHYRA keeps its full browser experience for normal tabs. The `space` tab group borrows privacy-first interaction principles from Firefox Focus: tracking protection starts enabled, private browsing is clearly separated, and a visible one-tap erase action ends the entire private session. This is an adaptation of principles, not a claim of feature parity or a copied interface.

## Shields / AdBlock

The filter engine compiles a bounded, immutable snapshot and uses indexed candidate lookups for request matching. It supports a deliberate Adblock Plus subset: host/path anchors, wildcards, separator tokens, resource-type modifiers, `$third-party`, `domain=`, exceptions, `$important`, `$badfilter`, a bounded indexed regex subset, and common cosmetic selectors. Unsupported constructs such as scriptlets, redirect rules, procedural selectors, CSP modifiers and `removeparam` are skipped rather than guessed.

Subscriptions are fetched over HTTPS on unmetered networks at a four-day cadence or through the Shields manual refresh action:

- EasyList — advertising filters
- EasyPrivacy — tracking and telemetry filters
- Fanboy’s Annoyance List — nuisance UI and annoyance filters
- Fanboy’s Social Blocking List — social widgets/integrations
- ABPindo — Indonesian and Malaysian regional rules

Exact duplicates are removed while preserving line case. An individual line longer than 4,096 characters is skipped before parsing. The total number of loaded lines, each source byte size, URL length, regex size, regex count, CSS size, selectors per page, destination-host hints and per-page cache are bounded.

The engine is **not a complete uBlock Origin parser**. Some rules are intentionally skipped. WebView’s `shouldInterceptRequest` does not expose all browser network activity; the code cannot promise to block every WebSocket, ping, WebRTC, first-party ad, server-side ad or scriptlet-dependent tracker. A list refresh can also fail offline; the last valid stored subscriptions remain in use.

### Third-party classification

The matcher uses a compact set of common multi-label country suffixes to reduce obvious `$third-party` mistakes such as `*.co.in`. This is not a full Public Suffix List, so uncommon/private suffixes may still be classified imperfectly. Do not describe it as exact registrable-domain computation.

## `space` session boundaries

`space` uses the AndroidX WebView named profile `dhyra-private-session` through `ProfileStore` and `WebViewCompat.setProfile`. The profile is attached before settings, clients, storage operations or navigation. `space` is not enabled if the installed WebView provider lacks both multi-profile and complete browsing-data deletion support.

The current app behavior is:

- History, normal session restore, bookmarks, speed dial and saved recent sites do not persist `space` activity.
- `space` tabs are kept in a separate in-memory tab group and do not appear in normal tab listings while `space` is active.
- Cookies, network cache and web storage use the named profile, not the default profile.
- Autofill is disabled for private WebViews; device permissions and persistent downloads are denied in `space`.
- Task snapshots are hidden while any `space` tab exists.
- Closing the last `space` tab invokes `WebStorageCompat.deleteBrowsingData` on the named profile. The API documentation states that this includes network cache, cookies and JavaScript-readable storage such as local storage and service workers. The app does not re-enable `space` until the deletion callback completes.
- The one-tap toolbar erase action closes all `space` tabs through the same code path. If the Activity/controller is torn down while private tabs remain, the profile is also cleared.

The named profile itself remains registered with WebView; DHYRA deletes its browsing data rather than destroying the profile object. The guarantee relies on the installed WebView provider implementing the AndroidX multi-profile and deletion APIs correctly. Force-stop during an in-progress deletion is handled by running the wipe again before a new `space` session is accepted.

## Manual release checks

1. Sign in to a site in a normal tab. Open the same site in `space`; it should not share login state.
2. Set a localStorage item, IndexedDB entry and service worker in `space`; close the final `space` tab, reopen it and verify the data is gone.
3. Check that normal history, suggestions, bookmarks, speed dial and downloads never receive `space` records.
4. Verify the one-tap erase closes every `space` tab, returns to normal browsing, and leaves no private tab snapshot in Recents.
5. Toggle Shields on/off for one site and confirm the override remains isolated between normal and `space` in-memory sessions.
6. Refresh lists on unmetered Wi-Fi, then test filtering with common sites and check for breakage. Use per-site Shields-off as a narrow recovery, not a global workaround.

Do not claim absolute anonymity: websites can still identify users through account sign-in, IP address, browser/device characteristics, and data they obtain outside the isolated WebView profile.
