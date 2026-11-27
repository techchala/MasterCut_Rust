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
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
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
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.gestures.detectDragGestures
import kotlin.math.hypot
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke as DrawStroke
import androidx.compose.ui.unit.em
import androidx.compose.ui.text.style.TextAlign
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
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.time.Duration.Companion.milliseconds
import androidx.media3.common.util.Size as MediaSize
// ───────────────────────── Silence detection ─────────────────────────
data class SilenceRange(val localStartMs: Long, val localEndMs: Long)


// ───────────────────────── State holder ─────────────────────────
@Stable
class EditorState {
    var projectId by mutableStateOf("")
    var selectedRatio by mutableStateOf(AspectRatio.RATIO_16_9)
    var projectName by mutableStateOf("New Project")

    var tracks by mutableStateOf(defaultTracks())
        private set

    var activeTrackId by mutableStateOf("V1")

    var clips by mutableStateOf(emptyList<Clip>())
        private set
    var playheadMs by mutableLongStateOf(0L)
    var isPlaying by mutableStateOf(false)
    var selectedId by mutableStateOf<Int?>(null)
    var selectedGap by mutableStateOf<Gap?>(null)
    // টাইমলাইনে নির্বাচিত ট্রান্সিশন/ফেড চিহ্ন: (ক্লিপ id, শুরুর দিকে কিনা)
    var selectedTransition by mutableStateOf<Pair<Int, Boolean>?>(null)
    // দুই ক্লিপের জয়েন্টের "+" বাটন থেকে খুললে পরের ক্লিপের id (FX বাটন থেকে খুললে null)
    var transitionJoinClipId by mutableStateOf<Int?>(null)
    // ক্লিপের শুরু/শেষের "+" থেকে খুললে কোন দিক (START / END)
    var transitionPresetTarget by mutableStateOf<TransTarget?>(null)
    var rippleOn by mutableStateOf(false)
    // Drag/trim করার সময় Snap হওয়া টাইম-পয়েন্টের দৃশ্যমান Guide Line
    var snapGuideMs by mutableStateOf<Long?>(null)
    var playheadLocked by mutableStateOf(false)
    var navTracks by mutableStateOf(setOf("V1", "O1", "A1"))
    var jumpTick by mutableIntStateOf(0)
    var zoom by mutableFloatStateOf(1f)
    var status by mutableStateOf("Ready")
    var timelineVisible by mutableStateOf(true)
    var timelineFullscreen by mutableStateOf(false)
    // টুলবার বাটনের ক্রম (ID-র তালিকা)। ToolbarLayoutStore থেকে লোড/সেভ হয়।
    var toolbarOrder by mutableStateOf(TOOLBAR_DEFAULT_ORDER)

    /** id বাটনটি targetId-র জায়গায় বসায় (মাঝের বাটনগুলো সরে যায়) */
    fun moveToolbarItem(id: String, targetId: String) {
        val list = toolbarOrder.toMutableList()
        val from = list.indexOf(id)
        val to = list.indexOf(targetId)
        if (from < 0 || to < 0 || from == to) return
        list.removeAt(from)
        list.add(to, id)
        toolbarOrder = list
    }

    fun resetToolbarOrder() {
        toolbarOrder = TOOLBAR_DEFAULT_ORDER
    }
    var panel by mutableStateOf<String?>(null)
    // ওভারলে-ভিডিও নির্বাচিত থাকলে ডান প্যানেলে ভলিউমের বদলে Properties দেখাবে কিনা
    var showOverlayProps by mutableStateOf(false)

    // ── জেসচার চলাকালীন live transform: ক্লিপ-তালিকা না ছুঁয়ে শুধু প্রিভিউ আঁকে (অনেক বেশি স্মুথ); শেষে commit ──
    class LiveTf(val id: Int, val scale: Float, val stretchY: Float, val ox: Float, val oy: Float)
    var liveTf by mutableStateOf<LiveTf?>(null)
    // true = অনুপাত ঠিক রেখে স্কেল, false = free form
    var keepRatio by mutableStateOf(true)
    // প্রিভিউ-কেন্দ্র থেকে px দূরত্বে snap গাইড লাইন
    var guideX by mutableStateOf<Float?>(null)
    var guideY by mutableStateOf<Float?>(null)

    fun tfScale(c: Clip): Float = liveTf?.takeIf { it.id == c.id }?.scale ?: c.scale
    fun tfStretchY(c: Clip): Float = liveTf?.takeIf { it.id == c.id }?.stretchY ?: c.stretchY
    fun tfOx(c: Clip): Float = liveTf?.takeIf { it.id == c.id }?.ox ?: c.offsetX
    fun tfOy(c: Clip): Float = liveTf?.takeIf { it.id == c.id }?.oy ?: c.offsetY

    fun beginTransform(id: Int) {
        val c = clips.firstOrNull { it.id == id } ?: return
        if (liveTf?.id == id) return
        beginChange()
        liveTf = LiveTf(id, c.scale, c.stretchY, c.offsetX, c.offsetY)
    }

    fun setLiveTransform(id: Int, scale: Float, stretchY: Float, ox: Float, oy: Float) {
        liveTf = LiveTf(id, scale.coerceIn(0.05f, 8f), stretchY.coerceIn(0.05f, 20f), ox, oy)
    }

    fun commitTransform() {
        val l = liveTf
        guideX = null
        guideY = null
        if (l == null) return
        liveTf = null
        clips = clips.map {
            if (it.id == l.id) it.copy(scale = l.scale, stretchY = l.stretchY, offsetX = l.ox, offsetY = l.oy) else it
        }
    }

    /** ওভারলের (ঘোরানো) বাক্সের কিনারা/মাঝ প্রিভিউর কিনারা/মাঝের কাছে এলে লেগে যায়। cx, cy = প্রিভিউ-কেন্দ্র থেকে px। */
    fun snapCenter(
        c: Clip, cx: Float, cy: Float, sx: Float, sy: Float,
        w: Float, h: Float, pw: Float, ph: Float, thr: Float
    ): Offset {
        val rad = Math.toRadians(c.rotation.toDouble())
        val ca = abs(cos(rad)).toFloat()
        val sa = abs(sin(rad)).toFloat()
        val hw = (ca * w * sx + sa * h * sy) / 2f
        val hh = (sa * w * sx + ca * h * sy) / 2f
        var nx = cx
        var gx: Float? = null
        var bx = thr
        for ((delta, g) in listOf((-pw / 2f + hw - cx) to (-pw / 2f), (pw / 2f - hw - cx) to (pw / 2f), (0f - cx) to 0f)) {
            if (abs(delta) < bx) { bx = abs(delta); nx = cx + delta; gx = g }
        }
        var ny = cy
        var gy: Float? = null
        var by = thr
        for ((delta, g) in listOf((-ph / 2f + hh - cy) to (-ph / 2f), (ph / 2f - hh - cy) to (ph / 2f), (0f - cy) to 0f)) {
            if (abs(delta) < by) { by = abs(delta); ny = cy + delta; gy = g }
        }
        guideX = gx
        guideY = gy
        return Offset(nx, ny)
    }

    fun canTransform(c: Clip): Boolean =
        categoryOf(c) == TrackCategory.OVERLAY &&
                (c.uri != null || c.textOverlay != null || c.regionFx != null || c.overlayFx != null)

    fun addRegionFx(type: RegionFxType, durationMs: Long = 3000L) {
        val currentTrack = tracks.firstOrNull { it.id == activeTrackId && it.category == TrackCategory.OVERLAY }
            ?: tracks.firstOrNull { it.category == TrackCategory.OVERLAY } ?: return
        activeTrackId = currentTrack.id
        var start = playheadMs
        val sameTrack = clips.filter { it.trackId == currentTrack.id }
        if (sameTrack.any { start < it.endMs && start + durationMs > it.startMs }) {
            start = sameTrack.maxOf { it.endMs }
        }
        val clip = Clip(
            id = nextId++,
            name = type.label,
            trackId = currentTrack.id,
            startMs = start,
            durationMs = durationMs,
            regionFx = type
        )
        commit(clips + clip)
        selectedId = clip.id
        playheadMs = start
        status = "Added ${type.label} area"
    }

    fun setRegionFx(id: Int, type: RegionFxType) {
        val c = clips.firstOrNull { it.id == id && it.regionFx != null } ?: return
        if (c.regionFx == type) return
        beginChange()
        clips = clips.map {
            if (it.id == id) it.copy(
                regionFx = type,
                name = if (it.overlayFx != null) it.name else type.label,
                overlayFx = if (it.overlayFx != null) {
                    if (type == RegionFxType.BLUR) OverlayFxType.BLUR else OverlayFxType.MOSAIC
                } else null
            ) else it
        }
        status = "Area: ${type.label}"
    }

