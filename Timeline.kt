package com.dwp.mastercut

import android.app.Application
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.view.TextureView
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.opengl.GLES20
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.OptIn
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Paint as ComposePaint
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke as DrawStroke
import androidx.compose.ui.zIndex
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.graphics.createBitmap
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.AndroidViewModel
import androidx.media3.common.C
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.VideoFrameProcessingException
import androidx.media3.common.VideoSize
import androidx.media3.common.util.GlProgram
import androidx.media3.common.util.GlUtil
import androidx.media3.common.VideoCompositorSettings
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.audio.SpeedProvider
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.BaseGlShaderProgram
import androidx.media3.effect.BitmapOverlay
import androidx.media3.effect.GlEffect
import androidx.media3.effect.GlShaderProgram
import androidx.media3.effect.MatrixTransformation
import androidx.media3.effect.RgbMatrix
import androidx.media3.effect.OverlayEffect
import androidx.media3.common.OverlaySettings
import androidx.media3.effect.StaticOverlaySettings
import androidx.media3.effect.Presentation
import androidx.media3.effect.ScaleAndRotateTransformation
import androidx.media3.effect.TextureOverlay
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import com.dwp.mastercut.ui.theme.MasterCutTheme
import com.google.common.collect.ImmutableList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentHashMap
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.time.Duration.Companion.milliseconds
import androidx.media3.common.util.Size as MediaSize

// ───────────────────────── Timeline constants ─────────────────────────
internal val RulerHeight = 14.dp
internal val TransitionLaneHeight = 12.dp
internal val TrackHeight = 37.dp
internal val OverlayFxTrackHeight = 25.dp
internal val ToolbarHeight = 28.dp

internal fun trackRowHeight(track: TrackInfo): Dp =
    if (track.id.startsWith("FX")) OverlayFxTrackHeight else TrackHeight

/** Time → pixel helpers (single rounding point for gap-free rendering). */
internal fun timeToPx(ms: Long, dpPerSec: Float, density: Float): Int =
    ((ms / 1000f) * dpPerSec * density).roundToInt()

internal fun timeToPxF(ms: Long, dpPerSec: Float, density: Float): Float =
    (ms / 1000f) * dpPerSec * density

// ───────────────────────── Timeline ─────────────────────────
@Composable
internal fun Timeline(state: EditorState, modifier: Modifier = Modifier) {
    val visibleRowsHeight = state.tracks.take(3).fold(0.dp) { total, track -> total + trackRowHeight(track) }
    val visibleTimelineHeight = ToolbarHeight + RulerHeight + visibleRowsHeight + 2.dp

    Column(
        modifier = modifier
            .then(if (state.timelineFullscreen) Modifier.fillMaxSize() else Modifier.fillMaxWidth().height(visibleTimelineHeight))
            .background(Color(0xFF141414))
            .pointerInput(Unit) {
                detectTapGestures(onTap = { state.clearSelection() })
            }
    ) {
        TimelineToolbar(state)

        Row(modifier = Modifier.fillMaxWidth().weight(1f)) {
            val verticalTrackScroll = rememberScrollState()

            Column(
                modifier = Modifier
                    .width(140.dp)
                    .fillMaxHeight()
                    .background(BarDark)
            ) {
                Spacer(Modifier.height(RulerHeight))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(verticalTrackScroll)
                ) {
                    state.tracks.forEach { track ->
                        val isDefaultTrack = track.id == "V1" || track.id.startsWith("FX") || track.id == "O1" || track.id == "A1"
                        TrackHeader(
                            track = track,
                            extraHeight = trackRowHeight(track) - TrackHeight,
                            isActive = track.id == state.activeTrackId,
                            selected = track.id in state.navTracks,
                            isDeletable = !isDefaultTrack,
                            onClick = { state.selectTrack(track.id) },
                            onToggleNav = { state.toggleNavTrack(track.id) },
                            onToggleMute = { state.toggleTrackMute(track.id) },
                            onToggleLock = { state.toggleTrackLock(track.id) },
                            onToggleHide = { state.toggleTrackHidden(track.id) },
                            onDelete = { state.deleteTrack(track.id) }
                        )
                    }
                }
            }

            val scroll = rememberScrollState()
            val dpPerSec = state.dpPerSec
            val contentWidth = ((state.totalMs / 1000f) * dpPerSec).dp
            val locked = state.playheadLocked
            val density = LocalDensity.current.density
            var viewportPx by remember { mutableIntStateOf(0) }
            val halfDp = (viewportPx / 2f / density).dp
            var synced by remember { mutableStateOf(false) }
            val progPx = remember { intArrayOf(-1) }

            LaunchedEffect(locked, dpPerSec, viewportPx) {
                synced = false
                if (viewportPx > 0) {
                    withFrameNanos { }
                    withFrameNanos { }
                    val playheadPx = timeToPx(state.playheadMs, dpPerSec, density)
                    if (locked) {
                        val t = playheadPx.coerceIn(0, scroll.maxValue)
                        progPx[0] = t
                        scroll.scrollTo(t)
                    } else {
                        val t = (playheadPx - viewportPx / 2).coerceIn(0, scroll.maxValue)
                        progPx[0] = t
                        scroll.scrollTo(t)
                    }
                    synced = true
                }
            }

            LaunchedEffect(locked, dpPerSec) {
                if (!locked) return@LaunchedEffect
                val msPerPx = 1000f / (dpPerSec * density)
                snapshotFlow { scroll.value }.collect { px ->
                    if (synced && px != progPx[0]) {
                        val ms = (px * msPerPx).toLong()
                        if (abs(ms - state.playheadMs) > msPerPx) state.seek(ms)
                    }
                }
            }

            LaunchedEffect(locked, dpPerSec, viewportPx) {
                if (viewportPx <= 0) return@LaunchedEffect
                snapshotFlow { state.playheadMs to state.isPlaying }.collect { (ms, playing) ->
                    if (!synced) return@collect
                    val playheadPx = timeToPx(ms, dpPerSec, density).toFloat()
                    if (locked) {
                        if (!scroll.isScrollInProgress) {
                            val target = playheadPx.coerceIn(0f, scroll.maxValue.toFloat())
                            if (abs(target - scroll.value) > 1.5f) {
                                val t = target.roundToInt()
                                progPx[0] = t
                                scroll.scrollTo(t)
                            }
                        }
                    } else if (playing && !scroll.isScrollInProgress) {
                        val current = scroll.value.toFloat()
                        val viewport = viewportPx.toFloat()
                        val relative = playheadPx - current
                        when {
                            relative > viewport * 0.75f -> {
                                val t = (playheadPx - viewport * 0.25f)
                                    .coerceIn(0f, scroll.maxValue.toFloat()).roundToInt()
                                progPx[0] = t
                                scroll.scrollTo(t)
                            }
                            relative < viewport * 0.10f -> {
                                val t = (playheadPx - viewport * 0.10f)
                                    .coerceIn(0f, scroll.maxValue.toFloat()).roundToInt()
                                progPx[0] = t
                                scroll.scrollTo(t)
                            }
                        }
                    }
                }
            }

            LaunchedEffect(state.jumpTick) {
                if (state.jumpTick > 0 && !locked) {
                    val target = timeToPx(state.playheadMs, dpPerSec, density) - (viewportPx / 2)
                    scroll.animateScrollTo(target.coerceAtLeast(0))
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .onSizeChanged { viewportPx = it.width }
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                            do {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                if (event.changes.size >= 2) {
                                    val zoomChange = event.calculateZoom()
                                    if (zoomChange != 1f) {
                                        state.changeZoom(state.zoom * zoomChange)
                                        event.changes.forEach { it.consume() }
                                    }
                                }
                            } while (event.changes.any { it.pressed })
                        }
                    }
                    .background(TrackBg)
                    .pointerInput(Unit) {
                        detectTapGestures(onTap = { state.clearSelection() })
                    }
            ) {
                Box(modifier = Modifier.fillMaxSize().horizontalScroll(scroll)) {
                    Row(modifier = Modifier.fillMaxHeight()) {
                        if (locked) Spacer(Modifier.width(halfDp))
                        Column(modifier = Modifier.width(contentWidth).fillMaxHeight()) {
                            Ruler(state, contentWidth)

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .verticalScroll(verticalTrackScroll)
                            ) {
                                state.tracks.forEach { track ->
                                    TrackRow(trackRowHeight(track)) {
                                        state.gapsOf(track.id).forEach { gap ->
                                            GapBlock(state, gap, trackRowHeight(track))
                                        }
                                        state.clips
                                            .filter { it.trackId == track.id }
                                            .sortedBy { it.id == state.selectedId }
                                            .forEach { clip ->
                                                key(clip.id) {
                                                    val hasAudioLane = clip.uri != null && clip.textOverlay == null &&
                                                            (track.category != TrackCategory.OVERLAY || clip.isVideoOverlay)
                                                    TimelineClip(
                                                        state = state,
                                                        clip = clip,
                                                        trackColor = track.color,
                                                        showWave = hasAudioLane,
                                                        muted = track.isMuted,
                                                        editable = !track.isLocked,
                                                        hidden = track.isHidden,
                                                        rowHeight = trackRowHeight(track)
                                                    )
                                                }
                                            }
                                        TransitionButtons(state, track)
                                    }
                                }
                            }
                        }
                        if (locked) Spacer(Modifier.width(halfDp))
                    }
                    state.snapGuideMs?.let { guideMs ->
                        Box(
                            modifier = Modifier
                                .offset(x = ((guideMs / 1000f) * dpPerSec).dp + (if (locked) halfDp else 0.dp))
                                .width(1.5.dp)
                                .fillMaxHeight()
                                .background(Color(0xFFFFD54F))
                        )
                    }
                    if (!locked) Playhead(state)
                }
                if (locked) {
                    val haptic = LocalHapticFeedback.current
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .width(24.dp)
                            .fillMaxHeight()
                            .pointerInput(state.dpPerSec) {
                                detectDragGestures(
                                    onDragStart = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val deltaMs = (dragAmount.x / density / state.dpPerSec * 1000).toLong()
                                        state.seek((state.playheadMs + deltaMs).coerceIn(0L, state.totalMs))
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .fillMaxHeight()
                                .background(Accent)
                        )
                    }
                }
            }
        }
    }
}

