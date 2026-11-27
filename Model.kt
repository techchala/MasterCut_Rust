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

// ───────────────────────── Colors ─────────────────────────
internal val BgDark = Color(0xFF121212)
internal val PanelDark = Color(0xFF1A1A1A)
internal val BarDark = Color(0xFF1C1C1C)
internal val TrackBg = Color(0xFF111111)
internal val Accent = Color(0xFFFF4757)
internal val Stroke = Color(0xFF333333)
internal val TextDim = Color(0xFF888888)

// ───────────────────────── Aspect Ratio Definitions ─────────────────────────
enum class AspectRatio(val label: String, val ratio: Float, val iconW: Int, val iconH: Int) {
    RATIO_16_9("16:9", 16f / 9f, 28, 16),
    RATIO_9_16("9:16", 9f / 16f, 16, 28),
    RATIO_1_1("1:1", 1f, 20, 20),
    RATIO_4_3("4:3", 4f / 3f, 24, 18),
    RATIO_3_4("3:4", 3f / 4f, 18, 24),
    RATIO_4_5("4:5", 4f / 5f, 18, 22),
    RATIO_2_35_1("2.35:1", 2.35f, 30, 13)
}

// ───────────────────────── Data model ─────────────────────────
enum class TrackCategory { VIDEO, OVERLAY, AUDIO }

// ট্রান্সিশনের ধরন (ক্লিপের শুরু / শেষ / দুই ক্লিপের মাঝে বসে)
enum class TransitionType(val label: String, val icon: String) {
    NONE("None", "🚫"),
    FADE("Fade", "🌑"),
    FLASH("Flash", "⚡"),
    DISSOLVE("Dissolve", "🌫️"),
    ZOOM_IN("Zoom In", "🔍"),
    ZOOM_OUT("Zoom Out", "🔭"),
    SLIDE_LEFT("Slide Left", "⬅️"),
    SLIDE_RIGHT("Slide Right", "➡️"),
    SLIDE_UP("Slide Up", "⬆️"),
    SLIDE_DOWN("Slide Down", "⬇️")
}

// ট্রান্সিশন কোথায় বসবে
enum class TransTarget(val label: String) {
    START("Clip start"),
    END("Clip end"),
    BOTH("Start + End"),
    JOIN_PREV("Between ← prev"),
    JOIN_NEXT("Between next →")
}

// ওভারলে ক্লিপের Blend Mode (নিচের লেয়ারের সাথে মেশানোর ধরন)
enum class ClipBlend(val label: String, val mode: BlendMode) {
    NORMAL("Normal", BlendMode.SrcOver),
    MULTIPLY("Multiply", BlendMode.Multiply),
    SCREEN("Screen", BlendMode.Screen),
    OVERLAY("Overlay", BlendMode.Overlay),
    DARKEN("Darken", BlendMode.Darken),
    LIGHTEN("Lighten", BlendMode.Lighten),
    ADD("Add", BlendMode.Plus),
    SOFT_LIGHT("Soft light", BlendMode.Softlight),
    HARD_LIGHT("Hard light", BlendMode.Hardlight),
    DIFFERENCE("Difference", BlendMode.Difference)
}

data class TrackInfo(
    val id: String,
    val label: String,
    val category: TrackCategory,
    val color: Color,
    val isMuted: Boolean = false,
    val isLocked: Boolean = false,
    val isHidden: Boolean = false
)

// Blur / Mosaic এলাকা-ইফেক্টের ধরন (ওভারলে ট্র্যাকের একটি ক্লিপ; নিচের ভিডিওর ওপর কাজ করে)
enum class RegionFxType(val label: String, val mode: Int) {
    BLUR("Blur", 1),
    MOSAIC("Mosaic", 2),
    MOSAIC_BLUR("Mosaic+Blur", 3)
}

/** Built-in procedural overlay effects; no external PNG/MP4 assets are required. */
enum class OverlayFxType(val label: String) {
    OLD_FILM("Old Film"),
    SPARKLE("Sparkle"),
    LOVE("Love"),
    FLOWER("Flower"),
    LIGHT_LEAK("Light Leak"),
    BLUR("Blur"),
    MOSAIC("Mosaic"),
    PIXELATE("Pixelate")
}