    fun setRegionStrength(id: Int, v: Float) {
        clips = clips.map { if (it.id == id) it.copy(regionStrength = v.coerceIn(0f, 1f)) else it }
    }

    /** Add a procedural FX clip to the dedicated FX lane. */
    fun addOverlayFx(type: OverlayFxType, durationMs: Long = 3000L) {
        val targetVideo = selectedClip?.takeIf { categoryOf(it) == TrackCategory.VIDEO }?.trackId
            ?: activeTrackId.takeIf { id -> tracks.any { it.id == id && it.category == TrackCategory.VIDEO } }
            ?: tracks.firstOrNull { it.category == TrackCategory.VIDEO }?.id
            ?: "V1"
        val suffix = targetVideo.removePrefix("V").ifBlank { "1" }
        val fxId = "FX$suffix"
        val fxTrack = tracks.firstOrNull { it.id == fxId && it.category == TrackCategory.OVERLAY }
            ?: run {
                val t = TrackInfo(fxId, "Overlay FX $suffix", TrackCategory.OVERLAY, Color(0xFF9B59B6))
                val videoIndex = tracks.indexOfFirst { it.id == targetVideo }
                tracks = tracks.toMutableList().also { it.add((videoIndex + 1).coerceIn(0, it.size), t) }
                navTracks = navTracks + fxId
                t
            }
        // Start exactly at the playhead; multiple FX clips may overlap and combine.
        val start = playheadMs
        val region = when (type) {
            OverlayFxType.BLUR -> RegionFxType.BLUR
            OverlayFxType.MOSAIC -> RegionFxType.MOSAIC
            OverlayFxType.PIXELATE -> RegionFxType.MOSAIC
            else -> null
        }
        // Blur / Mosaic / Pixelate: শুরুতেই পুরো ফ্রেম ঢেকে নেয় (ছোট বাক্স নয়); চাইলে কোণা টেনে ছোটো করা যায়
        val fullScale = if (region != null) (selectedRatio.ratio * 1.04f) / REGION_W else 1f
        val fullStretchY = if (region != null) (1.04f / REGION_H) / fullScale else 1f
        val clip = Clip(
            id = nextId++,
            name = type.label,
            trackId = fxTrack.id,
            startMs = start,
            durationMs = durationMs,
            scale = fullScale,
            stretchY = fullStretchY,
            overlayFx = type,
            regionFx = region,
            regionStrength = when (type) {
                OverlayFxType.BLUR -> 0.6f
                OverlayFxType.PIXELATE -> 0.2f
                else -> 0.5f
            }
        )
        commit(clips + clip)
        selectedId = clip.id
        activeTrackId = fxTrack.id
        playheadMs = start
        status = "Added ${type.label} overlay FX"
    }

    fun toggleTrackHidden(trackId: String) {
        beginChange()
        tracks = tracks.map { if (it.id == trackId) it.copy(isHidden = !it.isHidden) else it }
        val t = tracks.firstOrNull { it.id == trackId }
        status = if (t?.isHidden == true) "${t.label} Hidden" else "${t?.label} Visible"
    }

    // প্রিভিউ বক্সের উচ্চতা (px) — ওভারলের পজিশন/সাইজের একক
    var previewHeightPx by mutableIntStateOf(0)

    private val undoStack = mutableStateListOf<Pair<List<TrackInfo>, List<Clip>>>()
    private val redoStack = mutableStateListOf<Pair<List<TrackInfo>, List<Clip>>>()
    // Drag session snapshot: সব pointer update একই original timeline থেকে হিসাব করে।
    private var clipMoveBase: List<Clip>? = null
    private var clipMoveOriginal: Clip? = null

    var nextId = 100
        private set

    val canUndo get() = undoStack.isNotEmpty()
    val canRedo get() = redoStack.isNotEmpty()
    val selectedClip get() = clips.firstOrNull { it.id == selectedId }
    val totalMs: Long get() = maxOf(15000L, (clips.maxOfOrNull { it.endMs } ?: 0L) + 3000L)
    private val maxZoom: Float
        get() {
            val totalSec = (totalMs / 1000f).coerceAtLeast(1f)
            return (MAX_TIMELINE_DP / (BASE_DP_PER_SEC * totalSec)).coerceIn(MIN_ZOOM, MAX_ZOOM)
        }
    val dpPerSec: Float get() = BASE_DP_PER_SEC * zoom.coerceIn(MIN_ZOOM, maxZoom)

    val isAllMuted: Boolean
        get() = tracks.filter { it.category == TrackCategory.VIDEO || it.category == TrackCategory.AUDIO }.all { it.isMuted }

    fun toggleMuteAll() {
        beginChange()
        val willMute = !isAllMuted
        tracks = tracks.map {
            if (it.category == TrackCategory.VIDEO || it.category == TrackCategory.AUDIO) {
                it.copy(isMuted = willMute)
            } else it
        }
        status = if (willMute) "All audio muted" else "All audio unmuted"
    }

    fun toggleTrackMute(trackId: String) {
        beginChange()
        tracks = tracks.map {
            if (it.id == trackId) it.copy(isMuted = !it.isMuted) else it
        }
        val t = tracks.firstOrNull { it.id == trackId }
        status = if (t?.isMuted == true) "${t.label} Muted" else "${t?.label} Unmuted"
    }

    fun toggleTrackLock(trackId: String) {
        beginChange()
        tracks = tracks.map {
            if (it.id == trackId) it.copy(isLocked = !it.isLocked) else it
        }
        val t = tracks.firstOrNull { it.id == trackId }
        status = if (t?.isLocked == true) "${t.label} Locked" else "${t?.label} Unlocked"
    }

    /** নতুন ট্র্যাকের নম্বর = বিদ্যমান সর্বোচ্চ নম্বর + 1 (মুছে ফেলার পরেও ID ডুপ্লিকেট হয় না) */
    private fun nextTrackNo(prefix: String): Int =
        (tracks.filter { it.id.startsWith(prefix) }
            .mapNotNull { it.id.drop(prefix.length).toIntOrNull() }.maxOrNull() ?: 0) + 1

    fun updateClipVolume(clipId: Int, newVolume: Float) {
        clips = clips.map {
            if (it.id == clipId) it.copy(volume = newVolume.coerceIn(0f, 2f)) else it
        }
    }

    fun stepClipVolume(id: Int, delta: Float) {
        val current = clips.firstOrNull { it.id == id }?.volume ?: return
        updateClipVolume(id, (current + delta).coerceIn(0f, 2f))
    }
    fun toggleClipMute(clipId: Int) {
        beginChange()
        clips = clips.map {
            if (it.id == clipId) {
                val newVol = if (it.volume == 0f) 1.0f else 0f
                it.copy(volume = newVol)
            } else it
        }
        val c = clips.firstOrNull { it.id == clipId }
        status = if (c?.volume == 0f) "Clip muted" else "Clip unmuted"
    }

    /** ভিডিও, অডিও ও ওভারলে-ভিডিও ক্লিপে গতি বদলানো যায়; ছবি/টেক্সটে নয় */
    fun supportsSpeed(c: Clip): Boolean {
        val cat = categoryOf(c) ?: return false
        return c.uri != null && c.textOverlay == null &&
                (cat == TrackCategory.VIDEO || cat == TrackCategory.AUDIO ||
                        (cat == TrackCategory.OVERLAY && c.isVideoOverlay))
    }