// ───────────────────────── Toolbar ─────────────────────────
internal const val TB_ADD_LAYER = "add_layer"
internal const val TB_TRIM_L = "trim_l"
internal const val TB_TRIM_R = "trim_r"
internal const val TB_SPLIT = "split"
internal const val TB_DELETE = "delete"
internal const val TB_ROT_L = "rotate_left"
internal const val TB_ROT_R = "rotate_right"
internal const val TB_RIPPLE = "ripple"
internal const val TB_LOCK = "lock"
internal const val TB_PROJECT = "project"

internal val TOOLBAR_DEFAULT_ORDER = listOf(
    TB_ADD_LAYER, TB_TRIM_L, TB_TRIM_R, TB_SPLIT, TB_DELETE,
    TB_ROT_L, TB_ROT_R, TB_RIPPLE, TB_LOCK, TB_PROJECT
)

internal object ToolbarLayoutStore {
    private const val PREFS = "mastercut_ui"
    private const val KEY = "toolbar_order_v1"

    fun merge(saved: List<String>, defaults: List<String>): List<String> {
        val result = saved.filter { it in defaults }.distinct().toMutableList()
        defaults.forEachIndexed { i, id ->
            if (id !in result) {
                val prev = defaults.subList(0, i).lastOrNull { it in result }
                val at = if (prev == null) 0 else result.indexOf(prev) + 1
                result.add(at, id)
            }
        }
        return result
    }

    fun load(context: Context): List<String> {
        return try {
            val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
                ?: return TOOLBAR_DEFAULT_ORDER
            val arr = JSONArray(raw)
            val saved = List(arr.length()) { arr.getString(it) }
            merge(saved, TOOLBAR_DEFAULT_ORDER)
        } catch (e: Exception) {
            e.printStackTrace()
            TOOLBAR_DEFAULT_ORDER
        }
    }

