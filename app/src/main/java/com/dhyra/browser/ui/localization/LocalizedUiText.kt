package com.dhyra.browser.ui.localization


import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text as MaterialText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit

import android.content.Context
import androidx.compose.ui.platform.LocalContext
import com.dhyra.browser.R

private val englishPhraseResources = mapOf(
    "dhyra" to R.string.app_name,
    "System default" to R.string.system_default,
    "English" to R.string.english,
    "Bahasa Indonesia" to R.string.bahasa_indonesia,
    "Search languages" to R.string.search_languages,
    "No languages found" to R.string.no_languages_found,
    "App language" to R.string.app_language,
    "Theme" to R.string.theme,
    "Light" to R.string.light,
    "Dark" to R.string.dark,
    "Search or enter address" to R.string.search_or_enter_address,
    "Choose search engine" to R.string.choose_search_engine,
    "Speed dial" to R.string.speed_dial,
    "Recently visited" to R.string.recently_visited,
    "Add your favourite websites for quick access." to R.string.add_favourite_websites,
    "No recently visited sites yet." to R.string.no_recently_visited,
    "No recent sites are saved in space." to R.string.space_has_no_recent_sites,
    "Add shortcut" to R.string.add_shortcut,
    "Edit shortcut" to R.string.edit_shortcut,
    "Name" to R.string.name,
    "Website URL" to R.string.website_url,
    "Long-press any shortcut to edit or remove it." to R.string.long_press_shortcut,
    "Save" to R.string.save,
    "Cancel" to R.string.cancel,
    "Remove" to R.string.remove,
    "Add website shortcut" to R.string.add_website_shortcut,
    "Add" to R.string.add,
    "Settings" to R.string.settings,
    "Search settings" to R.string.search_settings,
    "General" to R.string.general,
    "Appearance" to R.string.appearance,
    "Languages" to R.string.languages,
    "Downloads" to R.string.downloads,
    "Advanced" to R.string.advanced,
    "Privacy and security" to R.string.privacy_and_security,
    "About" to R.string.about,
    "Default browser" to R.string.default_browser,
    "Set dhyra as your default browser" to R.string.set_dhyra_default,
    "Homepage" to R.string.homepage,
    "Default search engine" to R.string.default_search_engine,
    "Manage search engines" to R.string.manage_search_engines,
    "Reset settings" to R.string.reset_settings,
    "Restore default preferences without deleting bookmarks or history" to R.string.restore_default_preferences,
    "Type on new tab" to R.string.type_on_new_tab,
    "Open the keyboard as soon as a new tab opens" to R.string.open_keyboard_on_new_tab,
    "Default desktop mode for new tabs" to R.string.default_desktop_mode,
    "New tabs request desktop layouts; each tab can be changed separately" to R.string.desktop_mode_description,
    "Preferred translation language" to R.string.preferred_translation_language,
    "Download manager" to R.string.download_manager,
    "View and open downloaded files" to R.string.view_open_downloads,
    "Browser engine details" to R.string.browser_engine_details,
    "System WebView provider and supported capabilities" to R.string.system_webview_provider,
    "Block trackers & ads" to R.string.block_trackers_ads,
    "Uses the built-in block list" to R.string.uses_builtin_block_list,
    "Block pop-ups" to R.string.block_popups,
    "Stops pop-up windows from opening" to R.string.stops_popups,
    "Clear browsing data" to R.string.clear_browsing_data,
    "Cookies, site storage and history" to R.string.cookies_site_storage_history,
    "Isolated WebView profile available on this device" to R.string.isolated_space_available,
    "About dhyra" to R.string.about_dhyra,
    "Close" to R.string.close,
    "Back" to R.string.back,
    "Language & translation" to R.string.language_and_translation,
    "Clear browsing data?" to R.string.clear_browsing_data_question,
    "This clears history, cookies and site storage of regular tabs. It can sign you out of websites." to R.string.clear_browsing_data_details,
    "Clear" to R.string.clear,
    "No bookmarks yet" to R.string.no_bookmarks_yet,
    "No history yet" to R.string.no_history_yet,
    "No downloads yet" to R.string.no_downloads_yet,
    "No open tabs" to R.string.no_open_tabs,
    "No matching entries" to R.string.no_matching_entries,
    "No matching tabs" to R.string.no_matching_tabs,
    "Home" to R.string.home,
    "Bookmarks" to R.string.bookmarks,
    "History" to R.string.history,
    "Menu" to R.string.menu,
    "New tab" to R.string.new_tab,
    "New space tab" to R.string.new_space_tab,
    "Close tabs" to R.string.close_tabs,
    "Close all space tabs?" to R.string.close_all_space_tabs_question,
    "Allow" to R.string.allow,
    "Allow once" to R.string.allow_once,
    "Block" to R.string.block,
    "Allow location access?" to R.string.allow_location_access,
    "Allow site permission?" to R.string.allow_site_permission,
    "Choose a default or add your own HTTPS provider." to R.string.choose_default_search_engine,
    "Search engines" to R.string.search_engines,
    "Built-in" to R.string.built_in,
    "Built-in provider" to R.string.built_in_provider,
    "Your providers" to R.string.your_providers,
    "Add search engine" to R.string.add_search_engine,
    "Edit search engine" to R.string.edit_search_engine,
    "Search URL" to R.string.search_url,
    "Search URL template" to R.string.search_url_template,
    "Favicon URL (optional)" to R.string.favicon_optional,
    "A provider with this name already exists." to R.string.provider_duplicate,
    "Delete search engine?" to R.string.delete_search_engine_question,
    "Custom search provider" to R.string.custom_search_provider,
    "Legacy custom search URL" to R.string.legacy_custom_search_url,
    "Custom" to R.string.custom,
    "Edit" to R.string.edit,
    "Delete" to R.string.delete,
    "No settings found" to R.string.no_settings_found,
    "Version" to R.string.version,
    "Source" to R.string.source,
    "Format" to R.string.format,
    "Save location: Downloads" to R.string.save_location_downloads,
    "Unknown" to R.string.unknown,
    "Download file?" to R.string.download_file_question,
    "File is no longer available" to R.string.file_no_longer_available,
    "Loading…" to R.string.loading,
    "Retry" to R.string.retry,
    "Refresh" to R.string.refresh,
    "Pause" to R.string.pause,
    "Resume" to R.string.resume,
    "Completed" to R.string.completed,
    "Pending" to R.string.pending,
    "Downloading" to R.string.downloading,
    "Paused" to R.string.paused,
    "Open address" to R.string.open_address,
    "Open site" to R.string.open_site,
    "Find in page" to R.string.find_in_page,
    "Close tab" to R.string.close_tab,
    "Close all tabs" to R.string.close_all_tabs,
    "space session" to R.string.space_session,
    "Your space to explore" to R.string.your_space_to_explore,
    "Browse quietly" to R.string.browse_quietly,
    "Your space session is isolated from regular browsing." to R.string.your_space_session_isolated,
    "A calm, minimal Android browser powered by Android System WebView." to R.string.about_app_description,
    "Add to speed dial" to R.string.add_to_speed_dial,
    "Added to speed dial" to R.string.added_to_speed_dial,
    "Already in your speed dial" to R.string.already_in_speed_dial,
    "Block trackers & ads globally" to R.string.block_trackers_globally,
    "Bookmark added" to R.string.bookmark_added,
    "Bookmarks are disabled in space to avoid saving session activity." to R.string.bookmarks_disabled_in_space,
    "Burn space session" to R.string.burn_space_session,
    "Cancel translation" to R.string.cancel_translation,
    "Cancel stops page translation. ML Kit may finish an already-started model download in the background." to R.string.cancel_translation_info,
    "Copy link" to R.string.copy_link,
    "Could not export bookmarks" to R.string.could_not_export_bookmarks,
    "Could not import this bookmark file" to R.string.could_not_import_bookmarks,
    "Desktop site is on. Tap to turn it off" to R.string.desktop_site_on,
    "Desktop: Off" to R.string.desktop_off,
    "Desktop: On" to R.string.desktop_on,
    "Download models over Wi-Fi only" to R.string.download_models_wifi,
    "Downloads could not be loaded" to R.string.downloads_could_not_load,
    "Enter a bookmark name." to R.string.enter_bookmark_name,
    "Exit reader mode" to R.string.exit_reader_mode,
    "Export bookmarks" to R.string.export_bookmarks,
    "Import bookmarks" to R.string.import_bookmarks,
    "Language models can be around 30 MB each." to R.string.language_models_size,
    "No compatible app can open this file" to R.string.no_compatible_app,
    "Nothing blocked on this page yet" to R.string.nothing_blocked,
    "Open a web page before translating." to R.string.open_page_before_translate,
    "Open a web page to create its QR code." to R.string.open_page_for_qr,
    "Override the global tracker setting for this website" to R.string.override_tracker_setting,
    "Next match" to R.string.next_match,
    "Previous match" to R.string.previous_match,
    "Print / Save as PDF" to R.string.print_save_pdf,
    "Reader mode" to R.string.reader_mode,
    "Remove download?" to R.string.remove_download,
    "Refresh downloads" to R.string.refresh_downloads,
    "Share page" to R.string.share_page,
    "Share page QR code" to R.string.share_page_qr,
    "Share QR code" to R.string.share_qr_code,
    "Shields on this site" to R.string.shields_on_site,
    "Show original" to R.string.show_original,
    "Some page content was skipped because it exceeded safe translation limits." to R.string.skipped_page_content,
    "Speed dial is disabled in space to avoid saving session activity." to R.string.speed_dial_disabled_space,
    "Speed dial is full" to R.string.speed_dial_full,
    "Speed dial is full. Long-press a site to remove it." to R.string.speed_dial_full_hint,
    "Try again" to R.string.try_again,
    "Translate again" to R.string.translate_again,
    "Translate page" to R.string.translate_page,
    "Translate this page" to R.string.translate_this_page,
    "Translate to" to R.string.translate_to,
    "Unknown source" to R.string.unknown_source,
    "Use in address bar" to R.string.use_in_address_bar,
    "Unable to open export destination" to R.string.unable_open_export,
    "space unavailable" to R.string.space_unavailable,
    "Preparing space storage…" to R.string.new_space_storage,
    "Securing the space profile before it can be used…" to R.string.securing_space_profile,
    "No space tabs" to R.string.no_space_tabs,
    "No page jump" to R.string.no_page_jump,
    "Search tabs" to R.string.search_tabs,
    "This website" to R.string.this_website,
    "device resources" to R.string.permission_device_resources,
    "unsupported resource" to R.string.unsupported_resource,
    "protected media / DRM" to R.string.protected_media_drm,
)