    /**
     * গতি বদলালে সোর্সের একই অংশ নতুন গতিতে চলে, তাই টাইমলাইনে দৈর্ঘ্য বদলায়।
     * Ripple চালু থাকলে পরের ক্লিপগুলো সরে যায়; নইলে পরের ক্লিপে ধাক্কা লাগলে শেষ ছাঁটা হয়।
     */
    fun setClipSpeed(clipId: Int, rawSpeed: Float) {
        val c = clips.firstOrNull { it.id == clipId } ?: return
        if (!supportsSpeed(c)) { status = "Speed is not available for this clip"; return }
        val newSpeed = rawSpeed.coerceIn(MIN_SPEED, MAX_SPEED)
        if (newSpeed == c.speed) return
        var newDur = Math.round(c.sourceSpanMs.toDouble() / newSpeed).coerceAtLeast(MIN_CLIP_MS)
        newDur = minOf(newDur, c.maxDurationAt(newSpeed))   // সোর্সের বাইরে যাবে না
        var shiftBy = 0L
        var clamped = false
        if (rippleOn) {
            shiftBy = newDur - c.durationMs
        } else if (newDur > c.durationMs) {
            val nextStart = clips.filter { it.trackId == c.trackId && it.id != c.id && it.startMs >= c.endMs }
                .minOfOrNull { it.startMs }
            if (nextStart != null && c.startMs + newDur > nextStart) {
                newDur = (nextStart - c.startMs).coerceAtLeast(MIN_CLIP_MS)
                clamped = true
            }
        }
        beginChange()
        clips = clips.map {
            when {
                it.id == c.id -> it.copy(
                    speed = newSpeed,
                    durationMs = newDur,
                    fadeInMs = it.fadeInMs.coerceAtMost(newDur / 2),
                    fadeOutMs = it.fadeOutMs.coerceAtMost(newDur / 2),
                    keyframes = scaleKeyframeTimes(it.keyframes, c.durationMs.toDouble() / newDur)
                )
                shiftBy != 0L && it.trackId == c.trackId && it.startMs >= c.endMs ->
                    it.copy(startMs = (it.startMs + shiftBy).coerceAtLeast(0L))
                else -> it
            }
        }
        status = "Speed ${speedLabel(newSpeed)}" + if (clamped) " (end trimmed to fit next clip)" else ""
    }

    /** Blend Mode শুধু ওভারলে ট্র্যাকের ক্লিপে (ভিডিও/ছবি/টেক্সট) — নিচে মেশানোর মতো লেয়ার থাকে */
    fun canBlend(c: Clip): Boolean =
        categoryOf(c) == TrackCategory.OVERLAY && (c.uri != null || c.textOverlay != null)

    /** Video fx ট্যাবের লক্ষ্য: ভিডিও/ওভারলে-ভিডিও (Speed) অথবা যেকোনো ওভারলে (Blend) */
    fun canVideoFx(c: Clip): Boolean =
        supportsSpeed(c) && categoryOf(c) != TrackCategory.AUDIO

    fun setClipBlend(clipId: Int, blend: ClipBlend) {
        val c = clips.firstOrNull { it.id == clipId } ?: return
        if (!canBlend(c) || c.blend == blend) return
        beginChange()
        clips = clips.map { if (it.id == clipId) it.copy(blend = blend) else it }
        status = "Blend: ${blend.label}"
    }

    fun stepClipSpeed(clipId: Int, faster: Boolean) {
        val c = clips.firstOrNull { it.id == clipId } ?: return
        val target = if (faster) SPEED_STEPS.firstOrNull { it > c.speed + 0.001f } ?: MAX_SPEED
        else SPEED_STEPS.lastOrNull { it < c.speed - 0.001f } ?: MIN_SPEED
        setClipSpeed(clipId, target)
    }

    fun toggleFade(fadeIn: Boolean) {
        val c = selectedClip ?: return
        beginChange()
        val cur = if (fadeIn) c.fadeInMs else c.fadeOutMs
        // চালু থাকলে বন্ধ, বন্ধ থাকলে 1.0s
        val value = if (cur > 0L) 0L else 1000L.coerceAtMost(c.durationMs / 2)
        clips = clips.map {
            if (it.id == c.id) {
                if (fadeIn) it.copy(fadeInMs = value) else it.copy(fadeOutMs = value)
            } else it
        }
        status = (if (fadeIn) "Fade In: " else "Fade Out: ") +
                (if (value == 0L) "off" else String.format(Locale.getDefault(), "%.1fs", value / 1000f))
    }

    fun addVideoTrack() {
        beginChange()
        val count = nextTrackNo("V")
        val newTrack = TrackInfo("V$count", "Video $count", TrackCategory.VIDEO, Color(0xFFFF4757))
        val fxTrack = TrackInfo("FX$count", "Overlay FX $count", TrackCategory.OVERLAY, Color(0xFF9B59B6))
        tracks = listOf(newTrack, fxTrack) + tracks
        navTracks = navTracks + newTrack.id + fxTrack.id
        activeTrackId = newTrack.id
        status = "Added ${newTrack.label} + FX lane"
    }

    fun addOverlayTrack() {
        beginChange()
        val count = nextTrackNo("O")
        val newTrack = TrackInfo("O$count", "Overlay $count", TrackCategory.OVERLAY, Color(0xFF2ED573))
        val lastOverlayIndex = tracks.indexOfLast { it.category == TrackCategory.OVERLAY }
        tracks = if (lastOverlayIndex != -1) {
            tracks.toMutableList().apply { add(lastOverlayIndex + 1, newTrack) }
        } else {
            tracks + newTrack
        }
        navTracks = navTracks + newTrack.id
        activeTrackId = newTrack.id
        status = "Added ${newTrack.label}"
    }

    fun addAudioTrack() {
        beginChange()
        val count = nextTrackNo("A")
        val newTrack = TrackInfo("A$count", "Audio $count", TrackCategory.AUDIO, Color(0xFF1E90FF))
        tracks = tracks + newTrack
        navTracks = navTracks + newTrack.id
        activeTrackId = newTrack.id
        status = "Added ${newTrack.label}"
    }

    fun deleteTrack(trackId: String) {
        if (trackId == "V1" || trackId == "O1" || trackId == "A1" || trackId.startsWith("FX")) {
            status = "Default track cannot be deleted"
            return
        }
        beginChange()
        val t = tracks.firstOrNull { it.id == trackId }
        val linkedFxId = if (trackId.startsWith("V")) "FX${trackId.removePrefix("V")}" else null
        val removedIds = listOfNotNull(trackId, linkedFxId?.takeIf { fx -> tracks.any { it.id == fx } }).toSet()
        tracks = tracks.filterNot { it.id in removedIds }
        clips = clips.filterNot { it.trackId in removedIds }
        navTracks = navTracks - removedIds
        if (activeTrackId in removedIds) {
            activeTrackId = tracks.firstOrNull()?.id ?: "V1"
        }
        if (selectedId != null && clips.none { it.id == selectedId }) {
            selectedId = null
        }
        status = "Deleted ${t?.label ?: trackId}"
    }

    fun beginChange() {
        undoStack.add(tracks to clips)
        if (undoStack.size > MAX_UNDO) undoStack.removeAt(0)
        redoStack.clear()
    }

    private fun commit(newList: List<Clip>) {
        beginChange()
        clips = newList
    }

    fun undo() {
        if (undoStack.isEmpty()) return
        redoStack.add(tracks to clips)
        val (prevTracks, prevClips) = undoStack.removeAt(undoStack.lastIndex)
        tracks = prevTracks
        clips = prevClips
        if (selectedClip == null) selectedId = null
        selectedTransition = null
        selectedGap = null
        if (tracks.none { it.id == activeTrackId }) {
            activeTrackId = tracks.firstOrNull()?.id ?: "V1"
        }
        navTracks = navTracks.filter { id -> tracks.any { it.id == id } }.toSet() +
                tracks.map { it.id }.filter { it !in navTracks }
        status = "Undo"
    }

    fun redo() {
        if (redoStack.isEmpty()) return
        undoStack.add(tracks to clips)
        val (nextTracks, nextClips) = redoStack.removeAt(redoStack.lastIndex)
        tracks = nextTracks
        clips = nextClips
        if (selectedClip == null) selectedId = null
        selectedTransition = null
        selectedGap = null
        if (tracks.none { it.id == activeTrackId }) {
            activeTrackId = tracks.firstOrNull()?.id ?: "V1"
        }
        navTracks = navTracks.filter { id -> tracks.any { it.id == id } }.toSet() +
                tracks.map { it.id }.filter { it !in navTracks }
        status = "Redo"
    }

    fun selectClip(id: Int) {
        snapGuideMs = null
        selectedId = id
        selectedGap = null
        selectedTransition = null
        val c = clips.firstOrNull { it.id == id }
        if (c != null) {
            activeTrackId = c.trackId
            status = "${c.name}: ${(c.durationMs / 1000f)}s"
        }
    }

    fun clearSelection() {
        selectedId = null
        selectedGap = null
        selectedTransition = null
    }

    fun selectTransition(clipId: Int, isIn: Boolean) {
        val c = clips.firstOrNull { it.id == clipId } ?: return
        selectedId = clipId
        selectedGap = null
        selectedTransition = clipId to isIn
        activeTrackId = c.trackId
        status = "Transition selected - press Delete to remove"
    }