    fun save(context: Context, order: List<String>) {
        try {
            val arr = JSONArray()
            order.forEach { arr.put(it) }
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY, arr.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun reset(context: Context) {
        try {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(KEY).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

internal class ToolbarDragState {
    var draggingId by mutableStateOf<String?>(null)
    var dragDx by mutableFloatStateOf(0f)
    var lastMoveDir = 0
    var lastEndMs = 0L
    val widths = HashMap<String, Int>()

    fun clickBlocked(): Boolean =
        draggingId != null || System.currentTimeMillis() - lastEndMs < 350L
}

@Composable
internal fun ToolbarDragSlot(
    id: String,
    drag: ToolbarDragState,
    onDragStart: () -> Unit,
    onDragBy: (Float) -> Unit,
    onDragEnd: () -> Unit,
    content: @Composable () -> Unit
) {
    val isDragging = drag.draggingId == id
    val haptic = LocalHapticFeedback.current
    val startNow by rememberUpdatedState(onDragStart)
    val byNow by rememberUpdatedState(onDragBy)
    val endNow by rememberUpdatedState(onDragEnd)

    Box(
        modifier = Modifier
            .onSizeChanged { drag.widths[id] = it.width }
            .zIndex(if (isDragging) 10f else 0f)
            .graphicsLayer {
                if (drag.draggingId == id) {
                    translationX = drag.dragDx
                    scaleX = 1.12f
                    scaleY = 1.12f
                    alpha = 0.92f
                }
            }
            .pointerInput(id) {
                detectDragGesturesAfterLongPress(
                    onDragStart = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        startNow()
                    },
                    onDragEnd = { endNow() },
                    onDragCancel = { endNow() },
                    onDrag = { change, amount ->
                        change.consume()
                        byNow(amount.x)
                    }
                )
            }
    ) {
        content()
    }
}

@Composable
internal fun TimelineToolbar(state: EditorState) {
    val context = LocalContext.current
    val density = LocalDensity.current
    var showLayerMenu by remember { mutableStateOf(false) }
    val scroll = rememberScrollState()
    val drag = remember { ToolbarDragState() }
    var viewportPx by remember { mutableIntStateOf(0) }
    val spacingPx = with(density) { 4.dp.toPx() }

    val sel = state.selectedClip
    val selCategory = state.tracks.firstOrNull { it.id == sel?.trackId }?.category
    val showRotate = sel != null && selCategory != null && selCategory != TrackCategory.AUDIO
    val showRotateNow by rememberUpdatedState(showRotate)

    fun isVisible(id: String): Boolean =
        (id != TB_ROT_L && id != TB_ROT_R) || showRotateNow

    fun tap(action: () -> Unit) {
        if (!drag.clickBlocked()) action()
    }

    fun processSwaps() {
        val id = drag.draggingId ?: return
        var guard = 0
        while (guard++ < 20) {
            val vis = state.toolbarOrder.filter { isVisible(it) }
            val idx = vis.indexOf(id)
            if (idx < 0) return
            if (idx == 0 && drag.dragDx < 0f) drag.dragDx = 0f
            if (idx == vis.lastIndex && drag.dragDx > 0f) drag.dragDx = 0f
            if (drag.dragDx > 0f && idx < vis.lastIndex) {
                val nb = vis[idx + 1]
                val w = (drag.widths[nb] ?: 0) + spacingPx
                if (drag.dragDx > w / 2f) {
                    state.moveToolbarItem(id, nb)
                    drag.dragDx -= w
                } else return
            } else if (drag.dragDx < 0f && idx > 0) {
                val nb = vis[idx - 1]
                val w = (drag.widths[nb] ?: 0) + spacingPx
                if (drag.dragDx < -w / 2f) {
                    state.moveToolbarItem(id, nb)
                    drag.dragDx += w
                } else return
            } else return
        }
    }

    LaunchedEffect(drag.draggingId) {
        val id = drag.draggingId ?: return@LaunchedEffect
        val edge = with(density) { 28.dp.toPx() }
        val step = with(density) { 6.dp.toPx() }
        while (drag.draggingId == id) {
            val vis = state.toolbarOrder.filter { isVisible(it) }
            val idx = vis.indexOf(id)
            if (idx >= 0 && viewportPx > 0 && drag.lastMoveDir != 0) {
                var left = 0f
                for (i in 0 until idx) left += (drag.widths[vis[i]] ?: 0) + spacingPx
                val w = (drag.widths[id] ?: 0).toFloat()
                val visLeft = left + drag.dragDx - scroll.value
                val visRight = visLeft + w
                val delta = when {
                    drag.lastMoveDir > 0 && visRight > viewportPx - edge && scroll.value < scroll.maxValue -> step
                    drag.lastMoveDir < 0 && visLeft < edge && scroll.value > 0 -> -step
                    else -> 0f
                }
                if (delta != 0f) {
                    val before = scroll.value
                    scroll.scrollTo((before + delta).roundToInt().coerceIn(0, scroll.maxValue))
                    val moved = scroll.value - before
                    if (moved != 0) {
                        drag.dragDx += moved
                        processSwaps()
                    }
                }
            }
            withFrameNanos { }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(ToolbarHeight)
            .background(BarDark)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .onSizeChanged { viewportPx = it.width }
                .horizontalScroll(scroll),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            state.toolbarOrder.forEach { id ->
                if (!isVisible(id)) return@forEach
                key(id) {
                    ToolbarDragSlot(
                        id = id,
                        drag = drag,
                        onDragStart = {
                            showLayerMenu = false
                            drag.draggingId = id
                            drag.dragDx = 0f
                            drag.lastMoveDir = 0
                            state.status = "Move the button, then release"
                        },
                        onDragBy = { dx ->
                            drag.dragDx += dx
                            if (dx > 0f) drag.lastMoveDir = 1 else if (dx < 0f) drag.lastMoveDir = -1
                            processSwaps()
                        },
                        onDragEnd = {
                            if (drag.draggingId != null) {
                                drag.lastEndMs = System.currentTimeMillis()
                                drag.draggingId = null
                                drag.dragDx = 0f
                                drag.lastMoveDir = 0
                                ToolbarLayoutStore.save(context, state.toolbarOrder)
                                state.status = "Toolbar layout saved"
                            }
                        }
                    ) {
                        when (id) {
                            TB_ADD_LAYER -> Box {
                                ToolBtn("+ Add Layer", active = showLayerMenu) { tap { showLayerMenu = !showLayerMenu } }
                                DropdownMenu(
                                    expanded = showLayerMenu,
                                    onDismissRequest = { showLayerMenu = false },
                                    modifier = Modifier.background(Color(0xFF2B2B2B))
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Video Layer", color = Color.White, fontSize = 13.sp) },
                                        onClick = { state.addVideoTrack(); showLayerMenu = false }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Overlay Layer", color = Color.White, fontSize = 13.sp) },
                                        onClick = { state.addOverlayTrack(); showLayerMenu = false }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Audio Layer", color = Color.White, fontSize = 13.sp) },
                                        onClick = { state.addAudioTrack(); showLayerMenu = false }
                                    )
                                }
                            }
                            TB_TRIM_L -> ToolBtn("Trim L") { tap { state.trimLeft() } }
                            TB_TRIM_R -> ToolBtn("Trim R") { tap { state.trimRight() } }
                            TB_SPLIT -> ToolBtn("Split") { tap { state.split() } }
                            TB_DELETE -> ToolBtn("Delete") { tap { state.deleteSelected() } }
                            TB_ROT_L -> ToolBtn("⟲ -90°") { tap { state.rotateSelectedClip(-90f) } }
                            TB_ROT_R -> ToolBtn("⟳ +90°") { tap { state.rotateSelectedClip(90f) } }
                            TB_RIPPLE -> ToolBtn("Ripple", active = state.rippleOn) { tap { state.toggleRipple() } }
                            TB_LOCK -> ToolBtn("Lock", active = state.playheadLocked) { tap { state.togglePlayheadLock() } }
                            TB_PROJECT -> ToolBtn("Project") { tap { state.panel = "Project" } }
                        }
                    }
                }
            }
        }
        if (state.timelineFullscreen) {
            ToolBtn("Exit full screen") { state.timelineFullscreen = false }
        }
    }
}

@Composable
internal fun ToolBtn(text: String, active: Boolean = false, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .heightIn(min = 22.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (active) Accent else Color(0xFF2B2B2B))
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 11.sp, color = Color.White)
    }
}

@Composable
internal fun PlayButton(isPlaying: Boolean, buttonSize: Dp = 30.dp, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(buttonSize)
            .clip(CircleShape)
            .background(if (isPlaying) Color(0xFFE84118) else Accent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(buttonSize * 0.45f)) {
            if (isPlaying) {
                val w = size.width / 3f
                drawRect(Color.White, topLeft = Offset(0f, 0f), size = Size(w, size.height))
                drawRect(Color.White, topLeft = Offset(w * 2, 0f), size = Size(w, size.height))
            } else {
                val p = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(size.width, size.height / 2f)
                    lineTo(0f, size.height)
                    close()
                }
                drawPath(p, Color.White)
            }
        }
    }
}

