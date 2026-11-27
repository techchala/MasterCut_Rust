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

// ───────────────────────── Adjustments (colour) ─────────────────────────
/** প্রতিটি মান -1..1 (0 = অপরিবর্তিত) */
data class Adjust(
    val brightness: Float = 0f,
    val contrast: Float = 0f,
    val saturation: Float = 0f,
    val temperature: Float = 0f,   // White balance: − ঠান্ডা (নীল), + গরম (হলুদ)
    val tint: Float = 0f,          // − সবুজ, + ম্যাজেন্টা
    val hue: Float = 0f,           // ±180°
    val vignette: Float = 0f,     // 0..1 — কোণা কালো
    val sharpen: Float = 0f,      // 0..1 — ধার বাড়ানো
    val grain: Float = 0f,        // 0..1 — মিহি ডিজিটাল দানা
    val filmGrain: Float = 0f,    // 0..1 — বড়, নরম ফিল্মের দানা
    val look: Look? = null,       // প্রো লুক (3D LUT) — ফিল্টার থেকে আসে
    val filterMix: Float = 1f     // ফিল্টারের তীব্রতা 0..1 (ক্লিপের নিজের Adjust-এ বসে; 1 = পুরো)
) {
    val colorDefault: Boolean
        get() = brightness == 0f && contrast == 0f && saturation == 0f &&
                temperature == 0f && tint == 0f && hue == 0f
    val fxDefault: Boolean
        get() = vignette == 0f && sharpen == 0f && grain == 0f && filmGrain == 0f
    val isDefault: Boolean
        get() = colorDefault && fxDefault && look == null && filterMix == 1f
}

// ───────────────────────── Filter presets ─────────────────────────
// ফিল্টার = তৈরি করা Adjust মানের সেট। ক্লিপের নিজের Adjust-এর সাথে যোগ হয়ে একসাথে কাজ করে (combineAdjust)।
enum class FilterPreset(val label: String, val icon: String, val adjust: Adjust) {
    NONE("None", "🚫", Adjust()),
    VINTAGE(
        "Vintage", "📷",
        Adjust(temperature = 0.35f, saturation = -0.25f, contrast = 0.08f, tint = 0.05f, vignette = 0.30f, filmGrain = 0.30f)
    ),
    CINEMATIC(
        "Cinematic", "🎬",
        Adjust(contrast = 0.30f, saturation = -0.20f, temperature = -0.20f, tint = -0.08f, vignette = 0.20f)
    ),
    B_AND_W("B&W", "⚫", Adjust(saturation = -1f, contrast = 0.15f)),
    WARM("Warm", "☀️", Adjust(temperature = 0.45f, saturation = 0.05f)),
    COOL("Cool", "❄️", Adjust(temperature = -0.45f, saturation = 0.05f)),
    FADE("Fade", "🌫️", Adjust(contrast = -0.30f, brightness = 0.10f, saturation = -0.15f)),
    VIVID("Vivid", "🌈", Adjust(saturation = 0.50f, contrast = 0.25f)),
    SEPIA("Sepia", "🟤", Adjust(temperature = 0.55f, saturation = -0.70f, contrast = 0.05f, brightness = 0.02f)),
    NOIR("Noir", "🖤", Adjust(saturation = -1f, contrast = 0.50f, brightness = -0.05f, vignette = 0.60f)),
    DREAMY("Dreamy", "✨", Adjust(brightness = 0.12f, contrast = -0.20f, saturation = 0.10f, grain = 0.15f)),
    RETRO("Retro", "📼", Adjust(temperature = 0.30f, saturation = -0.30f, contrast = 0.10f, filmGrain = 0.40f)),

    // ── প্রো লুক (3D LUT) ──
    TEAL_ORANGE("Teal Org", "🔶", Adjust(look = Looks.TEAL_ORANGE)),
    GOLDEN_HOUR("Golden", "🌇", Adjust(look = Looks.GOLDEN_HOUR)),
    PORTRA("Portra", "🍑", Adjust(look = Looks.PORTRA)),
    VELVIA("Velvia", "🌺", Adjust(look = Looks.VELVIA)),
    MATTE_FILM("Matte", "🎞️", Adjust(look = Looks.MATTE_FILM)),
    BLEACH_BYPASS("Bleach", "⚙️", Adjust(look = Looks.BLEACH_BYPASS)),
    MOODY_BLUE("Moody", "🌌", Adjust(look = Looks.MOODY_BLUE)),
    COLD_STEEL("Steel", "🔷", Adjust(look = Looks.COLD_STEEL)),
    CLEAN_BRIGHT("Bright", "🔆", Adjust(look = Looks.CLEAN_BRIGHT)),
    PASTEL_DREAM("Pastel", "🍬", Adjust(look = Looks.PASTEL_DREAM)),
    VINTAGE_70S("70s", "📻", Adjust(look = Looks.VINTAGE_70S)),
    SILVER_BW("Silver", "🥈", Adjust(look = Looks.SILVER_BW)),
    CYBERPUNK("Cyber", "🌃", Adjust(look = Looks.CYBERPUNK))
}