private val extraPhraseResources = mapOf(
    "This WebView could not apply the requested desktop mode." to R.string.desktop_mode_failed,
    "Secure space storage is being cleared. Please try again in a moment." to R.string.space_storage_clearing,
    "Bookmarks are disabled in space to avoid saving session activity." to R.string.bookmarks_disabled_space,
    "Bookmark added" to R.string.bookmark_added,
    "Speed dial is disabled in space to avoid saving session activity." to R.string.speed_dial_disabled_space,
    "Already in your speed dial" to R.string.already_in_speed_dial,
    "Speed dial is full. Long-press a site to remove it." to R.string.speed_dial_full_hint,
    "Added to speed dial" to R.string.added_to_speed_dial,
    "That website is already in your speed dial" to R.string.that_website_already_in_speed_dial,
    "Speed dial is full" to R.string.speed_dial_full,
    "Open a web page before translating." to R.string.open_page_before_translate,
    "There are no space tabs to clear" to R.string.no_space_tabs_to_clear,
    "space tabs closed. Clearing space storage…" to R.string.space_tabs_closed_clearing,
    "The space profile could not be attached. space has been disabled." to R.string.space_profile_attach_failed,
    "Unable to create a browser tab" to R.string.unable_create_tab,
    "Page failed to load. Check your connection or try HTTPS." to R.string.page_load_failed,
    "This top-level navigation was blocked" to R.string.top_level_navigation_blocked,
    "A page crashed. Reload this tab to continue." to R.string.page_crashed,
    "Device permissions are disabled in space." to R.string.device_permissions_disabled_space,
    "This external link was blocked for safety" to R.string.external_link_blocked,
    "This link type is not supported by dhyra" to R.string.unsupported_link_type,
    "Unable to open this external link" to R.string.unable_open_external_link,
    "Download started" to R.string.download_started,
    "Unable to start this download" to R.string.unable_start_download,
    "Enter a name for this shortcut." to R.string.enter_shortcut_name,
    "Enter a valid HTTP or HTTPS website URL." to R.string.valid_http_url,
    "That website is already in your speed dial." to R.string.that_website_already_speed_dial_fullstop,
    "Enter a valid HTTP or HTTPS URL." to R.string.valid_http_or_https_url,
    "Invalid search URL." to R.string.invalid_search_url,
    "Use {query} where the encoded search terms belong. HTTPS is required." to R.string.use_query_template,
    "Leave empty to use the dhyra start page." to R.string.leave_empty_start_page,
    "Reset settings?" to R.string.reset_settings_question,
    "Preferences will return to their defaults. Your bookmarks, history and saved shortcuts will remain." to R.string.reset_settings_description,
    "No languages found" to R.string.no_languages_found,
)