@Composable
internal fun EdgeButton(forward: Boolean, buttonSize: Dp = 30.dp, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(buttonSize)
            .clip(CircleShape)
            .background(Color(0xFF2B2B2B))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(buttonSize * 0.4f)) {
            val w = size.width
            val h = size.height
            val barW = w * 0.18f
            val tri = Path().apply {
                if (forward) {
                    moveTo(0f, 0f); lineTo(w * 0.78f, h / 2f); lineTo(0f, h)
                } else {
                    moveTo(w, 0f); lineTo(w * 0.22f, h / 2f); lineTo(w, h)
                }
                close()
            }
            drawPath(tri, Color.White)
            if (forward) {
                drawRect(Color.White, topLeft = Offset(w - barW, 0f), size = Size(barW, h))
            } else {
                drawRect(Color.White, topLeft = Offset(0f, 0f), size = Size(barW, h))
            }
        }
    }
}

@Composable
internal fun TrackHeader(
    track: TrackInfo,
    extraHeight: Dp = 0.dp,
    isActive: Boolean,
    selected: Boolean,
    isDeletable: Boolean,
    onClick: () -> Unit,
    onToggleNav: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleLock: () -> Unit,
    onToggleHide: () -> Unit,
    onDelete: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(TrackHeight + extraHeight)
            .background(if (isActive) track.color.copy(alpha = 0.28f) else Color.Transparent)
            .border(
                width = if (isActive) 1.dp else 0.5.dp,
                color = if (isActive) track.color else Color(0xFF222222)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (track.isMuted) Color(0xFFE84118) else Color(0xFF333333))
                        .clickable(onClick = onToggleMute),
                    contentAlignment = Alignment.Center
                ) {
                    Text("M", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (track.isLocked) Color(0xFFB7791F) else Color(0xFF333333))
                        .clickable(onClick = onToggleLock),
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (track.isLocked) "L" else "U", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (track.isHidden) Color(0xFF7B3FBF) else Color(0xFF333333))
                        .clickable(onClick = onToggleHide),
                    contentAlignment = Alignment.Center
                ) {
                    EyeIcon(open = !track.isHidden, modifier = Modifier.size(11.dp))
                }

                Text(
                    text = if (selected) "●" else "○",
                    fontSize = 10.sp,
                    color = track.color,
                    modifier = Modifier.clickable(onClick = onToggleNav)
                )

                Text(
                    text = track.label,
                    fontSize = 9.sp,
                    fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Normal,
                    color = if (isActive) Color.White else Color(0xFF888888),
                    maxLines = 1
                )
            }

            if (isDeletable) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(Color(0x33FFFFFF))
                        .clickable(onClick = onDelete),
                    contentAlignment = Alignment.Center
                ) {
                    Text("✕", fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
internal fun TrackRow(rowHeight: Dp = TrackHeight, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(rowHeight)
            .border(0.5.dp, Color(0xFF222222)),
        contentAlignment = Alignment.CenterStart,
        content = content
    )
}

@Composable
internal fun Ruler(state: EditorState, width: Dp) {
    val dpPerSec = state.dpPerSec
    val density = LocalDensity.current.density
    val totalSec = (state.totalMs / 1000f).toInt().coerceAtLeast(1)
    val majorStep = when {
        dpPerSec >= 90f -> 1
        dpPerSec >= 45f -> 2
        dpPerSec >= 22f -> 5
        dpPerSec >= 10f -> 10
        else -> 30
    }
    val minorStep = when {
        majorStep == 1 -> 0.25f
        majorStep == 2 -> 0.5f
        majorStep == 5 -> 1f
        majorStep == 10 -> 2f
        else -> 5f
    }
    Box(
        modifier = Modifier
            .width(width)
            .height(RulerHeight)
            .background(Color(0xFF191D26))
            .pointerInput(dpPerSec, state.playheadLocked) {
                if (state.playheadLocked) return@pointerInput
                detectTapGestures { pos ->
                    state.seek((pos.x / density / dpPerSec * 1000).toLong())
                }
            }
            .pointerInput(dpPerSec, state.playheadLocked) {
                if (state.playheadLocked) return@pointerInput
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    state.seek((change.position.x / density / dpPerSec * 1000).toLong())
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            var t = 0f
            while (t <= totalSec) {
                val x = t * dpPerSec.dp.toPx()
                val isMajor = (t % majorStep.toFloat()) < 0.001f
                val tickHeight = if (isMajor) size.height * 0.72f else size.height * 0.32f
                drawLine(
                    color = if (isMajor) Color(0xFF9AA4B2) else Color(0xFF596273),
                    start = Offset(x, size.height),
                    end = Offset(x, size.height - tickHeight),
                    strokeWidth = if (isMajor) 1.2.dp.toPx() else 0.7.dp.toPx()
                )
                t += minorStep
            }
        }
        for (sec in 0..totalSec step majorStep) {
            Text(
                text = String.format(Locale.getDefault(), "%02d:%02d", sec / 60, sec % 60),
                color = Color(0xFFD0D6E0),
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                modifier = Modifier
                    .offset(x = (sec * dpPerSec).dp + 3.dp, y = 0.dp)
                    .align(Alignment.TopStart)
            )
        }
    }
}

// ───────────────────────── Timeline Clip (gap-free + professional waveform) ─────────────────────────
@Composable
internal fun TimelineClip(
    state: EditorState,
    clip: Clip,
    trackColor: Color,
    showWave: Boolean,
    muted: Boolean,
    editable: Boolean = true,
    hidden: Boolean = false,
    rowHeight: Dp = TrackHeight
) {
    val dpPerSec = state.dpPerSec
    val density = LocalDensity.current.density
    val selected = state.selectedId == clip.id
    val haptic = LocalHapticFeedback.current
    var isDragging by remember(clip.id) { mutableStateOf(false) }
    var dragRawMs by remember(clip.id) { mutableFloatStateOf(0f) }

    val startPx = timeToPx(clip.startMs, dpPerSec, density)
    val endPx = timeToPx(clip.endMs, dpPerSec, density)
    val widthPx = (endPx - startPx).coerceAtLeast(1)

    val clipH by animateDpAsState(if (selected) rowHeight - 2.dp else rowHeight - 6.dp, label = "clipH")
    val handleW = 20.dp
    val latestClip by rememberUpdatedState(clip)

    Box(
        modifier = Modifier
            .graphicsLayer {
                val shownXPx = if (isDragging) {
                    timeToPxF(dragRawMs.coerceAtLeast(0f).toLong(), dpPerSec, density)
                } else {
                    startPx.toFloat()
                }
                translationX = shownXPx
            }
            .zIndex(if (selected) 2f else 0f)
            .then(if (hidden) Modifier.alpha(0.35f) else Modifier)
            .width(with(LocalDensity.current) { widthPx.toDp() })
            .height(clipH)
            .shadow(if (selected) 10.dp else 0.dp, RoundedCornerShape(4.dp))
            .clip(RoundedCornerShape(4.dp))
            .background(
                if (clip.missing) Color(0xFF555555)
                else trackColor.copy(alpha = if (selected) 1f else 0.78f)
            )
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (clip.missing) Color(0xFFFFC312)
                else if (selected) Color.White else Color.White.copy(alpha = 0.3f),
                shape = RoundedCornerShape(4.dp)
            )
            .clickable(enabled = editable) {
                state.selectClip(clip.id)
            }
            .drawWithContent {
                drawContent()
                if (clip.keyframes.isNotEmpty()) {
                    val total = clip.durationMs.toFloat().coerceAtLeast(1f)
                    val r = 4.dp.toPx()
                    val y = size.height - 8.dp.toPx()
                    clip.keyframes.forEach { k ->
                        if (k.timeMs in 0L..clip.durationMs) {
                            val x = k.timeMs / total * size.width
                            val p = Path().apply {
                                moveTo(x, y - r)
                                lineTo(x + r, y)
                                lineTo(x, y + r)
                                lineTo(x - r, y)
                                close()
                            }
                            drawPath(p, Color(0xFFFFD54F))
                            drawPath(p, Color(0xFF222222), style = DrawStroke(1.dp.toPx()))
                        }
                    }
                }
            }
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(horizontal = if (selected) handleW else 0.dp)
                .pointerInput(clip.id, dpPerSec, editable) {
                    if (!editable) return@pointerInput
                    var rawStart = 0L
                    var dragY = 0f
                    var sourceTrackIndex = -1
                    var changed = false
                    detectDragGesturesAfterLongPress(
                        onDragStart = {
                            rawStart = latestClip.startMs
                            dragRawMs = rawStart.toFloat()
                            dragY = 0f
                            sourceTrackIndex = state.tracks.indexOfFirst { it.id == latestClip.trackId }
                            changed = false
                            state.selectClip(clip.id)
                            state.beginClipMove(clip.id)
                            isDragging = true
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        },
                        onDragEnd = {
                            isDragging = false
                            state.finishClipMove()
                            state.clearSnapGuide()
                        },
                        onDragCancel = {
                            isDragging = false
                            state.finishClipMove()
                            state.clearSnapGuide()
                        },
                        onDrag = { change, drag ->
                            change.consume()
                            if (!changed) {
                                state.beginChange()
                                changed = true
                            }
                            dragRawMs += drag.x / density / dpPerSec * 1000f
                            rawStart = dragRawMs.toLong()
                            dragY += drag.y
                            val snapMs = (SNAP_DP / dpPerSec * 1000).toLong()
                            val rowHeightPx = rowHeight.toPx().coerceAtLeast(1f)
                            val targetIndex = (sourceTrackIndex + (dragY / rowHeightPx).roundToInt())
                                .coerceIn(0, state.tracks.lastIndex.coerceAtLeast(0))
                            val sourceCategory = state.tracks.firstOrNull { it.id == latestClip.trackId }?.category
                            val targetTrack = state.tracks.getOrNull(targetIndex)
                            val targetTrackId = targetTrack?.takeIf {
                                it.category == sourceCategory && !it.isLocked
                            }?.id ?: latestClip.trackId
                            state.moveClip(clip.id, rawStart, snapMs, targetTrackId)
                        }
                    )
                }
        )

        // ── Waveform (cached) ──
        if (showWave) {
            val peaks = rememberWaveform(clip.uri)
            if (peaks != null && peaks.isNotEmpty()) {
                val volLocal = if (muted) 1f else clip.volume.coerceAtLeast(0f)
                val alphaLocal = if (muted) 0.35f else 1f
                val inMsLocal = clip.inMs
                val spanLocal = clip.sourceSpanMs
                var waveSize by remember { mutableStateOf(IntSize.Zero) }

                val waveData = remember(peaks, volLocal, alphaLocal, inMsLocal, spanLocal, trackColor, waveSize) {
                    if (waveSize.width <= 0 || waveSize.height <= 0) null
                    else {
                        val w = waveSize.width.toFloat()
                        val h = waveSize.height.toFloat()
                        val firstPeak = inMsLocal / 1000f * PEAKS_PER_SEC
                        val peaksPerPx = (spanLocal / 1000f * PEAKS_PER_SEC) / w
                        val cy = h / 2f
                        val maxH = h * 0.44f
                        val n = w.toInt().coerceAtLeast(1)
                        val levels = FloatArray(n) { i ->
                            val x = i.toFloat()
                            val i0 = (firstPeak + x * peaksPerPx).toInt().coerceIn(0, peaks.size - 1)
                            val i1 = (firstPeak + (x + 1f) * peaksPerPx).toInt().coerceIn(i0, peaks.size - 1)
                            var m = 0f
                            for (j in i0..i1) if (peaks[j] > m) m = peaks[j]
                            (Math.pow(m.toDouble(), 0.55).toFloat() * volLocal).coerceIn(0f, 1f)
                        }
                        val outerPath = Path().apply {
                            moveTo(0f, cy)
                            for (i in 0 until n) lineTo(i.toFloat(), cy - levels[i] * maxH)
                            for (i in n - 1 downTo 0) lineTo(i.toFloat(), cy + levels[i] * maxH)
                            close()
                        }
                        val corePath = Path().apply {
                            moveTo(0f, cy)
                            for (i in 0 until n) lineTo(i.toFloat(), cy - levels[i] * maxH * 0.42f)
                            for (i in n - 1 downTo 0) lineTo(i.toFloat(), cy + levels[i] * maxH * 0.42f)
                            close()
                        }
                        val outerBrush = Brush.verticalGradient(
                            0f to trackColor.copy(alpha = 0.30f * alphaLocal),
                            0.5f to trackColor.copy(alpha = 0.72f * alphaLocal),
                            1f to trackColor.copy(alpha = 0.30f * alphaLocal)
                        )
                        val coreBrush = Brush.verticalGradient(
                            0f to Color.White.copy(alpha = 0.55f * alphaLocal),
                            0.5f to Color.White.copy(alpha = 0.95f * alphaLocal),
                            1f to Color.White.copy(alpha = 0.55f * alphaLocal)
                        )
                        WaveformRenderData(outerPath, outerBrush, corePath, coreBrush)
                    }
                }
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .onSizeChanged { waveSize = it }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        waveData?.let {
                            drawPath(it.outerPath, it.outerBrush)
                            drawPath(it.corePath, it.coreBrush)
                        }
                    }
                }
            }
        }

        // ── Silence markers (red translucent stripes) ──
        val silenceList = state.silenceMarkers[clip.id]
        if (silenceList != null && silenceList.isNotEmpty()) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val dur = clip.durationMs.toFloat().coerceAtLeast(1f)
                silenceList.forEach { m ->
                    val x1 = (m.localStartMs / dur) * w
                    val x2 = (m.localEndMs / dur) * w
                    if (x2 > x1) {
                        drawRect(
                            color = Color(0x66FF3B30),
                            topLeft = Offset(x1, 0f),
                            size = Size(x2 - x1, h)
                        )
                    }
                }
            }
        }

        // Fade / transition markers
        val isAudioClip = state.tracks.firstOrNull { it.id == clip.trackId }?.category == TrackCategory.AUDIO
        val inMsShown = if (isAudioClip) clip.fadeInMs else if (clip.transIn != TransitionType.NONE) clip.transInMs else 0L
        val outMsShown = if (isAudioClip) clip.fadeOutMs else if (clip.transOut != TransitionType.NONE) clip.transOutMs else 0L
        val inIcon = if (isAudioClip) "🔉" else clip.transIn.icon
        val outIcon = if (isAudioClip) "🔉" else clip.transOut.icon

        if (inMsShown > 0L) {
            val mw = ((minOf(inMsShown, clip.durationMs / 2) / 1000f) * dpPerSec).dp.coerceAtLeast(26.dp)
            val sel = state.selectedTransition == (clip.id to true)
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(mw)
                    .fillMaxHeight()
                    .background(Color(0xFF2ED573).copy(alpha = if (sel) 0.8f else 0.38f))
                    .border(if (sel) 2.dp else 0.5.dp, Color(0xFF2ED573))
                    .clickable { state.selectTransition(clip.id, true) },
                contentAlignment = Alignment.Center
            ) {
                Text(inIcon, fontSize = 9.sp, maxLines = 1)
            }
        }
        if (outMsShown > 0L) {
            val mw = ((minOf(outMsShown, clip.durationMs / 2) / 1000f) * dpPerSec).dp.coerceAtLeast(26.dp)
            val sel = state.selectedTransition == (clip.id to false)
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(mw)
                    .fillMaxHeight()
                    .background(Color(0xFF2ED573).copy(alpha = if (sel) 0.8f else 0.38f))
                    .border(if (sel) 2.dp else 0.5.dp, Color(0xFF2ED573))
                    .clickable { state.selectTransition(clip.id, false) },
                contentAlignment = Alignment.Center
            ) {
                Text(outIcon, fontSize = 9.sp, maxLines = 1)
            }
        }

        Text(
            (if (clip.missing) "⚠ " else "") +
                    (if (clip.speed != 1f) "${clip.name} · ${speedLabel(clip.speed)}" else clip.name),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(horizontal = if (selected) 22.dp else 6.dp)
        )

        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(handleW)
                    .fillMaxHeight()
                    .background(Color(0xFF202020))
                    .border(1.5.dp, Color.White, RoundedCornerShape(2.dp))
                    .pointerInput(clip.id, dpPerSec) {
                        var rawStart = 0L
                        detectHorizontalDragGestures(
                            onDragStart = { rawStart = latestClip.startMs; state.beginChange() },
                            onDragEnd = { state.clearSnapGuide() },
                            onDragCancel = { state.clearSnapGuide() },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                rawStart += (dragAmount / density / dpPerSec * 1000).toLong()
                                val snapMs = (SNAP_DP / dpPerSec * 1000).toLong()
                                rawStart = state.resizeClipStart(clip.id, rawStart, snapMs)
                            }
                        )
                    }
            )

            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(handleW)
                    .fillMaxHeight()
                    .background(Color(0xFF202020))
                    .border(1.5.dp, Color.White, RoundedCornerShape(2.dp))
                    .pointerInput(clip.id, dpPerSec) {
                        var rawEnd = 0L
                        detectHorizontalDragGestures(
                            onDragStart = { rawEnd = latestClip.endMs; state.beginChange() },
                            onDragEnd = { state.clearSnapGuide() },
                            onDragCancel = { state.clearSnapGuide() },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                rawEnd += (dragAmount / density / dpPerSec * 1000).toLong()
                                val snapMs = (SNAP_DP / dpPerSec * 1000).toLong()
                                rawEnd = state.resizeClipEnd(clip.id, rawEnd, snapMs)
                            }
                        )
                    }
            )
        }
    }
}

