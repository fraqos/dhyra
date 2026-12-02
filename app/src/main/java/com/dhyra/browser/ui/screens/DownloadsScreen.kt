package com.dhyra.browser.ui.screens

import com.dhyra.browser.ui.localization.Text

import com.dhyra.browser.data.*

import com.dhyra.browser.ui.localization.localizePlainUiText



import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.lifecycle.repeatOnLifecycle

// ---------- shared building blocks ----------

@Composable
internal fun DownloadsScreen(onBack: () -> Unit, refreshKey: Int) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    var rows by remember { mutableStateOf(emptyList<DownloadRow>()) }
    var loadError by remember { mutableStateOf(false) }
    var pendingRemove by remember { mutableStateOf<DownloadRow?>(null) }

    suspend fun load() {
        try {
            val items = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                val cursor = manager.query(DownloadManager.Query())
                val result = mutableListOf<DownloadRow>()
                cursor?.use { c ->
                    val idCol = c.getColumnIndexOrThrow(DownloadManager.COLUMN_ID)
                    val titleCol = c.getColumnIndexOrThrow(DownloadManager.COLUMN_TITLE)
                    val statusCol = c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)
                    val totalCol = c.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                    val soFarCol = c.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                    val uriCol = c.getColumnIndex(DownloadManager.COLUMN_URI)
                    while (c.moveToNext()) {
                        result += DownloadRow(
                            id = c.getLong(idCol),
                            title = c.getString(titleCol) ?: "Download",
                            status = statusLabel(c.getInt(statusCol)),
                            total = c.getLong(totalCol),
                            downloaded = c.getLong(soFarCol),
                            origin = if (uriCol >= 0) runCatching { Uri.parse(c.getString(uriCol)).host }.getOrNull() ?: "Unknown source" else "Unknown source"
                        )
                    }
                }
                result
            }
            rows = items.sortedByDescending { row -> row.id }
            loadError = false
        } catch (_: Exception) {
            // Keep the last successful snapshot visible while reporting that refresh failed.
            loadError = true
        }
    }

    LaunchedEffect(refreshKey, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
            while (true) {
                load()
                val active = com.dhyra.browser.core.downloads.shouldPollDownloadStatus(rows.map { it.status })
                delay(if (active) 1_200 else 15_000)
            }
        }
    }

    Column(Modifier.fillMaxSize().background(cs.background).navigationBarsPadding()) {
        SubpageBar(
            title = "Downloads",
            onBack = onBack,
            trailing = {
                IconButton(onClick = { scope.launch { load() } }) {
                    Icon(Icons.Outlined.Refresh, contentDescription = "Refresh downloads", tint = cs.onSurface)
                }
            }
        )
        when {
            loadError && rows.isEmpty() -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Downloads could not be loaded", color = cs.onSurface)
                    TextButton(onClick = { scope.launch { load() } }) { Text("Try again") }
                }
            }
            rows.isEmpty() -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(text = "No downloads yet", fontSize = 15.sp, lineHeight = 22.sp, color = cs.onSurfaceVariant)
            }
            else -> LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
                if (loadError) item {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Showing the last successful refresh.", modifier = Modifier.weight(1f), color = cs.error, fontSize = 12.sp)
                        TextButton(onClick = { scope.launch { load() } }) { Text("Retry") }
                    }
                }
                items(rows, key = { it.id }) { row ->
                    Row(
                        Modifier.fillMaxWidth().padding(start = 20.dp, end = 4.dp, top = 11.dp, bottom = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.InsertDriveFile, contentDescription = null, tint = cs.onSurfaceVariant)
                        Spacer(Modifier.width(13.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = row.title,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = cs.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text("From ${row.origin}", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${row.status} · ${formatBytes(row.downloaded)} / ${if (row.total > 0) formatBytes(row.total) else "size unknown"}" +
                                    if (row.total > 0) " · ${(row.downloaded * 100 / row.total.coerceAtLeast(1)).coerceIn(0, 100)}%" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant
                            )
                            if (row.status == "Downloading" && row.total > 0) {
                                Spacer(Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { (row.downloaded.toFloat() / row.total.toFloat()).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(3.dp),
                                    color = cs.primary,
                                    trackColor = cs.surfaceVariant
                                )
                            }
                        }
                        if (row.status == "Completed") {
                            IconButton(onClick = {
                                val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                                runCatching {
                                    val uri = manager.getUriForDownloadedFile(row.id)
                                    if (uri != null) {
                                        val mime = context.contentResolver.getType(uri) ?: "*/*"
                                        context.startActivity(Intent(Intent.ACTION_VIEW).apply {
                                            setDataAndType(uri, mime)
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        })
                                    } else Toast.makeText(context, localizePlainUiText(context, "File is no longer available"), Toast.LENGTH_SHORT).show()
                                }.onFailure { Toast.makeText(context, localizePlainUiText(context, "No compatible app can open this file"), Toast.LENGTH_SHORT).show() }
                            }) { Icon(Icons.Outlined.OpenInNew, contentDescription = "Open ${row.title}", tint = cs.primary) }
                        }
                        IconButton(onClick = {
                            if (row.status == "Downloading" || row.status == "Pending" || row.status == "Paused") {
                                val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                                manager.remove(row.id)
                                scope.launch { load() }
                            } else {
                                pendingRemove = row
                            }
                        }) {
                            Icon(
                                if (row.status == "Downloading" || row.status == "Pending" || row.status == "Paused") Icons.Outlined.Close else Icons.Outlined.DeleteOutline,
                                contentDescription = if (row.status == "Downloading" || row.status == "Pending" || row.status == "Paused") "Cancel ${row.title}" else "Remove ${row.title}",
                                tint = cs.onSurfaceVariant
                            )
                        }
                    }
                    HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.55f))
                }
            }
        }
    }

    pendingRemove?.let { row ->
        AlertDialog(
            onDismissRequest = { pendingRemove = null },
            containerColor = cs.surface,
            title = { Text("Remove download?") },
            text = { Text("Remove ${row.title} from download history and delete its downloaded file if it is still present?") },
            confirmButton = {
                TextButton(onClick = {
                    val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                    manager.remove(row.id)
                    pendingRemove = null
                    scope.launch { load() }
                }) { Text("Remove", color = cs.error) }
            },
            dismissButton = { TextButton(onClick = { pendingRemove = null }) { Text("Cancel") } }
        )
    }
}

// ---------- about ----------