private val securityPhraseResources = mapOf(
    "This Android System WebView does not support isolated space profiles. Update Android System WebView and try again." to R.string.space_profile_unavailable,
    "Downloads are disabled in space to avoid leaving a public download record." to R.string.downloads_disabled_space,
    "Permission request" to R.string.permission_request_title,
    "is requesting access to your device." to R.string.permission_request_description,
)

private val navigationPhraseResources = mapOf(
    "Add search engine" to R.string.add_search_engine_label,
    "Block list" to R.string.block_list,
    "Camera" to R.string.camera,
    "Clipboard" to R.string.clipboard,
    "Custom provider" to R.string.custom_provider,
    "Custom providers" to R.string.custom_providers,
    "Custom search URL" to R.string.custom_search_url,
    "dhyra engine" to R.string.dhyra_engine,
    "dhyra link" to R.string.dhyra_link,
    "dhyra start page" to R.string.dhyra_start_page,
    "Download file" to R.string.download_file,
    "Engine capabilities" to R.string.engine_capabilities,
    "Find in page" to R.string.find_in_page_label,
    "New tab" to R.string.new_tab_label,
    "No matching downloads" to R.string.no_matching_downloads,
    "No matching history" to R.string.no_matching_history,
    "Open page" to R.string.open_page,
    "Page information" to R.string.page_information,
    "Permission settings" to R.string.permission_settings,
    "QR code" to R.string.qr_code,
    "QR code for the current page" to R.string.qr_code_for_current_page,
    "Reload tab" to R.string.reload_tab,
    "Remove from list" to R.string.remove_from_list,
    "Reset permissions" to R.string.reset_permissions,
    "Restore defaults" to R.string.restore_defaults,
    "Save page" to R.string.save_page,
    "Search" to R.string.search_label,
    "Search current page" to R.string.search_current_page,
    "Select all" to R.string.select_all,
    "Site permissions" to R.string.site_permissions,
    "space profile" to R.string.space_profile,
    "space settings" to R.string.space_settings,
    "Start page" to R.string.start_page,
    "Stop loading" to R.string.stop_loading,
    "System WebView" to R.string.system_webview,
    "Translation" to R.string.translation,
    "Translation failed" to R.string.translation_failed,
    "Translation ready" to R.string.translation_ready,
    "Turn off" to R.string.turn_off,
    "Turn on" to R.string.turn_on,
    "Use as default" to R.string.use_as_default,
    "Website" to R.string.website,
    "Website settings" to R.string.website_settings,
    "Open in new tab" to R.string.open_in_new_tab,
    "Open in background tab" to R.string.open_in_background_tab,
    "Share link" to R.string.share_link,
    "Copy address" to R.string.copy_address,
    "Copy text" to R.string.copy_text,
    "Paste" to R.string.paste,
    "Cut" to R.string.cut,
    "Undo" to R.string.undo,
    "Redo" to R.string.redo,
    "Loading page…" to R.string.loading_page,
    "Page not available" to R.string.page_not_available,
    "Connection error" to R.string.connection_error,
    "Network error" to R.string.network_error,
    "Certificate error" to R.string.certificate_error,
    "Permission denied" to R.string.permission_denied,
    "Permission granted" to R.string.permission_granted,
    "Allow every time" to R.string.allow_every_time,
    "Ask every time" to R.string.ask_every_time,
    "Allow once" to R.string.allow_once_label,
    "Block" to R.string.block_label,
)