    /** নির্বাচিত ট্রান্সিশন (অডিও ক্লিপে ফেড) মুছে ফেলা; দুই ক্লিপের মাঝের হলে দুই পাশই */
    private fun removeSelectedTransition(clipId: Int, isIn: Boolean) {
        val c = clips.firstOrNull { it.id == clipId }
        selectedTransition = null
        if (c == null) return
        beginChange()
        if (categoryOf(c) == TrackCategory.AUDIO) {
            clips = clips.map {
                if (it.id != c.id) it
                else if (isIn) it.copy(fadeInMs = 0L) else it.copy(fadeOutMs = 0L)
            }
            status = "Fade deleted"
            return
        }
        val type = if (isIn) c.transIn else c.transOut
        val partner = if (isIn) prevAdjacent(c) else nextAdjacent(c)
        clips = clips.map { x ->
            when {
                x.id == c.id -> if (isIn) x.copy(transIn = TransitionType.NONE) else x.copy(transOut = TransitionType.NONE)
                partner != null && x.id == partner.id ->
                    if (isIn && x.transOut == type) x.copy(transOut = TransitionType.NONE)
                    else if (!isIn && x.transIn == type) x.copy(transIn = TransitionType.NONE)
                    else x
                else -> x
            }
        }
        status = "Transition deleted"
    }

    fun selectTrack(trackId: String) {
        activeTrackId = trackId
        val t = tracks.firstOrNull { it.id == trackId }
        status = "Selected: ${t?.label ?: trackId}"
    }

    fun ensureTrackFor(category: TrackCategory) {
        val cur = tracks.firstOrNull { it.id == activeTrackId }
        if (cur?.category == category) return
        tracks.firstOrNull { it.category == category }?.let { activeTrackId = it.id }
    }

    fun gapsOf(trackId: String): List<Gap> =
        clips.filter { it.trackId == trackId }
            .sortedBy { it.startMs }
            .zipWithNext()
            .mapNotNull { (a, b) ->
                if (b.startMs - a.endMs >= MIN_GAP_MS) Gap(trackId, a.endMs, b.startMs) else null
            }

    fun selectGap(gap: Gap) {
        selectedGap = gap
        selectedId = null
        selectedTransition = null
        status = String.format(Locale.getDefault(), "Gap (%.1fs)", gap.durationMs / 1000f)
    }

    fun toggleRipple() {
        rippleOn = !rippleOn
        status = if (rippleOn) "Ripple ON" else "Ripple OFF"
    }

    fun togglePlayheadLock() {
        playheadLocked = !playheadLocked
        status = if (playheadLocked) "Playhead Locked" else "Playhead Unlocked"
    }

    fun toggleNavTrack(trackId: String) {
        navTracks = if (trackId in navTracks) navTracks - trackId else navTracks + trackId
    }

    private fun editPoints(): List<Long> =
        (clips.filter { it.trackId in navTracks }.flatMap { listOf(it.startMs, it.endMs) } + 0L)
            .distinct()
            .sorted()

    fun jumpToNextEdit() {
        if (navTracks.isEmpty()) { status = "Select a track first"; return }
        val p = editPoints().firstOrNull { it > playheadMs + 1 }
        if (p == null) { status = "No next edit point"; return }
        isPlaying = false
        playheadMs = p
        jumpTick++
        status = "Jump: ${fmt(p)}"
    }

    fun jumpToPrevEdit() {
        if (navTracks.isEmpty()) { status = "Select a track first"; return }
        val p = editPoints().lastOrNull { it < playheadMs - 1 }
        if (p == null) { status = "No prev edit point"; return }
        isPlaying = false
        playheadMs = p
        jumpTick++
        status = "Jump: ${fmt(p)}"
    }

    /** Playhead কে timeline এর একদম শুরুতে (0:00) নিয়ে যায় */
    fun goToStart() {
        isPlaying = false
        playheadMs = 0L
        jumpTick++
        status = "Home: ${fmt(0L)}"
    }

    /** Playhead কে timeline এর একদম শেষে (সর্বশেষ ক্লিপের শেষ প্রান্তে) নিয়ে যায় */
    fun goToEnd() {
        isPlaying = false
        val end = clips.maxOfOrNull { it.endMs } ?: 0L
        playheadMs = end.coerceIn(0L, totalMs)
        jumpTick++
        status = "End: ${fmt(playheadMs)}"
    }

    private fun nearestSnap(valueMs: Long, candidates: List<Long>, snapMs: Long): Long? =
        candidates.distinct().minByOrNull { abs(it - valueMs) }?.takeIf { abs(it - valueMs) <= snapMs }

    fun clearSnapGuide() { snapGuideMs = null }

    fun beginClipMove(id: Int) {
        val source = clips.firstOrNull { it.id == id } ?: return
        clipMoveBase = clips.toList()
        clipMoveOriginal = source
    }

    fun finishClipMove() {
        clipMoveBase = null
        clipMoveOriginal = null
    }

    fun moveClip(id: Int, rawStartMs: Long, snapMs: Long, targetTrackId: String? = null) {
        val baseClips = clipMoveBase ?: clips.toList()
        val c = clipMoveOriginal?.takeIf { it.id == id }
            ?: baseClips.firstOrNull { it.id == id } ?: return
        val destinationTrackId = targetTrackId ?: c.trackId
        val destinationTrack = tracks.firstOrNull { it.id == destinationTrackId } ?: return
        // Video/Overlay/Audio ক্লিপ কেবল একই category-র unlocked Track-এ যাবে।
        if (destinationTrack.category != categoryOf(c) || destinationTrack.isLocked) return

        val rawStart = rawStartMs.coerceAtLeast(0L)
        val rawEnd = rawStart + c.durationMs
        val snapPoints = buildList {
            add(0L)
            add(playheadMs)
            baseClips.filter { it.id != id }.forEach {
                add(it.startMs)
                add(it.endMs)
            }
        }
        data class SnapCandidate(val startMs: Long, val guideMs: Long, val distanceMs: Long)
        val candidates = snapPoints.flatMap { point ->
            listOf(
                SnapCandidate(point.coerceAtLeast(0L), point.coerceAtLeast(0L), abs(rawStart - point)),
                SnapCandidate((point - c.durationMs).coerceAtLeast(0L), point.coerceAtLeast(0L), abs(rawEnd - point))
            )
        }
        val nearest = candidates.minByOrNull { it.distanceMs }
        val snappedStart = if (nearest != null && nearest.distanceMs <= snapMs) nearest.startMs else rawStart

        // অন্য ক্লিপগুলো যেখানে আছে সেখানেই থাকে (ব্যবহারকারী না ছুঁলে তাদের জায়গা/গ্যাপ বদলায় না)।
        // সরানো ক্লিপের পুরনো জায়গায় ফাঁকা (gap) থেকে যায়।
        val closed = baseClips.filter { it.trackId == destinationTrackId && it.id != id }
            .sortedBy { it.startMs }
        val insertionTime = snappedStart

        val insertAt = closed.indexOfFirst { insertionTime < it.startMs }
            .let { if (it < 0) closed.size else it }
        val previousEnd = if (insertAt > 0) closed[insertAt - 1].endMs else 0L
        val insertStart = maxOf(insertionTime, previousEnd)
        val moved = c.copy(trackId = destinationTrackId, startMs = insertStart)

        // Insertion-এর পরের clip-গুলিকে কেবল overlap হলে ডানদিকে সরাই।
        var cursor = moved.endMs
        val rebuiltTrack = buildList {
            addAll(closed.take(insertAt))
            add(moved)
            closed.drop(insertAt).forEach { next ->
                val adjusted = if (next.startMs < cursor) next.copy(startMs = cursor) else next
                add(adjusted)
                cursor = adjusted.endMs
            }
        }
        val rebuiltIds = rebuiltTrack.map { it.id }.toSet()
        clips = baseClips.filterNot { it.id in rebuiltIds || it.id == id } + rebuiltTrack
        activeTrackId = destinationTrackId
        snapGuideMs = if (nearest != null && nearest.distanceMs <= snapMs) {
            if (nearest.guideMs == nearest.startMs) moved.startMs else moved.endMs
        } else null
    }