// এলাকার ডিফল্ট মাপ — প্রিভিউ-উচ্চতার ভগ্নাংশ
internal const val REGION_W = 0.6f
internal const val REGION_H = 0.4f

data class Clip(
    val id: Int,
    val name: String,
    val trackId: String,
    val startMs: Long,
    val durationMs: Long,
    val uri: String? = null,
    val inMs: Long = 0L,
    val textOverlay: String? = null,
    val isVideoOverlay: Boolean = false,
    val scale: Float = 1.0f,
    val rotation: Float = 0f,
    // offsetX / offsetY এখন প্রিভিউ-উচ্চতার (preview height) ভগ্নাংশ। px নয়।
    // এতে প্রিভিউ ছোট-বড় হলেও (টাইমলাইন লুকালে) এক্সপোর্টে পজিশন একই থাকে।
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val volume: Float = 1.0f,
    val opacity: Float = 1.0f,
    val fadeInMs: Long = 0L,
    val fadeOutMs: Long = 0L,
    val transIn: TransitionType = TransitionType.NONE,
    val transInMs: Long = 700L,
    val transOut: TransitionType = TransitionType.NONE,
    val transOutMs: Long = 700L,
    val adj: Adjust = Adjust(),
    val filter: FilterPreset = FilterPreset.NONE,
    val textStyle: TextStyleSpec = TextStyleSpec(),
    // প্লেব্যাক গতি (0.25x..4x)। durationMs = টাইমলাইনে ক্লিপের দৈর্ঘ্য; সোর্সের ব্যবহৃত অংশ = durationMs * speed
    val speed: Float = 1f,
    val blend: ClipBlend = ClipBlend.NORMAL,
    // সোর্স ফাইলের আসল দৈর্ঘ্য (ms)। ভিডিও/অডিও ক্লিপের জন্য > 0; ছবি/টেক্সটে 0 (সীমাহীন)
    val sourceDurationMs: Long = 0L,
    // ফাইল খুঁজে না পেলে true (সেভ হয় না; প্রতিবার লোডের সময় আবার যাচাই হয়)
    val missing: Boolean = false,
    // true হলে প্রিভিউতে সরানো / স্কেল / রোটেশন বন্ধ
    val locked: Boolean = false,
    // ফ্রি-ফর্ম স্কেল: উচ্চতার অতিরিক্ত গুণক (প্রস্থ = scale, উচ্চতা = scale * stretchY)
    val stretchY: Float = 1f,
    val regionFx: RegionFxType? = null,
    val regionStrength: Float = 0.5f,
    val overlayFx: OverlayFxType? = null,
    // সময়ের সাথে zoom/position/opacity (ক্লিপের শুরু থেকে ms); খালি = কোনো অ্যানিমেশন নেই
    val keyframes: List<Keyframe> = emptyList()
) {
    val endMs: Long get() = startMs + durationMs
    /** সোর্স ফাইলের যতটা অংশ এই ক্লিপে ব্যবহার হচ্ছে (ms) */
    val sourceSpanMs: Long get() = Math.round(durationMs.toDouble() * speed)
    /** সোর্স-দৈর্ঘ্য জানা থাকলে এই গতিতে ক্লিপ সর্বোচ্চ কত ms লম্বা হতে পারে */
    fun maxDurationAt(spd: Float): Long =
        if (sourceDurationMs > 0L) Math.round((sourceDurationMs - inMs).coerceAtLeast(0L).toDouble() / spd).coerceAtLeast(MIN_CLIP_MS)
        else Long.MAX_VALUE
    val maxDurationMs: Long get() = maxDurationAt(speed)
    /** বাঁ দিকে বাড়াতে গেলে সোর্সের শুরু (inMs) পর্যন্তই যাওয়া যায় — টাইমলাইনের ms এ */
    val maxLeftExtendMs: Long
        get() = if (sourceDurationMs > 0L) Math.round(inMs.toDouble() / speed) else Long.MAX_VALUE
}

internal const val MIN_CLIP_MS = 300L
internal const val MIN_SPEED = 0.25f
internal const val MAX_SPEED = 4f
internal val SPEED_STEPS = listOf(0.25f, 0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f, 3f, 4f)

internal fun speedLabel(s: Float): String =
    if (s == s.toInt().toFloat()) "${s.toInt()}x" else "${s}x"