private fun dynamicIndonesian(source: String, getString: (Int) -> String): String = when {
    source.startsWith("Version ") -> getString(R.string.version) + source.removePrefix("Version ")
    source.startsWith("No settings found for ‘") -> getString(R.string.no_settings_found) + source.removePrefix("No settings found")
    source.startsWith("Source: ") -> getString(R.string.source) + source.removePrefix("Source")
    source.startsWith("Provider version: ") -> "Versi provider: " + source.removePrefix("Provider version: ")
    source.startsWith("Provider: ") -> "Provider: " + source.removePrefix("Provider: ")
    source.startsWith("Chromium: ") -> "Chromium: " + source.removePrefix("Chromium: ")
    source.startsWith("Format: ") -> "Format: " + source.removePrefix("Format: ")
    source.startsWith("From ") -> "Dari " + source.removePrefix("From ")
    source.startsWith("Search for “") -> "Cari “" + source.removePrefix("Search for “")
    source.startsWith("Search ") -> "Cari " + source.removePrefix("Search ")
    source.startsWith("Open ") -> "Buka " + source.removePrefix("Open ")
    source.startsWith("Edit ") -> "Edit " + source.removePrefix("Edit ")
    source.startsWith("Delete ") -> "Hapus " + source.removePrefix("Delete ")
    source.startsWith("Remove ") -> "Hapus " + source.removePrefix("Remove ")
    source.startsWith("Cancel ") -> "Batalkan " + source.removePrefix("Cancel ")
    source.startsWith("Close all ") && source.endsWith(" space tabs") -> "Tutup semua " + source.removePrefix("Close all ").removeSuffix(" space tabs") + " tab space"
    source.startsWith("Close all ") && source.endsWith(" tabs") -> "Tutup semua " + source.removePrefix("Close all ").removeSuffix(" tabs") + " tab"
    source.startsWith("Close ") && source.endsWith(" tabs") -> "Tutup " + source.removePrefix("Close ").removeSuffix(" tabs") + " tab"
    source.contains(" will be removed from your saved search providers.") -> source.replace(" will be removed from your saved search providers.", " akan dihapus dari provider pencarian tersimpan.")
    source.endsWith(" space tabs closed") -> source.replace("space tabs closed", "tab space ditutup")
    source.endsWith(" tabs closed") -> source.replace("tabs closed", "tab ditutup")
    source.startsWith("Exported ") -> source.replace("Exported ", "Berhasil mengekspor ").replace(" bookmark(s)", " bookmark")
    source.startsWith("Imported ") -> source.replace("Imported ", "Berhasil mengimpor ").replace(" bookmark(s)", " bookmark")
    source.startsWith("No settings found for ") -> getString(R.string.no_settings_found) + source.removePrefix("No settings found")
    else -> source
}