@Composable
internal fun TransitionButtons(state: EditorState, track: TrackInfo) {
    if (track.category == TrackCategory.AUDIO || track.isLocked) return
    state.junctionsOf(track.id).forEach { (a, b) ->
        JoinButton(state, a, b)
    }
    val selected = state.selectedClip
    if (selected != null && selected.trackId == track.id && state.canHaveTransition(selected)) {
        if (state.prevAdjacent(selected) == null) EdgeTransButton(state, selected, true)
        if (state.nextAdjacent(selected) == null) EdgeTransButton(state, selected, false)
    }
}

@Composable
internal fun EdgeTransButton(state: EditorState, clip: Clip, atStart: Boolean) {
    val dpPerSec = state.dpPerSec
    val d = LocalDensity.current
    val basePx = with(d) {
        if (atStart) {
            timeToPx(clip.startMs, dpPerSec, density) - 17.dp.roundToPx()
        } else {
            timeToPx(clip.endMs, dpPerSec, density) + 3.dp.roundToPx()
        }
    }
    Box(
        modifier = Modifier
            .offset { IntOffset(basePx.coerceAtLeast(0), 0) }
            .zIndex(3f)
            .size(14.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(Color(0xFFE0E6EF))
            .border(1.dp, Color(0xFF657080), RoundedCornerShape(3.dp))
            .clickable { state.openEdgeTransition(clip.id, atStart) },
        contentAlignment = Alignment.Center
    ) {
        Text("+", fontSize = 12.sp, lineHeight = 12.sp, color = Color(0xFF151922), fontWeight = FontWeight.Bold)
    }
}

@Composable
internal fun JoinButton(state: EditorState, a: Clip, b: Clip) {
    val dpPerSec = state.dpPerSec
    val d = LocalDensity.current
    val midpointPx = with(d) {
        timeToPx((a.endMs + b.startMs) / 2, dpPerSec, density) - 7.dp.roundToPx()
    }
    val has = a.transOut != TransitionType.NONE || b.transIn != TransitionType.NONE
    Box(
        modifier = Modifier
            .offset { IntOffset(midpointPx, 0) }
            .zIndex(3f)
            .size(14.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(if (has) Color(0xFF2ED573) else Color(0xFFE0E6EF))
            .border(1.dp, Color(0xFF657080), RoundedCornerShape(3.dp))
            .clickable { state.openJoinTransition(b.id) },
        contentAlignment = Alignment.Center
    ) {
        Text(
            if (has) "✦" else "+",
            fontSize = 11.sp,
            lineHeight = 11.sp,
            color = Color(0xFF151922),
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
internal fun GapBlock(state: EditorState, gap: Gap, rowHeight: Dp = TrackHeight) {
    val dpPerSec = state.dpPerSec
    val density = LocalDensity.current.density
    val selected = state.selectedGap == gap
    val startPx = timeToPx(gap.startMs, dpPerSec, density)
    val endPx = timeToPx(gap.endMs, dpPerSec, density)
    val widthPx = (endPx - startPx).coerceAtLeast(1)
    Box(
        modifier = Modifier
            .offset { IntOffset(startPx, 0) }
            .width(with(LocalDensity.current) { widthPx.toDp() })
            .height(rowHeight - 6.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (selected) Color(0x66FFD32A) else Color(0x22FFFFFF))
            .border(
                1.dp,
                if (selected) Color(0xFFFFD32A) else Color(0x55FFFFFF),
                RoundedCornerShape(4.dp)
            )
            .clickable { state.selectGap(gap) },
        contentAlignment = Alignment.Center
    ) {
        if (widthPx > 30) {
            Text("gap", fontSize = 9.sp, color = Color(0xFFCCCCCC), maxLines = 1)
        }
    }
}

@Composable
internal fun Playhead(state: EditorState) {
    val density = LocalDensity.current.density
    val haptic = LocalHapticFeedback.current
    val touchDp = 24.dp
    val halfTouchPx = with(LocalDensity.current) { (touchDp / 2).toPx() }.roundToInt()

    Box(
        modifier = Modifier
            .offset {
                val linePx = timeToPx(state.playheadMs, state.dpPerSec, density)
                IntOffset(linePx - halfTouchPx, 0)
            }
            .width(touchDp)
            .fillMaxHeight()
            .pointerInput(state.dpPerSec) {
                detectDragGestures(
                    onDragStart = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val deltaMs = (dragAmount.x / density / state.dpPerSec * 1000).toLong()
                        state.seek((state.playheadMs + deltaMs).coerceIn(0L, state.totalMs))
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(2.dp)
                .fillMaxHeight()
                .background(Accent)
        )
    }
}

// ───────────────────────── Properties Panel ─────────────────────────
@Composable
internal fun PropertiesPanel(state: EditorState, modifier: Modifier) {
    val sel = state.selectedClip
    val isImage = sel != null && sel.uri != null && sel.textOverlay == null &&
            sel.sourceDurationMs == 0L && !sel.isVideoOverlay
    var showKenBurnsDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .padding(vertical = 4.dp)
            .background(Color(0xFF141414), RoundedCornerShape(8.dp))
            .border(1.dp, Stroke, RoundedCornerShape(8.dp))
            .padding(6.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("PROPERTIES", color = TextDim, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        HorizontalDivider(color = Stroke, thickness = 0.5.dp)

        if (sel != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (sel.locked) Color(0xFFB7791F) else Color(0xFF2B2B2B))
                    .clickable { state.toggleClipLock(sel.id) }
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (sel.locked) "🔒 Locked" else "🔓 Lock",
                    fontSize = 10.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            HorizontalDivider(color = Stroke, thickness = 0.5.dp)

            if (state.canTransform(sel)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (state.keepRatio) Color(0xFF2B6CB0) else Color(0xFF8E44AD))
                        .clickable {
                            state.keepRatio = !state.keepRatio
                            state.status = if (state.keepRatio) "Scale: keep ratio" else "Scale: free form"
                        }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (state.keepRatio) "🔗 Ratio" else "↔ Free", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
                HorizontalDivider(color = Stroke, thickness = 0.5.dp)
            }
            if (sel.regionFx != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF1E90FF))
                        .clickable { state.panel = FX_VIDEO_PANEL }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) { Text("⚙ Blur fx", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold) }
                HorizontalDivider(color = Stroke, thickness = 0.5.dp)
            }
            if (sel.isVideoOverlay) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF1E90FF))
                        .clickable { state.showOverlayProps = false }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) { Text("🔊 Audio", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold) }
                HorizontalDivider(color = Stroke, thickness = 0.5.dp)
            }
            if (sel.textOverlay != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF2B6CB0))
                        .clickable { state.textEditId = sel.id }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) { Text("✎ Edit text", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold) }
                HorizontalDivider(color = Stroke, thickness = 0.5.dp)
            }
            Text("Opacity", color = TextDim, fontSize = 8.sp)
            Text("${(sel.opacity * 100).toInt()}%", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier.size(28.dp).clip(CircleShape).background(Color(0xFF2B2B2B)).clickable {
                        state.beginChange()
                        state.updateClipOpacity(sel.id, -0.1f)
                    },
                    contentAlignment = Alignment.Center
                ) { Text("−", fontSize = 16.sp, color = Color.White) }

                Box(
                    modifier = Modifier.size(28.dp).clip(CircleShape).background(Color(0xFF2B2B2B)).clickable {
                        state.beginChange()
                        state.updateClipOpacity(sel.id, 0.1f)
                    },
                    contentAlignment = Alignment.Center
                ) { Text("+", fontSize = 16.sp, color = Color.White) }
            }

            HorizontalDivider(color = Stroke, thickness = 0.5.dp)

            Text("Rotate", color = TextDim, fontSize = 8.sp)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)).background(Color(0xFF2B2B2B)).clickable { state.rotateSelectedClip(-90f) }.padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) { Text("⟲ -90°", fontSize = 10.sp, color = Color.White) }

                Box(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)).background(Color(0xFF2B2B2B)).clickable { state.rotateSelectedClip(90f) }.padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) { Text("⟳ +90°", fontSize = 10.sp, color = Color.White) }
            }

            HorizontalDivider(color = Stroke, thickness = 0.5.dp)

            Text("Scale", color = TextDim, fontSize = 8.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier.size(28.dp).clip(CircleShape).background(Color(0xFF2B2B2B)).clickable {
                        state.beginChange()
                        state.updateClipTransform(sel.id, 0.9f, Offset.Zero)
                    },
                    contentAlignment = Alignment.Center
                ) { Text("−", fontSize = 16.sp, color = Color.White) }

                Box(
                    modifier = Modifier.size(28.dp).clip(CircleShape).background(Color(0xFF2B2B2B)).clickable {
                        state.beginChange()
                        state.updateClipTransform(sel.id, 1.1f, Offset.Zero)
                    },
                    contentAlignment = Alignment.Center
                ) { Text("+", fontSize = 16.sp, color = Color.White) }
            }

            if (isImage) {
                HorizontalDivider(color = Stroke, thickness = 0.5.dp)
                Text("SLIDE SHOW", color = TextDim, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                val kenBurnsActive = state.isKenBurnsApplied(sel.trackId)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (kenBurnsActive) Color(0xFF1E8449) else Color(0xFF2ED573))
                        .clickable { showKenBurnsDialog = true }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (kenBurnsActive) "🎬 Ken Burns ✓" else "🎬 Ken Burns",
                        fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1
                    )
                }
            }

            HorizontalDivider(color = Stroke, thickness = 0.5.dp)

            Box(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)).background(Color(0xFFFF4757)).clickable { state.resetClipTransform(sel.id) }.padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) { Text("Reset", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold) }

        } else {
            Text("Select a clip\nto edit\nproperties", color = Color(0xFF555555), fontSize = 10.sp, textAlign = TextAlign.Center)
        }
    }

    if (showKenBurnsDialog && sel != null) {
        KenBurnsDialog(state, sel.trackId) { showKenBurnsDialog = false }
    }
}