    /** rawEndMs = আঙুল যেখানে আছে (snap ছাড়া, absolute)। ফেরত দেয় সীমার ভেতরে আনা raw মান। */
    fun resizeClipEnd(id: Int, rawEndMs: Long, snapMs: Long = 0L): Long {
        val c = clips.firstOrNull { it.id == id } ?: return rawEndMs
        // একই Track-এর পরের Clip-এর শুরু পর্যন্তই ডানদিকে বাড়ানো যাবে;
        // পাশাপাশি Clip থাকলে ছোট করা যাবে, কিন্তু অন্য Clip-এর উপর দিয়ে বাড়ানো যাবে না।
        val nextClipStart = clips.filter { it.trackId == c.trackId && it.id != id && it.startMs >= c.endMs }
            .minOfOrNull { it.startMs } ?: Long.MAX_VALUE
        // সোর্স ফাইলের শেষের বাইরে বাড়ানো যাবে না (নইলে এক্সপোর্টে পরের ক্লিপ আগে চলে আসে)
        val maxDuration = minOf((nextClipStart - c.startMs).coerceAtLeast(MIN_CLIP_MS), c.maxDurationMs.coerceAtLeast(MIN_CLIP_MS))
        val rawClamped = rawEndMs.coerceIn(c.startMs + MIN_CLIP_MS, c.startMs + maxDuration)
        var targetEnd = rawClamped
        val snapCandidates = buildList {
            add(playheadMs)
            clips.filter { it.id != id }.forEach { add(it.startMs); add(it.endMs) }
        }
        val snapped = nearestSnap(targetEnd, snapCandidates, snapMs)
        if (snapped != null) targetEnd = snapped
        val newDuration = (targetEnd - c.startMs).coerceIn(MIN_CLIP_MS, maxDuration)
        snapGuideMs = if (snapped != null) c.startMs + newDuration else null
        clips = clips.map { if (it.id == id) it.copy(durationMs = newDuration) else it }
        status = String.format(Locale.getDefault(), "%s: %.1fs", c.name, newDuration / 1000f)
        return rawClamped
    }

    /** rawStartMs = আঙুল যেখানে আছে (snap ছাড়া, absolute)। ফেরত দেয় সীমার ভেতরে আনা raw মান। */
    fun resizeClipStart(id: Int, rawStartMs: Long, snapMs: Long = 0L): Long {
        val c = clips.firstOrNull { it.id == id } ?: return rawStartMs
        val prevClipEnd = clips.filter { it.trackId == c.trackId && it.id != id && it.endMs <= c.startMs }
            .maxOfOrNull { it.endMs } ?: 0L
        // বাঁ দিকে বাড়ানো: আগের ক্লিপ, টাইমলাইনের 0 এবং সোর্সের শুরু (inMs = 0) — এর মধ্যে যেটা আগে আসে
        val maxLeftShift = minOf(c.startMs - prevClipEnd, c.maxLeftExtendMs)
        val rawClamped = rawStartMs.coerceIn(c.startMs - maxLeftShift, (c.endMs - MIN_CLIP_MS).coerceAtLeast(c.startMs - maxLeftShift))
        var targetStart = rawClamped
        val snapCandidates = buildList {
            add(0L); add(playheadMs)
            clips.filter { it.id != id }.forEach { add(it.startMs); add(it.endMs) }
        }
        val snapped = nearestSnap(targetStart, snapCandidates, snapMs)
        if (snapped != null) targetStart = snapped
        val shift = (targetStart - c.startMs).coerceIn(-maxLeftShift, (c.durationMs - MIN_CLIP_MS).coerceAtLeast(-maxLeftShift))
        val newStart = c.startMs + shift
        val newDuration = c.durationMs - shift
        snapGuideMs = if (snapped != null) newStart else null
        // ভিডিও/অডিওর ক্ষেত্রে বাঁ দিক থেকে ছাঁটলে সোর্সের শুরুর বিন্দুও সরে যায়
        val newIn = if (c.textOverlay == null) (c.inMs + Math.round(shift * c.speed.toDouble())).coerceAtLeast(0L) else c.inMs
        clips = clips.map { if (it.id == id) it.copy(startMs = newStart, durationMs = newDuration, inMs = newIn, keyframes = shiftKeyframes(it.keyframes, -shift)) else it }
        status = String.format(Locale.getDefault(), "%s: %.1fs", c.name, newDuration / 1000f)
        return rawClamped
    }

    fun addMediaToActiveTrack(
        uri: String,
        durationMs: Long,
        customName: String? = null,
        isVideoOverlay: Boolean = false,
        category: TrackCategory? = null,
        sourceDurationMs: Long = 0L
    ) {
        if (category != null) ensureTrackFor(category)
        val currentTrack = tracks.firstOrNull { it.id == activeTrackId } ?: tracks.first()
        val count = clips.count { it.trackId == currentTrack.id } + 1
        var start = playheadMs
        val sameTrack = clips.filter { it.trackId == currentTrack.id }
        if (sameTrack.any { start < it.endMs && start + durationMs > it.startMs }) {
            start = sameTrack.maxOf { it.endMs }
        }
        val name = customName ?: "${currentTrack.label} $count"
        val clip = Clip(
            id = nextId++,
            name = name,
            trackId = currentTrack.id,
            startMs = start,
            durationMs = durationMs,
            uri = uri,
            isVideoOverlay = isVideoOverlay,
            sourceDurationMs = sourceDurationMs
        )
        commit(clips + clip)
        selectedId = clip.id
        playheadMs = start
        status = "Added to ${currentTrack.label}"
    }

    fun addTextOverlay(text: String, durationMs: Long = 3000L) {
        val currentTrack = tracks.firstOrNull { it.id == activeTrackId && it.category == TrackCategory.OVERLAY }
            ?: tracks.firstOrNull { it.category == TrackCategory.OVERLAY }
            ?: tracks.first()
        activeTrackId = currentTrack.id

        var start = playheadMs
        val sameTrack = clips.filter { it.trackId == currentTrack.id }
        if (sameTrack.any { start < it.endMs && start + durationMs > it.startMs }) {
            start = sameTrack.maxOf { it.endMs }
        }
        val clip = Clip(
            id = nextId++,
            name = "Text: \"${text.take(8)}\"",
            trackId = currentTrack.id,
            startMs = start,
            durationMs = durationMs,
            textOverlay = text
        )
        commit(clips + clip)
        selectedId = clip.id
        status = "Added text overlay"
    }

    fun toggleClipLock(id: Int) {
        val clip = clips.firstOrNull { it.id == id } ?: return
        beginChange()
        clips = clips.map { if (it.id == id) it.copy(locked = !it.locked) else it }
        status = if (!clip.locked) "Clip locked" else "Clip unlocked"
    }

    fun updateClipTransform(id: Int, scaleChange: Float, panChangeUnits: Offset) {
        if (clips.firstOrNull { it.id == id }?.locked == true) return
        clips = clips.map {
            if (it.id == id) {
                it.copy(
                    scale = (it.scale * scaleChange).coerceIn(0.05f, 8.0f),
                    offsetX = it.offsetX + panChangeUnits.x,
                    offsetY = it.offsetY + panChangeUnits.y
                )
            } else it
        }
    }
    fun updateClipOpacity(id: Int, change: Float) {
        clips = clips.map {
            if (it.id == id) it.copy(opacity = (it.opacity + change).coerceIn(0f, 1f)) else it
        }
    }

    fun resetClipTransform(id: Int) {
        if (clips.firstOrNull { it.id == id }?.locked == true) {
            status = "Clip is locked"
            return
        }
        beginChange()
        clips = clips.map {
            if (it.id == id) it.copy(opacity = 1f, scale = 1f, stretchY = 1f, rotation = 0f, offsetX = 0f, offsetY = 0f) else it
        }
        status = "Transform reset"
    }
    fun rotateSelectedClip(degrees: Float) {
        val sel = selectedClip ?: return
        if (sel.locked) {
            status = "Clip is locked"
            return
        }
        beginChange()
        val newRot = (sel.rotation + degrees) % 360f
        clips = clips.map { if (it.id == sel.id) it.copy(rotation = newRot) else it }
        status = "Rotated: ${newRot.toInt()}°"
    }

    // ── Keyframes (zoom / position / opacity সময়ের সাথে) ──
    fun canKeyframe(c: Clip): Boolean {
        val cat = categoryOf(c)
        return (cat == TrackCategory.VIDEO || cat == TrackCategory.OVERLAY) && c.regionFx == null
    }