/** Compose label localization follows the per-app locale selected with AppCompatDelegate. */
@Composable
internal fun localizeUiText(source: String): String = localizePlainUiText(LocalContext.current, source)

/** Non-Compose text (Toast/status notifications) uses the same Android string resources. */
internal fun localizePlainUiText(context: Context, source: String): String {
    val language = context.resources.configuration.locales[0]?.language.orEmpty()
    if (language != "id") return source
    val resourceId = englishPhraseResources[source]
        ?: extraPhraseResources[source]
        ?: securityPhraseResources[source]
        ?: englishPhraseResources.entries.firstOrNull { it.key.equals(source, ignoreCase = true) }?.value
        ?: extraPhraseResources.entries.firstOrNull { it.key.equals(source, ignoreCase = true) }?.value
        ?: securityPhraseResources.entries.firstOrNull { it.key.equals(source, ignoreCase = true) }?.value
        ?: navigationPhraseResources.entries.firstOrNull { it.key.equals(source, ignoreCase = true) }?.value
        ?: 0
    return if (resourceId != 0) context.getString(resourceId) else dynamicIndonesian(source) { id -> context.getString(id) }
}


/** Localized Compose text shared by all UI packages. */
@Suppress("FunctionName")
@Composable
internal fun Text(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: (TextLayoutResult) -> Unit = {},
    style: TextStyle = LocalTextStyle.current
) {
    MaterialText(
        text = localizeUiText(text), modifier = modifier, color = color, fontSize = fontSize,
        fontStyle = fontStyle, fontWeight = fontWeight, fontFamily = fontFamily,
        letterSpacing = letterSpacing, textDecoration = textDecoration, textAlign = textAlign,
        lineHeight = lineHeight, overflow = overflow, softWrap = softWrap, maxLines = maxLines,
        minLines = minLines, onTextLayout = onTextLayout, style = style
    )
}