@Composable
internal fun KenBurnsDialog(
    state: EditorState,
    trackId: String,
    onDismiss: () -> Unit
) {
    var slideDurationMs by remember { mutableStateOf(3000L) }
    var zoomAmount by remember { mutableStateOf(1.15f) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "🎬 Ken Burns Slide Show",
                color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Slide duration: ${String.format(Locale.US, "%.1f", slideDurationMs / 1000f)}s",
                    color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold
                )
                Slider(
                    value = slideDurationMs / 1000f,
                    onValueChange = { slideDurationMs = (it * 1000).toLong() },
                    valueRange = 1f..10f,
                    colors = SliderDefaults.colors(
                        thumbColor = Accent,
                        activeTrackColor = Accent
                    )
                )

                Text(
                    "Zoom amount: ${String.format(Locale.US, "%.2f", zoomAmount)}x",
                    color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold
                )
                Slider(
                    value = zoomAmount,
                    onValueChange = { zoomAmount = it },
                    valueRange = 1.05f..1.30f,
                    colors = SliderDefaults.colors(
                        thumbColor = Accent,
                        activeTrackColor = Accent
                    )
                )

                Text(
                    "⚠ All image clips on this track will be resized to the same duration and positioned sequentially.",
                    color = TextDim, fontSize = 10.sp
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val r = state.applyKenBurnsToImages(trackId, slideDurationMs, zoomAmount)
                    state.status = r
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Accent)
            ) { Text("Apply") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextDim) }
        },
        containerColor = Color(0xFF1E1E1E)
    )
}

// ───────────────────────── Waveform render cache (top-level) ─────────────────────────
class WaveformRenderData(
    val outerPath: Path,
    val outerBrush: Brush,
    val corePath: Path,
    val coreBrush: Brush
)