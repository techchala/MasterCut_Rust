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

// ───────────────────────── Custom fonts (.ttf / .otf) ─────────────────────────
// ইউজারের বাছাই করা ফন্ট অ্যাপের ভেতরে (filesDir/fonts) কপি হয়; প্রিভিউ ও এক্সপোর্ট দুটোই একই Typeface ব্যবহার করে।
internal object CustomFonts {
    private val typefaces = ConcurrentHashMap<String, Typeface>()
    private val families = ConcurrentHashMap<String, FontFamily>()

    private fun dir(context: Context) = File(context.filesDir, "fonts").apply { mkdirs() }

    fun list(context: Context): List<String> =
        dir(context).listFiles { f -> f.isFile && f.extension.lowercase() in setOf("ttf", "otf") }
            ?.map { it.name }?.sorted() ?: emptyList()

    fun label(name: String): String = name.substringBeforeLast('.').replace('_', ' ')

    fun typeface(context: Context, name: String): Typeface? {
        typefaces[name]?.let { return it }
        val f = File(dir(context), name)
        if (!f.exists()) return null
        return try {
            Typeface.createFromFile(f).also { typefaces[name] = it }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun family(context: Context, name: String): FontFamily? {
        families[name]?.let { return it }
        val tf = typeface(context, name) ?: return null
        return FontFamily(tf).also { families[name] = it }
    }

    fun delete(context: Context, name: String) {
        try {
            File(dir(context), name).delete()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        typefaces.remove(name)
        families.remove(name)
    }

    /** সফল হলে (ফাইলের নাম, null), ব্যর্থ হলে (null, কারণ) */
    fun import(context: Context, uri: Uri): Pair<String?, String?> {
        return try {
            var display: String? = null
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) display = c.getString(0)
            }
            val raw = display ?: uri.lastPathSegment ?: "font.ttf"
            val ext = raw.substringAfterLast('.', "").lowercase()
            if (ext != "ttf" && ext != "otf") return null to "Please choose a .ttf or .otf font file"

            val safe = raw.replace(Regex("[^A-Za-z0-9._-]"), "_").takeLast(60)
            val folder = dir(context)
            val tmp = File(folder, "$safe.tmp")
            val input = context.contentResolver.openInputStream(uri) ?: return null to "Could not read this file"
            input.use { i -> tmp.outputStream().use { o -> i.copyTo(o) } }

            // হেডার দেখে সত্যিকারের ফন্ট কিনা যাচাই (TrueType / OpenType)
            val head = ByteArray(4)
            tmp.inputStream().use { it.read(head) }
            val magic = String(head, Charsets.ISO_8859_1)
            val isTrueType = head[0] == 0.toByte() && head[1] == 1.toByte() && head[2] == 0.toByte() && head[3] == 0.toByte()
            if (!(isTrueType || magic == "OTTO" || magic == "true")) {
                tmp.delete()
                return null to "This file is not a valid font"
            }

            val dest = File(folder, safe)
            if (dest.exists()) dest.delete()
            if (!tmp.renameTo(dest)) {
                tmp.copyTo(dest, overwrite = true)
                tmp.delete()
            }
            typefaces.remove(safe)
            families.remove(safe)
            if (typeface(context, safe) == null) {
                dest.delete()
                return null to "Android could not load this font"
            }
            safe to null
        } catch (e: Exception) {
            e.printStackTrace()
            null to "Font import failed"
        }
    }
}

/** TextStyleSpec থেকে পিক্সেল মান — unit = প্রিভিউ/আউটপুট ফ্রেমের উচ্চতা। প্রিভিউ ও এক্সপোর্ট একই ফাংশন ব্যবহার করে। */
internal class TextPx(s: TextStyleSpec, unit: Float) {
    val font = TEXT_SIZE * unit * s.size
    val padH = TEXT_PAD_H * unit * s.size
    val padV = TEXT_PAD_V * unit * s.size
    val radius = TEXT_RADIUS * unit * s.size * s.bgRadius
    val blur = (s.shadowBlur * 0.03f * unit).coerceAtLeast(0.5f)
    val dx = s.shadowDx * 0.02f * unit
    val dy = s.shadowDy * 0.02f * unit
    val stroke = (s.outlineWidth * 0.012f * unit).coerceAtLeast(0.5f)
    val bgArgb: Int = ((s.bgAlpha.coerceIn(0f, 1f) * 255f).roundToInt() shl 24) or (s.bgColor and 0xFFFFFF)
}

internal fun textStyleToJson(s: TextStyleSpec): JSONObject = JSONObject().apply {
    put("font", s.font.name)
    if (s.customFont != null) put("customFont", s.customFont)
    put("size", s.size.toDouble())
    put("color", s.color)
    put("bold", s.bold)
    put("italic", s.italic)
    put("underline", s.underline)
    put("spacing", s.spacing.toDouble())
    put("shadow", s.shadow)
    put("shadowColor", s.shadowColor)
    put("shadowBlur", s.shadowBlur.toDouble())
    put("shadowDx", s.shadowDx.toDouble())
    put("shadowDy", s.shadowDy.toDouble())
    put("outline", s.outline)
    put("outlineColor", s.outlineColor)
    put("outlineWidth", s.outlineWidth.toDouble())
    put("bg", s.bg)
    put("bgColor", s.bgColor)
    put("bgAlpha", s.bgAlpha.toDouble())
    put("bgRadius", s.bgRadius.toDouble())
}

internal fun textStyleFromJson(o: JSONObject): TextStyleSpec {
    val d = TextStyleSpec()
    val fontName = o.optString("font", d.font.name)
    return TextStyleSpec(
        font = TextFont.entries.firstOrNull { it.name == fontName } ?: d.font,
        customFont = o.optString("customFont", "").takeIf { it.isNotEmpty() },
        size = o.optDouble("size", d.size.toDouble()).toFloat(),
        color = o.optInt("color", d.color),
        bold = o.optBoolean("bold", d.bold),
        italic = o.optBoolean("italic", d.italic),
        underline = o.optBoolean("underline", d.underline),
        spacing = o.optDouble("spacing", d.spacing.toDouble()).toFloat(),
        shadow = o.optBoolean("shadow", d.shadow),
        shadowColor = o.optInt("shadowColor", d.shadowColor),
        shadowBlur = o.optDouble("shadowBlur", d.shadowBlur.toDouble()).toFloat(),
        shadowDx = o.optDouble("shadowDx", d.shadowDx.toDouble()).toFloat(),
        shadowDy = o.optDouble("shadowDy", d.shadowDy.toDouble()).toFloat(),
        outline = o.optBoolean("outline", d.outline),
        outlineColor = o.optInt("outlineColor", d.outlineColor),
        outlineWidth = o.optDouble("outlineWidth", d.outlineWidth.toDouble()).toFloat(),
        bg = o.optBoolean("bg", d.bg),
        bgColor = o.optInt("bgColor", d.bgColor),
        bgAlpha = o.optDouble("bgAlpha", d.bgAlpha.toDouble()).toFloat(),
        bgRadius = o.optDouble("bgRadius", d.bgRadius.toDouble()).toFloat()
    )
}

internal val ADJ_IDENTITY_4x4 = floatArrayOf(
    1f, 0f, 0f, 0f,
    0f, 1f, 0f, 0f,
    0f, 0f, 1f, 0f,
    0f, 0f, 0f, 1f
)

/** 4x5 (সারি-মেজর) ম্যাট্রিক্স গুণ: প্রথমে b, তারপর a */
internal fun mulColor(a: FloatArray, b: FloatArray): FloatArray {
    val r = FloatArray(20)
    for (i in 0 until 4) {
        for (j in 0 until 5) {
            var sum = 0f
            for (k in 0 until 4) sum += a[i * 5 + k] * b[k * 5 + j]
            if (j == 4) sum += a[i * 5 + 4]
            r[i * 5 + j] = sum
        }
    }
    return r
}

internal fun colorIdentity() = floatArrayOf(
    1f, 0f, 0f, 0f, 0f,
    0f, 1f, 0f, 0f, 0f,
    0f, 0f, 1f, 0f, 0f,
    0f, 0f, 0f, 1f, 0f
)

/** Adjust → RgbMatrix-এর 4x4 (কলাম-মেজর, শেষ কলামে ধ্রুবক) অ্যারে। প্রিভিউ ও এক্সপোর্ট দুই জায়গাতেই এটাই ব্যবহার হয়। */
internal fun buildAdjust4x5(a: Adjust): FloatArray {
    if (a.colorDefault) return colorIdentity()

    // হোয়াইট ব্যালান্স (temperature) + tint
    val wb = colorIdentity().also {
        it[0] = 1f + 0.30f * a.temperature + 0.08f * a.tint     // R
        it[6] = 1f - 0.25f * a.tint                              // G
        it[12] = 1f - 0.30f * a.temperature + 0.08f * a.tint    // B
    }

    // hue
    val rad = Math.toRadians((a.hue * 180f).toDouble())
    val cs = cos(rad).toFloat()
    val sn = sin(rad).toFloat()
    val lr = 0.213f; val lg = 0.715f; val lb = 0.072f
    val hue = floatArrayOf(
        lr + cs * (1 - lr) + sn * (-lr), lg + cs * (-lg) + sn * (-lg), lb + cs * (-lb) + sn * (1 - lb), 0f, 0f,
        lr + cs * (-lr) + sn * 0.143f, lg + cs * (1 - lg) + sn * 0.140f, lb + cs * (-lb) + sn * (-0.283f), 0f, 0f,
        lr + cs * (-lr) + sn * (-(1 - lr)), lg + cs * (-lg) + sn * lg, lb + cs * (1 - lb) + sn * lb, 0f, 0f,
        0f, 0f, 0f, 1f, 0f
    )

    // saturation
    val sat = 1f + a.saturation
    val ir = (1 - sat) * 0.2126f
    val ig = (1 - sat) * 0.7152f
    val ib = (1 - sat) * 0.0722f
    val satM = floatArrayOf(
        ir + sat, ig, ib, 0f, 0f,
        ir, ig + sat, ib, 0f, 0f,
        ir, ig, ib + sat, 0f, 0f,
        0f, 0f, 0f, 1f, 0f
    )

    // contrast (0.5 কে কেন্দ্র ধরে)
    val k = 1f + 0.8f * a.contrast
    val off = 0.5f * (1f - k)
    val con = floatArrayOf(
        k, 0f, 0f, 0f, off,
        0f, k, 0f, 0f, off,
        0f, 0f, k, 0f, off,
        0f, 0f, 0f, 1f, 0f
    )

    // brightness
    val br = 0.4f * a.brightness
    val bri = floatArrayOf(
        1f, 0f, 0f, 0f, br,
        0f, 1f, 0f, 0f, br,
        0f, 0f, 1f, 0f, br,
        0f, 0f, 0f, 1f, 0f
    )

    // wb → hue → saturation → contrast → brightness
    return mulColor(bri, mulColor(con, mulColor(satM, mulColor(hue, wb))))
}

/** এক্সপোর্টের RgbMatrix: 4x4 কলাম-মেজর */
internal fun buildAdjustMatrix(a: Adjust): FloatArray {
    if (a.colorDefault) return ADJ_IDENTITY_4x4
    val m = buildAdjust4x5(a)

    val out = FloatArray(16)
    for (i in 0 until 4) {
        for (j in 0 until 3) out[j * 4 + i] = m[i * 5 + j]
        out[12 + i] = m[i * 5 + 3] + m[i * 5 + 4]   // আলফা (=1) ধরে ধ্রুবক যোগ
    }
    return out
}

/** প্রিভিউর Compose ColorFilter: 4x5 সারি-মেজর, ধ্রুবক অংশ 0..255 স্কেলে (Android ColorMatrix-এর নিয়ম) */
internal fun buildAdjustColorMatrix(a: Adjust): FloatArray {
    val m = buildAdjust4x5(a).copyOf()
    for (r in 0 until 4) m[r * 5 + 4] = m[r * 5 + 4] * 255f
    return m
}