/** টাইমলাইনের playhead → ক্লিপের সোর্স-পজিশন (inMs থেকে মাপা), গতি ধরে */
internal fun srcPosMs(c: Clip, playheadMs: Long): Long =
    Math.round((playheadMs - c.startMs).coerceAtLeast(0L).toDouble() * c.speed)
internal const val BASE_DP_PER_SEC = 60f
internal const val MIN_GAP_MS = 50L
internal const val SNAP_DP = 12f
// আগের 0.3f সীমার বদলে অনেক বেশি zoom-out করার সুযোগ
// 0.001f পর্যন্ত timeline ছোট করা যাবে; pinch gesture দিয়ে ধীরে ধীরে নিয়ন্ত্রণ করুন।
internal const val MIN_ZOOM = 0.04f
internal const val ZOOM_STEP = 0.12f
internal const val MAX_ZOOM = 6f
internal const val MAX_TIMELINE_DP = 30000f
internal const val MAX_UNDO = 50

// ওভারলে আইটেমের সাইজ — প্রিভিউ ও এক্সপোর্ট দুই জায়গায় একই অনুপাত (প্রিভিউ-উচ্চতার ভগ্নাংশ)
internal const val IMG_BOX = 0.5f
internal const val VID_W = 0.8f
internal const val VID_H = 0.45f
internal const val TEXT_SIZE = 0.09f
internal const val TEXT_PAD_H = 0.045f
internal const val TEXT_PAD_V = 0.022f
internal const val TEXT_RADIUS = 0.025f

internal val FADE_STEPS = listOf(0L, 500L, 1000L, 2000L)

data class Gap(val trackId: String, val startMs: Long, val endMs: Long) {
    val durationMs: Long get() = endMs - startMs
}

internal fun defaultTracks() = listOf(
    TrackInfo("V1", "Video 1", TrackCategory.VIDEO, Color(0xFFFF4757)),
    TrackInfo("FX1", "Overlay FX", TrackCategory.OVERLAY, Color(0xFF9B59B6)),
    TrackInfo("O1", "Overlay 1", TrackCategory.OVERLAY, Color(0xFF2ED573)),
    TrackInfo("A1", "Audio 1", TrackCategory.AUDIO, Color(0xFF1E90FF))
)

internal fun shiftAfter(list: List<Clip>, trackId: String, fromMs: Long, byMs: Long): List<Clip> =
    list.map {
        if (it.trackId == trackId && it.startMs >= fromMs) it.copy(startMs = (it.startMs - byMs).coerceAtLeast(0L)) else it
    }

internal fun resolveStart(
    snapPoints: List<Long>,
    blockers: List<Clip>,
    durationMs: Long,
    rawStartMs: Long,
    snapMs: Long
): Long {
    var start = rawStartMs.coerceAtLeast(0L)

    var bestStart = start
    var bestDist = snapMs + 1
    for (p in snapPoints) {
        val dStart = abs(start - p)
        if (dStart < bestDist) { bestDist = dStart; bestStart = p }
        val dEnd = abs(start + durationMs - p)
        if (dEnd < bestDist) { bestDist = dEnd; bestStart = p - durationMs }
    }
    if (bestDist <= snapMs) start = bestStart.coerceAtLeast(0L)

    fun overlaps(s: Long) = blockers.any { s < it.endMs && s + durationMs > it.startMs }

    if (overlaps(start)) {
        val candidates = buildList {
            add(0L)
            blockers.forEach { add(it.endMs); add(it.startMs - durationMs) }
        }.filter { it >= 0L && !overlaps(it) }
        start = candidates.minByOrNull { abs(it - rawStartMs) } ?: start
    }
    return start
}

internal fun fadeGain(c: Clip, posMs: Long): Float {
    var g = 1f
    if (c.fadeInMs > 0 && posMs < c.fadeInMs) {
        g = minOf(g, posMs.coerceAtLeast(0L) / c.fadeInMs.toFloat())
    }
    val remain = c.durationMs - posMs
    if (c.fadeOutMs > 0 && remain < c.fadeOutMs) {
        g = minOf(g, remain.coerceAtLeast(0L) / c.fadeOutMs.toFloat())
    }
    return g
}