    /** playhead-এর জায়গায় keyframe বসানো বা বদলানো (কাছাকাছি আগেরটা থাকলে সেটাই বদলায়)। snapshot = true হলে undo-র জন্য সেভ হয়। */
    fun editKeyframe(clipId: Int, localMs: Long, snapshot: Boolean, change: (Keyframe) -> Keyframe) {
        val c = clips.firstOrNull { it.id == clipId } ?: return
        val t = localMs.coerceIn(0L, c.durationMs)
        val near = kfNear(c.keyframes, t)
        val base = near ?: (kfEval(c.keyframes, t) ?: Keyframe()).copy(timeMs = t)
        if (snapshot) beginChange()
        val updated = change(base)
        clips = clips.map {
            if (it.id == clipId) it.copy(keyframes = upsertKeyframe(it.keyframes, updated)) else it
        }
    }

    fun deleteKeyframe(clipId: Int, timeMs: Long) {
        beginChange()
        clips = clips.map {
            if (it.id == clipId) it.copy(keyframes = it.keyframes.filter { k -> k.timeMs != timeMs }) else it
        }
        status = "Keyframe deleted"
    }

    fun clearKeyframes(clipId: Int) {
        beginChange()
        clips = clips.map { if (it.id == clipId) it.copy(keyframes = emptyList()) else it }
        status = "Keyframes removed"
    }

    // ── Transitions ──
    private fun categoryOf(c: Clip): TrackCategory? = tracks.firstOrNull { it.id == c.trackId }?.category

    fun canHaveTransition(c: Clip): Boolean {
        val cat = categoryOf(c)
        return cat == TrackCategory.VIDEO || cat == TrackCategory.OVERLAY
    }

    /** একই ট্র্যাকে ঠিক আগের লাগোয়া ক্লিপ */
    fun prevAdjacent(c: Clip): Clip? =
        clips.filter {
            it.trackId == c.trackId && it.id != c.id && it.startMs < c.startMs &&
                    abs(it.endMs - c.startMs) <= ADJ_MS
        }.maxByOrNull { it.endMs }

    /** একই ট্র্যাকে ঠিক পরের লাগোয়া ক্লিপ */
    fun nextAdjacent(c: Clip): Clip? =
        clips.filter {
            it.trackId == c.trackId && it.id != c.id && it.startMs > c.startMs &&
                    abs(c.endMs - it.startMs) <= ADJ_MS
        }.minByOrNull { it.startMs }

    /** নির্বাচিত ক্লিপ; না থাকলে প্লেহেডের কাছের কাট-পয়েন্ট; না থাকলে প্লেহেডের নিচের ক্লিপ */
    fun transitionTargetClip(): Clip? {
        val sel = selectedClip
        if (sel != null && canHaveTransition(sel)) return sel
        val cands = clips.filter { canHaveTransition(it) }
        cands.filter { abs(it.startMs - playheadMs) <= JUNCTION_PICK_MS && prevAdjacent(it) != null }
            .minByOrNull { abs(it.startMs - playheadMs) }
            ?.let { return it }
        return cands.firstOrNull { it.trackId == activeTrackId && playheadMs in it.startMs..it.endMs }
            ?: cands.firstOrNull { playheadMs in it.startMs..it.endMs }
    }

    // ── Adjustments ──
    fun canAdjust(c: Clip): Boolean {
        val cat = categoryOf(c)
        return cat == TrackCategory.VIDEO || (cat == TrackCategory.OVERLAY && c.isVideoOverlay)
    }

    // Adjust প্যানেলের খসড়া: Apply চাপার আগে শুধু প্রিভিউতে দেখা যায়, ক্লিপে বসে না
    var adjustDraft by mutableStateOf<Pair<Int, Adjust>?>(null)

    // Filter প্যানেলের খসড়া
    var filterDraft by mutableStateOf<Pair<Int, FilterPreset>?>(null)

    // Text প্যানেলের খসড়া
    var textDraft by mutableStateOf<Pair<Int, TextStyleSpec>?>(null)

    // টেক্সট এডিট ডায়ালগ খোলার জন্য ক্লিপ id; ফন্ট তালিকা বদলালে বাড়ে
    var textEditId by mutableStateOf<Int?>(null)
    var fontsVersion by mutableIntStateOf(0)

    fun setClipText(id: Int, newText: String) {
        val t = newText.trim()
        if (t.isEmpty()) return
        val c = clips.firstOrNull { it.id == id && it.textOverlay != null } ?: return
        if (c.textOverlay == t) return
        beginChange()
        val autoName = c.name.startsWith("Text: \"")
        clips = clips.map {
            if (it.id == id) it.copy(textOverlay = t, name = if (autoName) "Text: \"${t.take(8)}\"" else it.name) else it
        }
        status = "Text updated"
    }

    fun effectiveTextStyle(c: Clip): TextStyleSpec =
        textDraft?.takeIf { it.first == c.id }?.second ?: c.textStyle

    fun applyTextDraft() {
        val d = textDraft ?: return
        beginChange()
        clips = clips.map { if (it.id == d.first) it.copy(textStyle = d.second) else it }
        status = "Text style applied"
    }

    fun applyTextStyleToAll(spec: TextStyleSpec) {
        beginChange()
        clips = clips.map { if (it.textOverlay != null) it.copy(textStyle = spec) else it }
        status = "Text style applied to all text clips"
    }

    /** ক্লিপের নিজস্ব Adjust (খসড়াসহ) — Adjust স্লাইডারের মান */
    fun draftAdj(c: Clip): Adjust =
        adjustDraft?.takeIf { it.first == c.id }?.second ?: c.adj

    fun draftFilter(c: Clip): FilterPreset =
        filterDraft?.takeIf { it.first == c.id }?.second ?: c.filter

    fun hasPending(c: Clip): Boolean = draftAdj(c) != c.adj || draftFilter(c) != c.filter

    /** প্রিভিউতে যা দেখা যায়: Filter + Adjust একসাথে */
    fun effectiveAdj(c: Clip): Adjust = combineAdjust(draftFilter(c).adjust, draftAdj(c))

    /** বাছাই করা ক্লিপে Adjust ও Filter-এর অপেক্ষমাণ খসড়া দুটোই বসানো */
    fun applyDrafts() {
        val id = adjustDraft?.first ?: filterDraft?.first ?: return
        val c = clips.firstOrNull { it.id == id } ?: return
        val newAdj = draftAdj(c)
        val newFilter = draftFilter(c)
        beginChange()
        clips = clips.map { if (it.id == id) it.copy(adj = newAdj, filter = newFilter) else it }
        status = "Applied to ${c.name}"
    }

    /** সব ভিডিও ক্লিপে একই Adjust (বাছাই করা ক্লিপের অপেক্ষমাণ ফিল্টারও সাথে বসে) */
    fun applyAdjustToAll(adj: Adjust) {
        val pf = filterDraft
        beginChange()
        clips = clips.map { c ->
            if (!canAdjust(c)) c
            else {
                var n = c.copy(adj = adj)
                if (pf != null && pf.first == c.id) n = n.copy(filter = pf.second)
                n
            }
        }
        status = "Adjustment applied to all video clips"
    }

    /** সব ভিডিও ক্লিপে একই Filter (বাছাই করা ক্লিপের অপেক্ষমাণ Adjust-ও সাথে বসে) */
    fun applyFilterToAll(f: FilterPreset, strength: Float? = null) {
        val pa = adjustDraft
        beginChange()
        clips = clips.map { c ->
            if (!canAdjust(c)) c
            else {
                var n = c.copy(filter = f)
                if (strength != null) n = n.copy(adj = n.adj.copy(filterMix = strength))
                if (pa != null && pa.first == c.id) n = n.copy(adj = pa.second)
                n
            }
        }
        status = "Filter applied to all video clips"
    }

    /** একই ট্র্যাকের লাগোয়া ক্লিপ-জোড়া (টাইমলাইনে "+" বাটন বসে) */
    fun junctionsOf(trackId: String): List<Pair<Clip, Clip>> =
        clips.filter { it.trackId == trackId }
            .sortedBy { it.startMs }
            .zipWithNext()
            .filter { (a, b) -> abs(b.startMs - a.endMs) <= ADJ_MS }

    fun openEdgeTransition(clipId: Int, atStart: Boolean) {
        transitionJoinClipId = null
        transitionPresetTarget = if (atStart) TransTarget.START else TransTarget.END
        selectedId = clipId
        selectedGap = null
        selectedTransition = null
        panel = FX_PANEL
    }

    fun openJoinTransition(laterClipId: Int) {
        transitionPresetTarget = null
        transitionJoinClipId = laterClipId
        selectedId = laterClipId
        selectedGap = null
        selectedTransition = null
        panel = FX_PANEL
    }

