@file:OptIn(ExperimentalFoundationApi::class)

package com.dhyra.browser.ui.screens

import com.dhyra.browser.ui.localization.Text

import com.dhyra.browser.data.*




import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.DateFormat
import java.util.Date

// ---------- shared building blocks ----------

@Composable
internal fun EntriesScreen(
    title: String,
    entries: List<SavedPage>,
    emptyText: String,
    onBack: () -> Unit,
    onOpen: (String) -> Unit,
    onDelete: (String) -> Unit,
    onEdit: ((SavedPage, SavedPage) -> Unit)? = null,
    onClearAll: (() -> Unit)? = null,
    onImport: (() -> Unit)? = null,
    onExport: (() -> Unit)? = null
) {
    val cs = MaterialTheme.colorScheme
    var query by remember(title) { mutableStateOf("") }
    var editingEntry by remember(title) { mutableStateOf<SavedPage?>(null) }
    val filtered = remember(entries, query) {
        val terms = query.trim().lowercase()
        if (terms.isEmpty()) entries else entries.filter {
            it.title.lowercase().contains(terms) || it.url.lowercase().contains(terms)
        }
    }
    Column(Modifier.fillMaxSize().background(cs.background).navigationBarsPadding()) {
        SubpageBar(
            title = title,
            onBack = onBack,
            trailing = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onImport != null) IconButton(onClick = onImport) {
                        Icon(Icons.Outlined.FileOpen, contentDescription = "Import bookmarks", tint = cs.onSurface)
                    }
                    if (onExport != null) IconButton(onClick = onExport) {
                        Icon(Icons.Outlined.FileDownload, contentDescription = "Export bookmarks", tint = cs.onSurface)
                    }
                    if (onClearAll != null && entries.isNotEmpty()) {
                        TextButton(onClick = onClearAll) { Text("Clear", color = cs.primary) }
                    }
                }
            }
        )
        if (entries.isNotEmpty()) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                singleLine = true,
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                placeholder = { Text("Search $title") }
            )
        }
        if (filtered.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    text = if (entries.isEmpty()) emptyText else "No matching entries",
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    color = cs.onSurfaceVariant
                )
            }
        } else {
            // Keep the section collection explicitly typed. Map.Entry and Pair have
            // different component types; mixing them in an if-expression widened the
            // inferred type and made Compose select items(count: Int) instead of
            // items(items: List<SavedPage>) in the Kotlin compiler.
            val sections: List<Pair<String, List<SavedPage>>> = remember(filtered, title) {
                if (title.equals("History", ignoreCase = true)) {
                    filtered.groupBy { page ->
                        DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(page.timestamp))
                    }.map { (dateLabel, pages) -> dateLabel to pages }
                } else {
                    listOf("" to filtered)
                }
            }
            LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
                sections.forEach { section ->
                    val dateLabel = section.first
                    val sectionEntries: List<SavedPage> = section.second
                    if (dateLabel.isNotBlank()) {
                        stickyHeader(key = "history-$dateLabel") {
                            Surface(color = cs.background.copy(alpha = 0.96f)) {
                                Text(
                                    dateLabel,
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 9.dp),
                                    color = cs.primary,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                    items(
                        items = sectionEntries,
                        key = { page: SavedPage -> "${page.url}#${page.timestamp}" }
                    ) { entry: SavedPage ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable { onOpen(entry.url) }
                                .padding(start = 24.dp, end = 4.dp, top = 7.dp, bottom = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = entry.title.ifBlank { entry.url },
                                    fontSize = 15.sp,
                                    lineHeight = 22.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = cs.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = siteLabelOf(entry.url) + " • " +
                                        DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
                                            .format(Date(entry.timestamp)),
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp,
                                    color = cs.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (onEdit != null) IconButton(onClick = { editingEntry = entry }) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Edit bookmark", tint = cs.onSurfaceVariant)
                            }
                            IconButton(onClick = { onDelete(entry.url) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove", tint = cs.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }

    editingEntry?.let { original ->
        var name by remember(original) { mutableStateOf(original.title) }
        var address by remember(original) { mutableStateOf(original.url) }
        var error by remember(original) { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { editingEntry = null },
            containerColor = cs.surface,
            title = { Text("Edit bookmark") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it; error = null }, singleLine = true, label = { Text("Name") })
                    OutlinedTextField(value = address, onValueChange = { address = it; error = null }, singleLine = true, label = { Text("URL") })
                    error?.let { Text(it, color = cs.error, style = MaterialTheme.typography.bodySmall) }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val raw = address.trim()
                    val candidate = if (raw.contains("://")) raw else "https://$raw"
                    if (name.isBlank()) error = "Enter a bookmark name."
                    else if (!com.dhyra.browser.core.nav.DhyraNavigationManager.isHttpUrl(candidate)) error = "Enter a valid HTTP or HTTPS URL."
                    else {
                        onEdit?.invoke(original, original.copy(title = name.trim(), url = candidate))
                        editingEntry = null
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editingEntry = null }) { Text("Cancel") } }
        )
    }
}

// ---------- downloads ----------
