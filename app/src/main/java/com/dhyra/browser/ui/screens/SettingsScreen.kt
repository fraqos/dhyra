@file:OptIn(

    ExperimentalMaterial3Api::class,
    ExperimentalFoundationApi::class,
    ExperimentalLayoutApi::class,
    ExperimentalComposeUiApi::class
)

package com.dhyra.browser.ui.screens

import com.dhyra.browser.ui.localization.Text

import com.dhyra.browser.data.*


import com.dhyra.browser.core.nav.BrowserAddressResolver
import com.dhyra.browser.core.search.SearchEngineManager
import com.dhyra.browser.core.search.CustomSearchEngine
import com.dhyra.browser.core.translation.TranslationLanguage

import com.dhyra.browser.*
import com.dhyra.browser.ui.theme.*

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---------- shared building blocks ----------

@Composable
internal fun SubpageBar(title: String, onBack: () -> Unit, trailing: @Composable () -> Unit = {}) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.Outlined.ArrowBack, contentDescription = "Back", tint = cs.onSurface)
        }
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            fontSize = 20.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.SemiBold,
            color = cs.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        trailing()
    }
}

private typealias SettingsItem = @Composable () -> Unit

@Composable
private fun SettingsGroup(title: String, rows: List<SettingsItem>) {
    if (rows.isEmpty()) return
    val cs = MaterialTheme.colorScheme
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 24.dp, bottom = 2.dp)
    ) {
        Text(
            text = title,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
            fontSize = 13.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.Medium,
            color = cs.onSurfaceVariant
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = cs.surface,
            border = BorderStroke(0.5.dp, cs.outlineVariant)
        ) {
            Column {
                rows.forEachIndexed { index, row ->
                    row()
                    if (index < rows.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 52.dp),
                            thickness = 0.5.dp,
                            color = cs.outlineVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun SettingRow(icon: ImageVector, title: String, subtitle: String?, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(text = title, fontSize = 15.sp, lineHeight = 22.sp, color = cs.onSurface)
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = cs.primary,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
internal fun SwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onChange
            )
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(text = title, fontSize = 15.sp, lineHeight = 22.sp, color = cs.onSurface)
            Text(text = subtitle, fontSize = 12.sp, lineHeight = 18.sp, color = cs.onSurfaceVariant)
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = cs.primary,
                checkedTrackColor = cs.primary.copy(alpha = 0.34f),
                checkedBorderColor = cs.primary,
                uncheckedThumbColor = cs.outline,
                uncheckedTrackColor = cs.surfaceVariant,
                uncheckedBorderColor = cs.outline
            )
        )
    }
}