    fun transitionTargets(c: Clip): List<TransTarget> = buildList {
        add(TransTarget.START)
        add(TransTarget.END)
        add(TransTarget.BOTH)
        if (prevAdjacent(c) != null) add(TransTarget.JOIN_PREV)
        if (nextAdjacent(c) != null) add(TransTarget.JOIN_NEXT)
    }

    fun defaultTransitionTarget(c: Clip): TransTarget {
        val nearStart = abs(playheadMs - c.startMs)
        val nearEnd = abs(playheadMs - c.endMs)
        if (prevAdjacent(c) != null && nearStart <= JUNCTION_PICK_MS && nearStart <= nearEnd) return TransTarget.JOIN_PREV
        if (nextAdjacent(c) != null && nearEnd <= JUNCTION_PICK_MS && nearEnd < nearStart) return TransTarget.JOIN_NEXT
        return if (nearStart <= nearEnd) TransTarget.START else TransTarget.END
    }

    fun applyTransition(clipId: Int, target: TransTarget, type: TransitionType, ms: Long) {
        val c = clips.firstOrNull { it.id == clipId } ?: return
        val prev = prevAdjacent(c)
        val next = nextAdjacent(c)
        if ((target == TransTarget.JOIN_PREV && prev == null) || (target == TransTarget.JOIN_NEXT && next == null)) {
            status = "No adjacent clip there"
            return
        }
        beginChange()
        val dur = if (type == TransitionType.NONE) 0L else ms
        clips = clips.map { x ->
            when {
                x.id == c.id -> when (target) {
                    TransTarget.START, TransTarget.JOIN_PREV -> x.copy(transIn = type, transInMs = dur)
                    TransTarget.END, TransTarget.JOIN_NEXT -> x.copy(transOut = type, transOutMs = dur)
                    TransTarget.BOTH -> x.copy(transIn = type, transInMs = dur, transOut = type, transOutMs = dur)
                }
                target == TransTarget.JOIN_PREV && prev != null && x.id == prev.id ->
                    x.copy(transOut = type, transOutMs = dur)
                target == TransTarget.JOIN_NEXT && next != null && x.id == next.id ->
                    x.copy(transIn = type, transInMs = dur)
                else -> x
            }
        }
        selectedId = c.id
        selectedGap = null
        status = if (type == TransitionType.NONE) "Transition removed"
        else String.format(Locale.getDefault(), "%s added (%.1fs)", type.label, dur / 1000f)
    }

    fun trimLeft() {
        val c = selectedClip ?: run { status = "Select a clip first"; return }
        if (playheadMs <= c.startMs || playheadMs >= c.endMs - MIN_CLIP_MS) {
            status = "Move playhead inside clip"; return
        }
        val cut = playheadMs - c.startMs
        commit(clips.map {
            when {
                it.id == c.id ->
                    if (rippleOn) it.copy(durationMs = c.endMs - playheadMs, inMs = c.inMs + Math.round(cut * c.speed.toDouble()), fadeInMs = 0L, transIn = TransitionType.NONE, keyframes = shiftKeyframes(it.keyframes, -cut))
                    else it.copy(startMs = playheadMs, durationMs = c.endMs - playheadMs, inMs = c.inMs + Math.round(cut * c.speed.toDouble()), fadeInMs = 0L, transIn = TransitionType.NONE, keyframes = shiftKeyframes(it.keyframes, -cut))
                rippleOn && it.trackId == c.trackId && it.startMs >= c.endMs ->
                    it.copy(startMs = it.startMs - cut)
                else -> it
            }
        })
        if (rippleOn) playheadMs = c.startMs
        status = "Trimmed Left: ${c.name}"
    }

    fun trimRight() {
        val c = selectedClip ?: run { status = "Select a clip first"; return }
        if (playheadMs <= c.startMs + MIN_CLIP_MS || playheadMs >= c.endMs) {
            status = "Move playhead inside clip"; return
        }
        val cut = c.endMs - playheadMs
        commit(clips.map {
            when {
                it.id == c.id -> it.copy(durationMs = playheadMs - c.startMs, fadeOutMs = 0L, transOut = TransitionType.NONE)
                rippleOn && it.trackId == c.trackId && it.startMs >= c.endMs ->
                    it.copy(startMs = it.startMs - cut)
                else -> it
            }
        })
        status = "Trimmed Right: ${c.name}"
    }

    fun split() {
        val c = selectedClip ?: run { status = "Select a clip first"; return }
        if (playheadMs <= c.startMs + MIN_CLIP_MS || playheadMs >= c.endMs - MIN_CLIP_MS) {
            status = "Move playhead inside clip"; return
        }
        val first = c.copy(durationMs = playheadMs - c.startMs, fadeOutMs = 0L, transOut = TransitionType.NONE)
        val second = c.copy(
            id = nextId++,
            name = c.name.trimEnd('*') + "*",
            startMs = playheadMs,
            durationMs = c.endMs - playheadMs,
            inMs = c.inMs + Math.round((playheadMs - c.startMs) * c.speed.toDouble()),
            fadeInMs = 0L,
            transIn = TransitionType.NONE,
            keyframes = shiftKeyframes(c.keyframes, -(playheadMs - c.startMs))
        )
        commit(clips.flatMap { if (it.id == c.id) listOf(first, second) else listOf(it) })
        selectedId = second.id
        status = "Split: ${c.name}"
    }

    fun deleteSelected() {
        val tr = selectedTransition
        if (tr != null) {
            removeSelectedTransition(tr.first, tr.second)
            return
        }
        val g = selectedGap
        if (g != null) {
            selectedGap = null
            if (g !in gapsOf(g.trackId)) { status = "Gap closed"; return }
            commit(shiftAfter(clips, g.trackId, g.endMs, g.durationMs))
            status = "Gap deleted"
            return
        }
        val c = selectedClip ?: run { status = "Select clip or gap"; return }
        val remaining = clips.filterNot { it.id == c.id }
        commit(if (rippleOn) shiftAfter(remaining, c.trackId, c.endMs, c.durationMs) else remaining)
        selectedId = null
        status = if (rippleOn) "Deleted (Ripple)" else "Deleted"
    }

    fun clearAllClips() {
        beginChange()
        clips = emptyList()
        selectedId = null
        selectedGap = null
        playheadMs = 0L
        status = "Project cleared"
    }

    fun restoreProject(
        id: String,
        savedTracks: List<TrackInfo>,
        savedClips: List<Clip>,
        savedNextId: Int,
        savedPlayheadMs: Long,
        savedZoom: Float,
        savedRipple: Boolean,
        savedRatio: AspectRatio,
        savedProjectName: String
    ) {
        isPlaying = false
        projectId = id
        tracks = (savedTracks.ifEmpty { defaultTracks() }).let { saved ->
            val result = saved.toMutableList()
            saved.filter { it.category == TrackCategory.VIDEO }.forEach { video ->
                val suffix = video.id.removePrefix("V").ifBlank { "1" }
                val fxId = "FX$suffix"
                if (result.none { it.id == fxId }) {
                    val index = result.indexOfFirst { it.id == video.id }
                    result.add((index + 1).coerceIn(0, result.size),
                        TrackInfo(fxId, "Overlay FX $suffix", TrackCategory.OVERLAY, Color(0xFF9B59B6)))
                }
            }
            result
        }
        clips = savedClips
        nextId = maxOf(savedNextId, (savedClips.maxOfOrNull { it.id } ?: 0) + 1)
        playheadMs = savedPlayheadMs.coerceAtLeast(0L)
        zoom = savedZoom
        rippleOn = savedRipple
        selectedRatio = savedRatio
        projectName = savedProjectName
        undoStack.clear()
        redoStack.clear()
        selectedId = null
        selectedGap = null
        selectedTransition = null
        transitionJoinClipId = null
        panel = null
        navTracks = tracks.map { it.id }.toSet()
        activeTrackId = tracks.firstOrNull { it.id == "V1" }?.id ?: tracks.first().id
        status = "Ready"
    }

    fun newProject(ratio: AspectRatio, name: String) {
        isPlaying = false
        projectId = "p_" + System.currentTimeMillis()
        selectedRatio = ratio
        projectName = name
        clips = emptyList()
        tracks = defaultTracks()
        navTracks = tracks.map { it.id }.toSet()
        activeTrackId = "V1"
        undoStack.clear()
        redoStack.clear()
        selectedId = null
        selectedGap = null
        selectedTransition = null
        transitionJoinClipId = null
        playheadMs = 0L
        zoom = 1f
        panel = null
        nextId = 100
        status = "New project: $name"
    }

