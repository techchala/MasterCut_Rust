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

// ───────────────────────── Transitions (math) ─────────────────────────
internal const val FX_PANEL = "FX / Transition"
internal const val FX_ADJUST_PANEL = "FX / Adjust"
internal const val FX_FILTER_PANEL = "FX / Filter"
internal const val FX_TEXT_PANEL = "FX / Text"
internal const val FX_VIDEO_PANEL = "FX / Video"
internal const val FX_OVERLAY_PANEL = "FX / Overlay"
internal const val FX_KEY_PANEL = "FX / Keyframe"
internal const val TRANS_DEFAULT_MS = 700L
internal const val ADJ_MS = 150L              // দুই ক্লিপ "লাগোয়া" ধরার সীমা
internal const val JUNCTION_PICK_MS = 800L    // প্লেহেড কাটার বিন্দুর কাছে আছে কিনা

/** একটি মুহূর্তে ট্রান্সিশনের প্রভাব। প্রিভিউ ও এক্সপোর্ট দুই জায়গায় একই হিসাব। */
internal class TransFx(
    val darken: Float = 0f,   // 0..1 — কালো দিয়ে ঢাকা
    val whiten: Float = 0f,   // 0..1 — সাদা দিয়ে ঢাকা
    val scale: Float = 1f,
    val tx: Float = 0f,       // ফ্রেম-প্রস্থের ভগ্নাংশ (ডানে +)
    val ty: Float = 0f        // ফ্রেম-উচ্চতার ভগ্নাংশ (নিচে +)
) {
    val isIdentity: Boolean
        get() = darken == 0f && whiten == 0f && scale == 1f && tx == 0f && ty == 0f
}

internal val NO_FX = TransFx()

/** p: 0 = পুরো লুকানো অবস্থা, 1 = স্বাভাবিক। intro = ক্লিপের শুরুতে বসানো। */
internal fun fxFor(type: TransitionType, p: Float, intro: Boolean): TransFx {
    val q = p.coerceIn(0f, 1f)
    if (q >= 1f) return NO_FX
    val e = q * q * (3f - 2f * q)   // smoothstep
    val away = 1f - e
    return when (type) {
        TransitionType.NONE -> NO_FX
        TransitionType.FADE -> TransFx(darken = 1f - q)
        TransitionType.FLASH -> TransFx(whiten = 1f - q)
        TransitionType.DISSOLVE -> TransFx(darken = away)
        TransitionType.ZOOM_IN -> TransFx(scale = 0.15f + 0.85f * e)
        TransitionType.ZOOM_OUT -> TransFx(scale = 1f + 1.5f * away, darken = 1f - q)
        TransitionType.SLIDE_LEFT -> TransFx(tx = if (intro) away else -away)
        TransitionType.SLIDE_RIGHT -> TransFx(tx = if (intro) -away else away)
        TransitionType.SLIDE_UP -> TransFx(ty = if (intro) away else -away)
        TransitionType.SLIDE_DOWN -> TransFx(ty = if (intro) -away else away)
    }
}

/** localMs = ক্লিপের শুরু থেকে কত মিলিসেকেন্ড পেরিয়েছে */
internal fun clipFx(c: Clip, localMs: Long): TransFx {
    var best = NO_FX
    var bestP = 1f
    if (c.transIn != TransitionType.NONE) {
        val d = minOf(c.transInMs, c.durationMs / 2)
        if (d > 0L && localMs < d) {
            val p = localMs.coerceAtLeast(0L) / d.toFloat()
            if (p < bestP) { bestP = p; best = fxFor(c.transIn, p, true) }
        }
    }
    if (c.transOut != TransitionType.NONE) {
        val d = minOf(c.transOutMs, c.durationMs / 2)
        val remain = c.durationMs - localMs
        if (d > 0L && remain < d) {
            val p = remain.coerceAtLeast(0L) / d.toFloat()
            if (p < bestP) { bestP = p; best = fxFor(c.transOut, p, false) }
        }
    }
    // Keyframe (zoom / position / opacity): ট্রান্সিশনের প্রভাবের সাথে মিশে যায়
    if (c.keyframes.isNotEmpty()) {
        val k = kfEval(c.keyframes, localMs)
        if (k != null) best = composeKeyframe(best, k)
    }
    return best
}

/** OverlaySettings-এর অ্যাঙ্কর ±1 এর বেশি হতে পারে না; বাকিটা ওভারলে-অ্যাঙ্করে ভাগ করা হয়। */
internal class Anchor(val bg: Float, val ov: Float)

internal fun splitAnchor(total: Float, half: Float): Anchor {
    val bg = total.coerceIn(-1f, 1f)
    val ov = if (half > 0.0001f) ((bg - total) / half).coerceIn(-1f, 1f) else 0f
    return Anchor(bg, ov)
}

/** পুরো-ফ্রেম ইমেজ/টেক্সট ওভারলের জন্য ট্রান্সিশন সেটিংস */
@OptIn(UnstableApi::class)
internal fun staticFxSettings(fx: TransFx, opacity: Float = 1f, cx: Float = 0f, cy: Float = 0f): OverlaySettings {
    val a = ((1f - fx.darken) * (1f - fx.whiten) * opacity).coerceIn(0f, 1f)
    // পুরো-ফ্রেম বিটম্যাপ ফ্রেমের কেন্দ্র ধরে স্কেল হয়; প্রিভিউতে ওভারলে নিজের কেন্দ্র (cx, cy = NDC) ধরে স্কেল হয় — তাই ফারাকটা সরণ দিয়ে মেটানো
    val ax = splitAnchor(fx.tx * 2f + (1f - fx.scale) * cx, fx.scale)
    val ay = splitAnchor(-fx.ty * 2f + (1f - fx.scale) * cy, fx.scale)
    return StaticOverlaySettings.Builder()
        .setAlphaScale(a)
        .setScale(fx.scale, fx.scale)
        .setBackgroundFrameAnchor(ax.bg, ay.bg)
        .setOverlayFrameAnchor(ax.ov, ay.ov)
        .build()
}