@Composable
private fun ChoiceDialog(
    title: String,
    options: List<String>,
    selected: String,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = cs.surface,
        title = { Text(title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                options.forEach { option ->
                    Row(
                        Modifier.fillMaxWidth().clickable { onPick(option) }.padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = option == selected, onClick = null)
                        Spacer(Modifier.width(12.dp))
                        Text(option, fontSize = 16.sp, lineHeight = 24.sp)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

@Composable
private fun SearchEngineCatalogDialog(
    selected: String,
    custom: List<CustomSearchEngine>,
    legacyCustomConfigured: Boolean,
    onSelect: (String) -> Unit,
    onAdd: () -> Unit,
    onEdit: (CustomSearchEngine) -> Unit,
    onDelete: (CustomSearchEngine) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth().heightIn(max = 640.dp),
            shape = RoundedCornerShape(26.dp),
            color = cs.surface,
            tonalElevation = 4.dp
        ) {
            Column(Modifier.fillMaxWidth().padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Search engines", style = MaterialTheme.typography.titleLarge, color = cs.onSurface)
                        Text("Choose a default or add your own HTTPS provider.", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    }
                    IconButton(onClick = onDismiss) { Icon(Icons.Outlined.Close, contentDescription = "Close") }
                }
                Spacer(Modifier.height(14.dp))
                Text("Built-in", style = MaterialTheme.typography.labelLarge, color = cs.primary)
                LazyColumn(Modifier.weight(1f, fill = false)) {
                    items(SearchEngineManager.builtInEngines, key = { "builtin:$it" }) { engine ->
                        SearchEngineChoiceRow(
                            name = engine,
                            subtitle = "Built-in provider",
                            selected = selected == engine,
                            onClick = { onSelect(engine) }
                        )
                    }
                    if (legacyCustomConfigured || selected == SearchEngineManager.CUSTOM) {
                        item {
                            SearchEngineChoiceRow(
                                name = "Custom",
                                subtitle = "Legacy custom search URL",
                                selected = selected == "Custom",
                                onClick = { onSelect("Custom") }
                            )
                        }
                    }
                    if (custom.isNotEmpty()) {
                        item { Text("Your providers", modifier = Modifier.padding(top = 14.dp, bottom = 4.dp), style = MaterialTheme.typography.labelLarge, color = cs.primary) }
                        items(custom, key = { "custom:${it.name}" }) { engine ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.weight(1f)) {
                                    SearchEngineChoiceRow(
                                        name = engine.name,
                                        subtitle = engine.template,
                                        selected = selected == engine.name,
                                        onClick = { onSelect(engine.name) }
                                    )
                                }
                                IconButton(onClick = { onEdit(engine) }) { Icon(Icons.Outlined.Edit, contentDescription = "Edit ${engine.name}", tint = cs.onSurfaceVariant) }
                                IconButton(onClick = { onDelete(engine) }) { Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete ${engine.name}", tint = cs.error) }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Button(onClick = onAdd, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                    Icon(Icons.Outlined.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Add search engine")
                }
            }
        }
    }
}

@Composable
private fun SearchEngineChoiceRow(name: String, subtitle: String, selected: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(34.dp).clip(RoundedCornerShape(11.dp)).background(cs.primaryContainer), contentAlignment = Alignment.Center) {
            Text(name.take(1).uppercase(), color = cs.onPrimaryContainer, style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(name, color = cs.onSurface, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = cs.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (selected) Icon(Icons.Outlined.CheckCircleOutline, contentDescription = "Default", tint = cs.primary)
    }
}

@Composable
private fun CustomSearchEngineEditorDialog(
    initial: CustomSearchEngine?,
    existing: List<CustomSearchEngine>,
    onDismiss: () -> Unit,
    onSave: (CustomSearchEngine) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
    var template by remember(initial) { mutableStateOf(initial?.template.orEmpty()) }
    var favicon by remember(initial) { mutableStateOf(initial?.faviconUrl.orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = cs.surface,
        title = { Text(if (initial == null) "Add search engine" else "Edit search engine") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(value = name, onValueChange = { name = it; error = null }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Name") })
                OutlinedTextField(value = template, onValueChange = { template = it; error = null }, modifier = Modifier.fillMaxWidth(), singleLine = false, minLines = 2, label = { Text("Search URL") }, placeholder = { Text("https://example.com/search?q=%s") })
                Text("Use exactly one %s placeholder (or the legacy {query} form). The search terms are URL-encoded and HTTPS is required.", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                OutlinedTextField(value = favicon, onValueChange = { favicon = it; error = null }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Favicon URL (optional)") }, placeholder = { Text("https://example.com/favicon.ico") })
                error?.let { Text(it, color = cs.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val validName = SearchEngineManager.validateName(name)
                val validTemplate = SearchEngineManager.validateCustomTemplate(template)
                val validFavicon = SearchEngineManager.validateFavicon(favicon)
                when {
                    validName.isFailure -> error = validName.exceptionOrNull()?.message
                    validTemplate.isFailure -> error = validTemplate.exceptionOrNull()?.message
                    validFavicon.isFailure -> error = validFavicon.exceptionOrNull()?.message
                    SearchEngineManager.hasDuplicateName(validName.getOrThrow(), existing, initial?.name) -> error = "A provider with this name already exists."
                    else -> onSave(CustomSearchEngine(validName.getOrThrow(), validTemplate.getOrThrow(), validFavicon.getOrThrow()))
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AppLanguageDialog(
    selected: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    var query by remember { mutableStateOf("") }
    val options = listOf(
        "system" to stringResource(com.dhyra.browser.R.string.system_default),
        "en" to stringResource(com.dhyra.browser.R.string.english),
        "id" to stringResource(com.dhyra.browser.R.string.bahasa_indonesia)
    )
    val filtered = options.filter { it.second.contains(query.trim(), ignoreCase = true) }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth().heightIn(max = 620.dp),
            shape = RoundedCornerShape(24.dp),
            color = cs.surface,
            tonalElevation = 4.dp
        ) {
            Column(Modifier.fillMaxWidth().padding(20.dp)) {
                Text("Languages", style = MaterialTheme.typography.titleLarge, color = cs.onSurface)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    placeholder = { Text(stringResource(com.dhyra.browser.R.string.search_languages)) }
                )
                Spacer(Modifier.height(8.dp))
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    filtered.forEach { (tag, label) ->
                        Row(
                            Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { onSelect(tag) }.padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = selected == tag, onClick = { onSelect(tag) })
                            Spacer(Modifier.width(12.dp))
                            Text(label, color = cs.onSurface, fontSize = 15.sp)
                        }
                    }
                    if (filtered.isEmpty()) {
                        Text("No languages found", modifier = Modifier.padding(vertical = 16.dp), color = cs.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                    Text(stringResource(com.dhyra.browser.R.string.close))
                }
            }
        }
    }
}

// ---------- settings ----------

@Composable
internal fun SettingsScreen(
    state: PreferencesState,
    onBack: () -> Unit,
    onSave: (String, Any) -> Unit,
    onClear: () -> Unit,
    onResetSettings: () -> Unit,
    onSetDefaultBrowser: () -> Unit,
    onAbout: () -> Unit,
    onDownloads: () -> Unit,
    privateBrowsingSupported: Boolean,
    isSpace: Boolean = false
) {
    val cs = MaterialTheme.colorScheme
    var showHome by remember { mutableStateOf(false) }
    var showEngine by remember { mutableStateOf(false) }
    var showTheme by remember { mutableStateOf(false) }
    var showCustomSearch by remember { mutableStateOf(false) }
    var showTranslationLanguage by remember { mutableStateOf(false) }
    var showAppLanguage by remember { mutableStateOf(false) }
    var showClear by remember { mutableStateOf(false) }
    var showResetSettings by remember { mutableStateOf(false) }
    var editingEngine by remember { mutableStateOf<com.dhyra.browser.core.search.CustomSearchEngine?>(null) }
    var showEngineEditor by remember { mutableStateOf(false) }
    var deletingEngine by remember { mutableStateOf<com.dhyra.browser.core.search.CustomSearchEngine?>(null) }
    var query by remember { mutableStateOf("") }
    val normalizedQuery = query.trim()
    val searchAliases = mapOf(
        "umum" to "general", "privasi" to "privacy", "keamanan" to "security",
        "bahasa" to "language", "unduhan" to "downloads",
        "lanjutan" to "advanced", "tentang" to "about", "tema" to "theme",
        "terang" to "light", "gelap" to "dark", "riwayat" to "history",
        "bookmark" to "bookmarks", "beranda" to "home"
    )
    val queryKey = normalizedQuery.lowercase()
    val searchQuery = searchAliases[queryKey]
        ?: searchAliases.entries.firstOrNull { it.key.startsWith(queryKey) }?.value
        ?: normalizedQuery
    fun rowMatches(section: String, vararg values: String): Boolean = searchQuery.isBlank() ||
        section.contains(searchQuery, ignoreCase = true) ||
        values.any { it.contains(searchQuery, ignoreCase = true) }
    fun sectionMatches(section: String, vararg values: String): Boolean =
        searchQuery.isBlank() || section.contains(searchQuery, ignoreCase = true) ||
            values.any { it.contains(searchQuery, ignoreCase = true) }

    Column(Modifier.fillMaxSize().background(cs.background).navigationBarsPadding()) {
        SubpageBar(title = "Settings", onBack = onBack)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth().padding(horizontal = DhyraSpacing.md, vertical = DhyraSpacing.xs),
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) IconButton(onClick = { query = "" }) {
                    Icon(Icons.Outlined.Close, contentDescription = "Clear settings search")
                }
            },
            placeholder = { Text("Search settings") }
        )
        val generalRows = buildList<SettingsItem> {
            if (rowMatches("General", "default browser", "set as default")) add {
                SettingRow(Icons.Outlined.Language, "Default browser", "Set dhyra as your default browser") { onSetDefaultBrowser() }
            }
            if (rowMatches("General", "homepage", state.homepage, "start page")) add {
                SettingRow(Icons.Outlined.Home, "Homepage", state.homepage.ifBlank { "dhyra start page" }) { showHome = true }
            }
            if (rowMatches("General", "search engine", state.engine, "brave", "google", "bing", "duckduckgo", "yahoo", "ecosia", "custom provider")) add {
                SettingRow(Icons.Outlined.Search, "Default search engine", state.engine) { showEngine = true }
            }
            if (rowMatches("General", "theme", state.theme, "system", "system default", "light", "dark", "tema", "terang", "gelap")) add {
                SettingRow(Icons.Outlined.Brightness6, "Theme", state.theme) { showTheme = true }
            }
            if (rowMatches("General", "manage search engines", "custom providers", "add search engine", "edit search engine")) add {
                SettingRow(
                    Icons.Outlined.ManageSearch,
                    "Manage search engines",
                    "${SearchEngineManager.builtInEngines.size + state.customSearchEngines.size} available providers"
                ) { showEngine = true }
            }
            if (state.engine == SearchEngineManager.CUSTOM && rowMatches("General", "custom search url", state.customSearchUrl)) add {
                SettingRow(Icons.Outlined.Link, "Legacy custom search URL", state.customSearchUrl.ifBlank { "Set HTTPS template" }) {
                    showCustomSearch = true
                }
            }
            if (rowMatches("General", "reset settings", "restore defaults", "reset preferences")) add {
                SettingRow(Icons.Outlined.RestartAlt, "Reset settings", "Restore default preferences without deleting bookmarks or history") { showResetSettings = true }
            }
            if (rowMatches("General", "type on new tab", "focus", "keyboard")) add {
                SwitchRow(
                    icon = Icons.Outlined.Add,
                    title = "Type on new tab",
                    subtitle = "Open the keyboard as soon as a new tab opens",
                    checked = state.focusOnNewTab
                ) { onSave("focus_on_new_tab", it) }
            }
        }
        val languageRows = buildList<SettingsItem> {
            if (rowMatches("Languages", "language", "app language", "bahasa", "bahasa aplikasi", "english", "inggris", "bahasa indonesia", state.appLanguage)) {
                val appLanguageLabel = when (state.appLanguage) {
                    "en" -> "English"
                    "id" -> "Bahasa Indonesia"
                    else -> "System default"
                }
                add {
                    SettingRow(Icons.Outlined.Language, "App language", appLanguageLabel) {
                        showAppLanguage = true
                    }
                }
            }
            if (rowMatches("Languages", "preferred translation language", "translate", state.translationTarget)) {
                val preferredLanguage = TranslationLanguage.supported.firstOrNull { it.tag == state.translationTarget }?.label ?: "Indonesian"
                add {
                    SettingRow(Icons.Outlined.Translate, "Preferred translation language", preferredLanguage) {
                        showTranslationLanguage = true
                    }
                }
            }
        }
        val downloadRows = buildList<SettingsItem> {
            // The normal download database must not be reachable from the space context.
            if (!isSpace && rowMatches("Downloads", "downloads", "download manager", "files")) add {
                SettingRow(Icons.Outlined.Download, "Download manager", "View and open downloaded files", onDownloads)
            }
        }
        val advancedRows = buildList<SettingsItem> {
            if (rowMatches("Advanced", "engine", "webview", "provider", "capabilities")) add {
                SettingRow(Icons.Outlined.Memory, "Browser engine details", "System WebView provider and supported capabilities", onAbout)
            }
        }
        val privacyRows = buildList<SettingsItem> {
            if (rowMatches("Privacy and security", "shields", "trackers", "ads", "block list", "tracking protection")) add {
                SwitchRow(
                    icon = Icons.Outlined.Shield,
                    title = "Block trackers & ads",
                    subtitle = "Uses the built-in block list",
                    checked = state.tracking
                ) { onSave("tracking_protection", it) }
            }
            if (rowMatches("Privacy and security", "pop-ups", "popup", "windows")) add {
                SwitchRow(
                    icon = Icons.Outlined.VisibilityOff,
                    title = "Block pop-ups",
                    subtitle = "Stops pop-up windows from opening",
                    checked = state.popup
                ) { onSave("popup_blocker", it) }
            }
            // This dialog operates on the normal profile and can reveal normal-profile counts.
            if (!isSpace && rowMatches("Privacy and security", "clear browsing data", "cookies", "site storage", "history", "cache")) add {
                SettingRow(Icons.Outlined.DeleteOutline, "Clear browsing data", "Cookies, site storage and history") { showClear = true }
            }
            if (rowMatches("Privacy and security", "space", "isolated profile")) add {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.VisibilityOff, contentDescription = null, tint = cs.onSurfaceVariant, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text("space", fontSize = 15.sp, lineHeight = 22.sp, color = cs.onSurface)
                            Text(
                                if (privateBrowsingSupported) "Isolated WebView profile available on this device"
                                else "Unavailable: this WebView provider cannot safely isolate and clear space data",
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                color = if (privateBrowsingSupported) cs.onSurfaceVariant else cs.error
                            )
                        }
                    }
            }
        }
        val aboutRows = buildList<SettingsItem> {
            if (rowMatches("About", "about dhyra", BuildConfig.VERSION_NAME, "version")) add {
                SettingRow(Icons.Outlined.Info, "About dhyra", "Version ${BuildConfig.VERSION_NAME}") { onAbout() }
            }
        }

        LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
            if (sectionMatches("General", "default browser", "homepage", "search engine", "custom providers", "theme", "light", "dark", "type on new tab", "reset settings") && generalRows.isNotEmpty()) {
                item { SettingsGroup("General", generalRows) }
            }
            if (sectionMatches("Privacy and security", "privacy", "security", "shields", "trackers", "ads", "pop-ups", "clear browsing data", "cookies", "site storage", "space", "isolated profile") && privacyRows.isNotEmpty()) {
                item { SettingsGroup("Privacy and security", privacyRows) }
            }
            if (sectionMatches("Languages", "language", "translation", "translate", "translated page", "target language") && languageRows.isNotEmpty()) {
                item { SettingsGroup("Languages", languageRows) }
            }
            if (sectionMatches("Downloads", "downloads", "download manager", "files") && downloadRows.isNotEmpty()) {
                item { SettingsGroup("Downloads", downloadRows) }
            }
            if (sectionMatches("Advanced", "advanced", "engine", "webview", "provider", "capabilities") && advancedRows.isNotEmpty()) {
                item { SettingsGroup("Advanced", advancedRows) }
            }
            if (sectionMatches("About", "about dhyra", BuildConfig.VERSION_NAME, "version") && aboutRows.isNotEmpty()) {
                item { SettingsGroup("About", aboutRows) }
            }
            if (normalizedQuery.isNotBlank() && generalRows.isEmpty() && languageRows.isEmpty() &&
                downloadRows.isEmpty() && advancedRows.isEmpty() && privacyRows.isEmpty() && aboutRows.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text("No settings found for ‘$normalizedQuery’", color = cs.onSurfaceVariant)
                    }
                }
            }
            item { Spacer(Modifier.height(28.dp)) }
        }
    }

    if (showEngine) {
        SearchEngineCatalogDialog(
            selected = state.engine,
            custom = state.customSearchEngines,
            legacyCustomConfigured = state.customSearchUrl.isNotBlank(),
            onSelect = { value ->
                if (value == SearchEngineManager.CUSTOM) {
                    showCustomSearch = true
                } else {
                    onSave("search_engine", value)
                }
                showEngine = false
            },
            onAdd = {
                showEngine = false
                editingEngine = null
                showEngineEditor = true
            },
            onEdit = { engine ->
                showEngine = false
                editingEngine = engine
                showEngineEditor = true
            },
            onDelete = { deletingEngine = it },
            onDismiss = { showEngine = false }
        )
    }

    if (showEngineEditor) {
        CustomSearchEngineEditorDialog(
            initial = editingEngine,
            existing = state.customSearchEngines,
            onDismiss = { showEngineEditor = false; editingEngine = null },
            onSave = { replacement ->
                val updated = state.customSearchEngines.filterNot { it.name == editingEngine?.name } + replacement
                onSave("custom_search_engines_json", SearchEngineManager.encodeCustomEngines(updated))
                onSave("search_engine", replacement.name)
                showEngineEditor = false
                editingEngine = null
            }
        )
    }

    deletingEngine?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingEngine = null },
            containerColor = cs.surface,
            title = { Text("Delete search engine?") },
            text = { Text("${target.name} will be removed from your saved search providers.") },
            confirmButton = {
                TextButton(onClick = {
                    val updated = state.customSearchEngines.filterNot { it.name == target.name }
                    onSave("custom_search_engines_json", SearchEngineManager.encodeCustomEngines(updated))
                    if (state.engine == target.name) onSave("search_engine", SearchEngineManager.GOOGLE)
                    deletingEngine = null
                }) { Text("Delete", color = cs.error) }
            },
            dismissButton = { TextButton(onClick = { deletingEngine = null }) { Text("Cancel") } }
        )
    }

    if (showResetSettings) {
        AlertDialog(
            onDismissRequest = { showResetSettings = false },
            containerColor = cs.surface,
            title = { Text("Reset settings?") },
            text = { Text("Preferences will return to their defaults. Your bookmarks, history and saved shortcuts will remain.") },
            confirmButton = {
                TextButton(onClick = { onResetSettings(); showResetSettings = false }) { Text("Reset settings", color = cs.error) }
            },
            dismissButton = { TextButton(onClick = { showResetSettings = false }) { Text("Cancel") } }
        )
    }

    if (showHome) {
        var draft by remember { mutableStateOf(state.homepage) }
        AlertDialog(
            onDismissRequest = { showHome = false },
            containerColor = cs.surface,
            title = { Text("Homepage") },
            text = {
                Column {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("https://example.com") }
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Leave empty to use the dhyra start page.",
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = cs.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onSave("homepage", if (draft.isBlank()) "" else BrowserAddressResolver.normalizeHomepage(draft))
                    showHome = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showHome = false }) { Text("Cancel") } }
        )
    }

    if (showCustomSearch) {
        var draft by remember(state.customSearchUrl) { mutableStateOf(state.customSearchUrl) }
        var error by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showCustomSearch = false },
            containerColor = cs.surface,
            title = { Text("Custom search provider") },
            text = {
                Column {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it; error = null },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        isError = error != null,
                        label = { Text("Search URL template") },
                        placeholder = { Text("https://example.com/search?q={query}") }
                    )
                    Text(
                        "Use {query} where the encoded search terms belong. HTTPS is required.",
                        style = MaterialTheme.typography.bodySmall,
                        color = error?.let { cs.error } ?: cs.onSurfaceVariant
                    )
                    error?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = cs.error) }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val result = SearchEngineManager.validateCustomTemplate(draft)
                    result.onSuccess { normalized ->
                        onSave("custom_search_url", normalized)
                        onSave("search_engine", SearchEngineManager.CUSTOM)
                        showCustomSearch = false
                    }.onFailure { error = it.message ?: "Invalid search URL." }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showCustomSearch = false }) { Text("Cancel") } }
        )
    }

    if (showAppLanguage) {
        AppLanguageDialog(
            selected = state.appLanguage,
            onSelect = { language ->
                onSave("app_language", language)
                showAppLanguage = false
            },
            onDismiss = { showAppLanguage = false }
        )
    }

    if (showTheme) {
        ChoiceDialog(
            title = "Theme",
            options = THEME_OPTIONS,
            selected = state.theme,
            onPick = {
                onSave("theme", it)
                showTheme = false
            },
            onDismiss = { showTheme = false }
        )
    }

    if (showTranslationLanguage) {
        val choices = TranslationLanguage.supported.filter { it.tag != "auto" }
        val selectedLabel = choices.firstOrNull { it.tag == state.translationTarget }?.label ?: "Indonesian"
        ChoiceDialog(
            title = "Preferred translation language",
            options = choices.map { it.label },
            selected = selectedLabel,
            onPick = { label ->
                choices.firstOrNull { it.label == label }?.let { onSave("translation_target", it.tag) }
                showTranslationLanguage = false
            },
            onDismiss = { showTranslationLanguage = false }
        )
    }

    if (showClear && !isSpace) {
        AlertDialog(
            onDismissRequest = { showClear = false },
            containerColor = cs.surface,
            title = { Text("Clear browsing data?") },
            text = { Text("This clears history, cookies and site storage of regular tabs. It can sign you out of websites.") },
            confirmButton = {
                TextButton(onClick = {
                    onClear()
                    showClear = false
                }) { Text("Clear", color = cs.error) }
            },
            dismissButton = { TextButton(onClick = { showClear = false }) { Text("Cancel") } }
        )
    }
}

// ---------- bookmarks and history ----------