    fun seek(ms: Long) {
        playheadMs = ms.coerceIn(0L, totalMs)
    }

    fun changeZoom(value: Float) {
        zoom = value.coerceIn(MIN_ZOOM, maxZoom)
    }

    fun zoomBy(delta: Float) {
        // Multiplicative steps make zoom feel consistent at both high and low magnification.
        val next = if (delta < 0f) zoom / (1f + ZOOM_STEP) else zoom * (1f + ZOOM_STEP)
        changeZoom(next)
        status = String.format(Locale.getDefault(), "Zoom: %.2fx", zoom)
    }
    // ── Silence detection (Rust-powered) ──
    var silenceMarkers by mutableStateOf<Map<Int, List<SilenceRange>>>(emptyMap())

    suspend fun detectSilenceForClip(
        context: Context,
        clipId: Int,
        thresholdDb: Float = -40f,
        minMs: Int = 400
    ): String {
        val clip = clips.firstOrNull { it.id == clipId } ?: return "Clip not found"
        val uri = clip.uri ?: return "No source"

        val decodeLimit = minOf(clip.sourceSpanMs.coerceAtLeast(1000L), 300_000L)
        val samples = withContext(Dispatchers.IO) {
            AudioDecoder.decodeToFloatArray(
                context, uri,
                startMs = clip.inMs,
                maxDurationMs = decodeLimit
            )
        } ?: return "Audio decode failed"

        val mono = if (samples.channels == 1) samples.floats else {
            val n = samples.floats.size / samples.channels
            FloatArray(n) { i ->
                var sum = 0f
                for (c in 0 until samples.channels) {
                    sum += samples.floats[i * samples.channels + c]
                }
                sum / samples.channels
            }
        }

        val ranges = withContext(Dispatchers.IO) {
            RustEngine.silenceRanges(mono, samples.sampleRate, thresholdDb, minMs)
        } ?: return "Silence detection failed"

        val speed = clip.speed.toDouble().coerceAtLeast(0.01)
        val localRanges = ranges.mapNotNull { (startSec, endSec) ->
            val startSourceMs = (startSec * 1000.0).toLong() + samples.actualStartMs
            val endSourceMs = (endSec * 1000.0).toLong() + samples.actualStartMs
            val localStart = ((startSourceMs - clip.inMs) / speed).toLong()
            val localEnd = ((endSourceMs - clip.inMs) / speed).toLong()
            val cStart = localStart.coerceIn(0L, clip.durationMs)
            val cEnd = localEnd.coerceIn(0L, clip.durationMs)
            if (cEnd <= cStart) null else SilenceRange(cStart, cEnd)
        }

        silenceMarkers = silenceMarkers + (clipId to localRanges)

        return if (localRanges.isEmpty()) "No silence found"
        else "${localRanges.size} silence region(s) detected"
    }

    fun clearSilenceMarkers(clipId: Int) {
        silenceMarkers = silenceMarkers - clipId
    }

    fun removeSilence(clipId: Int): String {
        val clip = clips.firstOrNull { it.id == clipId } ?: return "Clip not found"
        val markers = silenceMarkers[clipId] ?: return "No markers"
        if (markers.isEmpty()) return "No silence to remove"

        val sortedMarkers = markers.sortedBy { it.localStartMs }
        val keepSegments = mutableListOf<Pair<Long, Long>>()
        var cursor = 0L
        for (m in sortedMarkers) {
            val s = m.localStartMs.coerceIn(0L, clip.durationMs)
            val e = m.localEndMs.coerceIn(0L, clip.durationMs)
            if (s > cursor) keepSegments.add(cursor to s)
            if (e > cursor) cursor = e
        }
        if (cursor < clip.durationMs) keepSegments.add(cursor to clip.durationMs)
        if (keepSegments.isEmpty()) return "All is silence"

        beginChange()

        val newClips = mutableListOf<Clip>()
        var timelineCursor = clip.startMs
        for ((i, seg) in keepSegments.withIndex()) {
            val (localStart, localEnd) = seg
            val segDuration = (localEnd - localStart).coerceAtLeast(MIN_CLIP_MS)
            val segInMs = clip.inMs + (localStart * clip.speed).toLong()
            val newClip = clip.copy(
                id = if (i == 0) clip.id else nextId++,
                name = if (i == 0) clip.name else "${clip.name.trimEnd('*')}*",
                startMs = timelineCursor,
                durationMs = segDuration,
                inMs = segInMs,
                fadeInMs = if (i == 0) clip.fadeInMs.coerceAtMost(segDuration / 2) else 0L,
                fadeOutMs = if (i == keepSegments.lastIndex) clip.fadeOutMs.coerceAtMost(segDuration / 2) else 0L,
                keyframes = emptyList()
            )
            newClips.add(newClip)
            timelineCursor += segDuration
        }

        val removedMs = clip.durationMs - newClips.sumOf { it.durationMs }
        val remaining = clips.filterNot { it.id == clip.id }
        val shifted = remaining.map {
            if (it.trackId == clip.trackId && it.startMs >= clip.endMs) {
                it.copy(startMs = (it.startMs - removedMs).coerceAtLeast(0L))
            } else it
        }

        clips = shifted + newClips
        silenceMarkers = silenceMarkers - clipId
        selectedId = newClips.firstOrNull()?.id
        status = "Removed ${sortedMarkers.size} silence region(s)"
        return status
    }

    // ── Ken Burns (Slide Show) — images-এ alternating zoom in/out ──
    fun applyKenBurnsToImages(
        trackId: String? = null,
        slideDurationMs: Long = 3000L,
        zoomScale: Float = 1.15f
    ): String {
        val targetTrack = trackId ?: activeTrackId
        val track = tracks.firstOrNull { it.id == targetTrack } ?: return "No track"
        if (track.category == TrackCategory.AUDIO) return "Not a video track"

        val imageClips = clips
            .filter { it.trackId == targetTrack }
            .filter { it.uri != null && it.textOverlay == null && it.sourceDurationMs == 0L && !it.isVideoOverlay }
            .sortedBy { it.startMs }

        if (imageClips.isEmpty()) return "No image clips on ${track.label}"

        beginChange()

        val zoom = zoomScale.coerceIn(1.02f, 1.50f)
        val dur = slideDurationMs.coerceIn(MIN_CLIP_MS, 60_000L)

        // Reposition image clips sequentially
        val baseStart = imageClips.first().startMs
        val reposition = mutableMapOf<Int, Long>()
        var cursor = baseStart
        imageClips.forEach { img ->
            reposition[img.id] = cursor
            cursor += dur
        }

        // Update positions & durations
        clips = clips.map { c ->
            val newStart = reposition[c.id]
            if (newStart != null) c.copy(startMs = newStart, durationMs = dur, keyframes = emptyList())
            else c
        }

        // Apply keyframes
        imageClips.forEachIndexed { idx, clip ->
            val isZoomIn = idx % 2 == 0
            val startScale = if (isZoomIn) 1.0f else zoom
            val endScale = if (isZoomIn) zoom else 1.0f
            editKeyframe(clip.id, 0L, snapshot = false) { kf -> kf.copy(scale = startScale) }
            editKeyframe(clip.id, dur, snapshot = false) { kf -> kf.copy(scale = endScale) }
        }

        status = "🎬 Ken Burns: ${imageClips.size} image(s), ${String.format(Locale.US, "%.1fs", dur / 1000f)} each"
        return status
    }

    fun isKenBurnsApplied(trackId: String): Boolean {
        val images = clips.filter {
            it.trackId == trackId && it.uri != null && it.textOverlay == null &&
                    it.sourceDurationMs == 0L && !it.isVideoOverlay
        }
        if (images.isEmpty()) return false
        return images.all { clip ->
            if (clip.keyframes.size < 2) return@all false
            val sorted = clip.keyframes.sortedBy { it.timeMs }
            val first = sorted.first()
            val last = sorted.last()
            first.timeMs == 0L &&
                    first.scale != last.scale &&
                    ((first.scale == 1.0f && last.scale > 1.0f) || (first.scale > 1.0f && last.scale == 1.0f))
        }
    }
}

@Composable
fun EditorState.rememberTenths(): State<Long> =
    remember(this) { derivedStateOf { playheadMs / 100L } }

fun EditorState.fmt(ms: Long): String {
    val m = ms / 60000
    val s = (ms / 1000) % 60
    val t = (ms % 1000) / 100
    return String.format(Locale.getDefault(), "%02d:%02d.%d", m, s, t)
}