/** ফিল্টার + ক্লিপের নিজস্ব Adjust: মানগুলো যোগ করে সীমার ভেতরে রাখা। প্রিভিউ ও এক্সপোর্ট দুই জায়গায় এটাই ব্যবহার হয়। */
internal fun combineAdjust(a: Adjust, b: Adjust): Adjust {
    if (a.isDefault) return b
    if (b.isDefault) return a
    // ফিল্টারের (a) তীব্রতা ক্লিপের filterMix (b) দিয়ে কমানো; LUT-এর মিশ্রণও এই মানেই হয়
    val t = b.filterMix.coerceIn(0f, 1f)
    val s = if (t == 1f) a else scaleAdjust(a, t)
    return Adjust(
        brightness = (s.brightness + b.brightness).coerceIn(-1f, 1f),
        contrast = (s.contrast + b.contrast).coerceIn(-1f, 1f),
        saturation = (s.saturation + b.saturation).coerceIn(-1f, 1f),
        temperature = (s.temperature + b.temperature).coerceIn(-1f, 1f),
        tint = (s.tint + b.tint).coerceIn(-1f, 1f),
        hue = (s.hue + b.hue).coerceIn(-1f, 1f),
        vignette = (s.vignette + b.vignette).coerceIn(0f, 1f),
        sharpen = (s.sharpen + b.sharpen).coerceIn(0f, 1f),
        grain = (s.grain + b.grain).coerceIn(0f, 1f),
        filmGrain = (s.filmGrain + b.filmGrain).coerceIn(0f, 1f),
        look = b.look ?: s.look,
        filterMix = t
    )
}

/** ফিল্টারের সব মান t গুণ (0..1) কমানো; Look (LUT) আলাদা, তার মিশ্রণ filterMix দিয়ে হয় */
internal fun scaleAdjust(a: Adjust, t: Float): Adjust = a.copy(
    brightness = a.brightness * t,
    contrast = a.contrast * t,
    saturation = a.saturation * t,
    temperature = a.temperature * t,
    tint = a.tint * t,
    hue = a.hue * t,
    vignette = a.vignette * t,
    sharpen = a.sharpen * t,
    grain = a.grain * t,
    filmGrain = a.filmGrain * t
)

// ───────────────────────── Text style ─────────────────────────
// টেক্সট ওভারলের চেহারার সব প্রপার্টি এখানে। প্রিভিউ (StyledTextOverlay) ও এক্সপোর্ট (renderOverlayBitmap)
// দুটোই এই একই ডেটা ও একই TextPx হিসাব থেকে আঁকে, তাই দুই জায়গায় মিলে যায়।
enum class TextFont(val label: String, val family: FontFamily, val face: String) {
    SANS("Sans", FontFamily.SansSerif, "sans-serif"),
    SERIF("Serif", FontFamily.Serif, "serif"),
    MONO("Mono", FontFamily.Monospace, "monospace"),
    SCRIPT("Script", FontFamily.Cursive, "cursive")
}

data class TextStyleSpec(
    val font: TextFont = TextFont.SANS,
    val customFont: String? = null,       // ইউজারের যোগ করা ফন্ট ফাইলের নাম (filesDir/fonts); থাকলে এটাই ব্যবহার হয়
    val size: Float = 1f,                 // ডিফল্ট আকারের গুণক (0.4..2.5)
    val color: Int = 0xFFFFFFFF.toInt(),
    val bold: Boolean = true,
    val italic: Boolean = false,
    val underline: Boolean = false,
    val spacing: Float = 0f,              // অক্ষরের ফাঁক, em এককে (-0.05..0.5)
    val shadow: Boolean = false,
    val shadowColor: Int = 0xFF000000.toInt(),
    val shadowBlur: Float = 0.4f,         // 0..1
    val shadowDx: Float = 0.3f,           // -1..1
    val shadowDy: Float = 0.3f,           // -1..1
    val outline: Boolean = false,
    val outlineColor: Int = 0xFF000000.toInt(),
    val outlineWidth: Float = 0.4f,       // 0..1
    val bg: Boolean = true,
    val bgColor: Int = 0xFF000000.toInt(),
    val bgAlpha: Float = 0.6f,            // ডিফল্ট 0.6 = আগের 0x99
    val bgRadius: Float = 1f              // কোণের গোলতা গুণক (0..4)
)
