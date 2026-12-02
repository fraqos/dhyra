@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalFoundationApi::class,
    ExperimentalLayoutApi::class,
    ExperimentalComposeUiApi::class
)

package com.dhyra.browser.ui.screens

import com.dhyra.browser.ui.localization.Text

import com.dhyra.browser.browser.*

import com.dhyra.browser.data.*

import com.dhyra.browser.*
import com.dhyra.browser.ui.theme.*
import com.dhyra.browser.ui.components.*

import android.graphics.Bitmap
import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val CLOSE_TAB_ANIMATION_MS = 190L
private const val CLOSE_ALL_BASE_ANIMATION_MS = 210L
private const val CLOSE_ALL_STAGGER_MS = 24L
private const val CLOSE_ALL_STAGGER_LIMIT = 8

/**
 * Tab switcher: a compact adaptive grid. Individual tabs can be swiped or closed; regular
 * group-close supports Undo, while SPACE group-close requires explicit confirmation.
 */
@Composable
internal fun TabsScreen(
    controller: BrowserController,
    startOnPrivate: Boolean,
    onBack: () -> Unit,
    onSelect: (Int) -> Unit,
    onClose: (Int) -> Unit,
    onNew: (Boolean) -> Unit,
    onCloseAll: (Boolean) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    var showPrivate by remember { mutableStateOf(startOnPrivate) }
    var closingAll by remember { mutableStateOf(false) }
    var confirmPrivateCloseAll by remember { mutableStateOf(false) }
    var tabQuery by remember { mutableStateOf("") }
    val regularTabs = controller.tabs.filter { !it.isPrivate }
    val privateTabs = controller.tabs.filter { it.isPrivate }
    val privateBrowsingSupported = controller.supportsSpaceProfiles
    val spaceReady = controller.spaceReady
    val allVisible = if (showPrivate) privateTabs else regularTabs
    LaunchedEffect(privateTabs.size, showPrivate) {
        // When the final space tab closes, return to the normal list; while space is
        // alive, do not offer a control that exposes normal tab titles or previews.
        if (showPrivate && privateTabs.isEmpty()) showPrivate = false
    }
    val normalizedQuery = tabQuery.trim()
    val visible = remember(allVisible, normalizedQuery) {
        if (normalizedQuery.isBlank()) allVisible else allVisible.filter {
            it.title.contains(normalizedQuery, ignoreCase = true) ||
                it.url.contains(normalizedQuery, ignoreCase = true)
        }
    }
    val startCloseAll: (Boolean) -> Unit = { privateGroup ->
        val groupSize = if (privateGroup) privateTabs.size else regularTabs.size
        if (groupSize > 0 && !closingAll) {
            tabQuery = ""
            closingAll = true
            scope.launch {
                val staggerCount = minOf((groupSize - 1).coerceAtLeast(0), CLOSE_ALL_STAGGER_LIMIT)
                val totalDuration = CLOSE_ALL_BASE_ANIMATION_MS + staggerCount * CLOSE_ALL_STAGGER_MS
                delay(totalDuration + 28L)
                onCloseAll(privateGroup)
                closingAll = false
            }
        }
    }

    Column(Modifier.fillMaxSize().background(cs.background)) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = "Back", tint = cs.onSurface)
            }
            Spacer(Modifier.weight(1f))
            ModeSwitch(
                showPrivate = showPrivate,
                regularCount = regularTabs.size,
                privateCount = privateTabs.size,
                enabled = !closingAll && !confirmPrivateCloseAll,
                onChange = { showPrivate = it }
            )
            Spacer(Modifier.weight(1f))
            IconButton(
                onClick = {
                    if (allVisible.isNotEmpty() && !closingAll) {
                        if (showPrivate) confirmPrivateCloseAll = true
                        else startCloseAll(false)
                    }
                },
                enabled = allVisible.isNotEmpty() && !closingAll && !confirmPrivateCloseAll
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteSweep,
                    contentDescription = if (showPrivate) "Close all ${privateTabs.size} space tabs" else "Close all ${regularTabs.size} tabs",
                    tint = if (allVisible.isNotEmpty()) cs.onSurface else cs.onSurface.copy(alpha = 0.34f)
                )
            }
        }

        if (showPrivate && !privateBrowsingSupported) {
            Text(
                text = "This WebView provider cannot safely isolate and clear space storage. Update Android System WebView; space tabs stay disabled.",
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                color = cs.error,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
        } else if (showPrivate && !spaceReady) {
            Text(
                text = "Securing the space profile before it can be used…",
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                color = cs.onSurfaceVariant,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
        }

        if (allVisible.size > 4) {
            OutlinedTextField(
                value = tabQuery,
                onValueChange = { tabQuery = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                singleLine = true,
                enabled = !closingAll,
                shape = RoundedCornerShape(16.dp),
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                placeholder = { Text("Search tabs") },
                trailingIcon = {
                    if (tabQuery.isNotEmpty()) {
                        IconButton(onClick = { tabQuery = "" }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Clear tab search")
                        }
                    }
                }
            )
        }

        if (visible.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    text = if (normalizedQuery.isNotBlank()) "No matching tabs" else if (showPrivate) "No space tabs" else "No open tabs",
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    color = cs.onSurfaceVariant
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 154.dp),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(visible, key = { _, tab -> tab.id }) { index, tab ->
                    val placementModifier = Modifier.animateItem(
                        fadeInSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
                        placementSpec = spring(
                            dampingRatio = 0.92f,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        fadeOutSpec = tween(durationMillis = 150, easing = FastOutLinearInEasing)
                    )
                    TabCard(
                        modifier = placementModifier,
                        tab = tab,
                        selected = tab.id == controller.activeTabId,
                        thumbnail = controller.thumbnailOf(tab.id),
                        favicon = controller.faviconOf(tab.id),
                        cascadeIndex = index,
                        closingAll = closingAll,
                        onClick = { onSelect(tab.id) },
                        onClose = { onClose(tab.id) }
                    )
                }
            }
        }

        Row(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Button(
                onClick = { onNew(showPrivate) },
                enabled = !closingAll && (!showPrivate || (privateBrowsingSupported && spaceReady)),
                modifier = Modifier.height(48.dp).widthIn(min = 156.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = cs.primary, contentColor = cs.onPrimary)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = when {
                        showPrivate && !privateBrowsingSupported -> "space unavailable"
                        showPrivate && !spaceReady -> "Preparing space storage…"
                        showPrivate -> "New space tab"
                        else -> "New tab"
                    },
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }

    if (confirmPrivateCloseAll) {
        AlertDialog(
            onDismissRequest = { confirmPrivateCloseAll = false },
            title = { Text("Close all space tabs?") },
            text = {
                Text(
                    "${privateTabs.size} space tab${if (privateTabs.size == 1) "" else "s"} will be closed and cannot be restored."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmPrivateCloseAll = false
                        startCloseAll(true)
                    },
                    enabled = privateTabs.isNotEmpty() && !closingAll,
                    colors = ButtonDefaults.textButtonColors(contentColor = cs.error)
                ) { Text("Close tabs") }
            },
            dismissButton = {
                TextButton(onClick = { confirmPrivateCloseAll = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ModeSwitch(
    showPrivate: Boolean,
    regularCount: Int,
    privateCount: Int,
    enabled: Boolean,
    onChange: (Boolean) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier
            .clip(RoundedCornerShape(22.dp))
            .background(cs.surfaceVariant)
            .padding(3.dp)
    ) {
        if (showPrivate) {
            // One-way into space for the lifetime of that session. The final space
            // tab auto-returns to the normal list after its profile has been closed.
            ModeSegment("space $privateCount", selected = true, enabled = false) {}
        } else {
            ModeSegment("Tabs $regularCount", selected = true, enabled = false) {}
            ModeSegment("space", selected = false, enabled = enabled) { onChange(true) }
        }
    }
}

@Composable
private fun ModeSegment(label: String, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Box(
        Modifier
            .clip(RoundedCornerShape(19.dp))
            .background(if (selected) cs.surface else Color.Transparent)
            .clickable(enabled = enabled, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) cs.onSurface else cs.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun TabCard(
    modifier: Modifier = Modifier,
    tab: BrowserTab,
    selected: Boolean,
    thumbnail: Bitmap?,
    favicon: Bitmap?,
    cascadeIndex: Int,
    closingAll: Boolean,
    onClick: () -> Unit,
    onClose: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val offsetX = remember { Animatable(0f) }
    var widthPx by remember { mutableFloatStateOf(1f) }
    var closing by remember { mutableStateOf(false) }
    val exitDelay = if (closingAll) minOf(cascadeIndex, CLOSE_ALL_STAGGER_LIMIT) * CLOSE_ALL_STAGGER_MS.toInt() else 0
    val visibility by animateFloatAsState(
        targetValue = if (closingAll || closing) 0f else 1f,
        animationSpec = tween(
            durationMillis = CLOSE_TAB_ANIMATION_MS.toInt(),
            delayMillis = exitDelay,
            easing = FastOutSlowInEasing
        ),
        label = "tabCardVisibility"
    )

    val blank = isBlankPage(tab.url)
    val title = if (blank) "New tab" else tab.title.ifBlank { siteLabelOf(tab.url) }
    val label = if (blank) "New tab" else siteLabelOf(tab.url)
    val accent = tileColorFor(label)
    val foreground = if (tab.isPrivate) SpaceText else cs.onSurface
    val muted = if (tab.isPrivate) SpaceText.copy(alpha = 0.7f) else cs.onSurfaceVariant
    val shape = MaterialTheme.shapes.large

    Box(
        modifier
            .fillMaxWidth()
            .aspectRatio(0.92f)
            .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
            .graphicsLayer {
                translationX = offsetX.value
                val drag = (abs(offsetX.value) / widthPx).coerceIn(0f, 1f)
                alpha = visibility * (1f - drag)
                val scale = 0.94f + 0.06f * visibility
                scaleX = scale
                scaleY = scale
                translationY = (1f - visibility) * 16.dp.toPx()
                rotationZ = (1f - visibility) * -0.8f
                transformOrigin = TransformOrigin.Center
            }
            .pointerInput(tab.id, closingAll, closing) {
                if (closingAll || closing) return@pointerInput
                detectHorizontalDragGestures(
                    onDragEnd = {
                        scope.launch {
                            if (abs(offsetX.value) > widthPx * 0.35f) {
                                val direction = if (offsetX.value > 0f) 1f else -1f
                                offsetX.animateTo(
                                    direction * widthPx * 1.16f,
                                    tween(170, easing = FastOutSlowInEasing)
                                )
                                closing = true
                                onClose()
                            } else {
                                offsetX.animateTo(0f, tween(170, easing = FastOutSlowInEasing))
                            }
                        }
                    },
                    onDragCancel = {
                        scope.launch { offsetX.animateTo(0f, tween(150, easing = FastOutSlowInEasing)) }
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        scope.launch { offsetX.snapTo(offsetX.value + dragAmount) }
                    }
                )
            }
    ) {
        Surface(
            modifier = Modifier.fillMaxSize().clip(shape).clickable(enabled = !closingAll && !closing, onClick = onClick),
            shape = shape,
            color = if (tab.isPrivate) SpaceTint else cs.surface,
            border = if (selected) BorderStroke(2.dp, cs.primary) else BorderStroke(1.dp, cs.outline)
        ) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().height(48.dp).padding(start = 12.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(18.dp).clip(CircleShape).background(accent.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (favicon != null && !tab.isPrivate) {
                            Image(
                                bitmap = remember(favicon) { favicon.asImageBitmap() },
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                        } else {
                            Text(
                                text = if (blank) "+" else monogramOf(label),
                                fontSize = 10.sp,
                                lineHeight = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = foreground
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = title,
                        modifier = Modifier.weight(1f),
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        fontWeight = FontWeight.Medium,
                        color = foreground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    IconButton(
                        onClick = {
                            if (!closing) {
                                closing = true
                                scope.launch {
                                    delay(CLOSE_TAB_ANIMATION_MS)
                                    onClose()
                                }
                            }
                        },
                        modifier = Modifier.size(48.dp),
                        enabled = !closingAll && !closing
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Close tab",
                            tint = muted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 8.dp, bottom = 8.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (tab.isPrivate) Color.Black.copy(alpha = 0.22f) else cs.background),
                    contentAlignment = Alignment.Center
                ) {
                    if (thumbnail != null && !tab.isPrivate && !blank) {
                        val image = remember(thumbnail) { thumbnail.asImageBitmap() }
                        Image(
                            bitmap = image,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.TopCenter
                        )
                    } else {
                        Icon(
                            imageVector = when {
                                tab.isPrivate -> Icons.Outlined.VisibilityOff
                                blank -> Icons.Outlined.Search
                                else -> Icons.Outlined.Public
                            },
                            contentDescription = null,
                            tint = muted.copy(alpha = 0.6f),
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
        }
    }
}
