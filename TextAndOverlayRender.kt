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

// ───────────────────────── Styled text (preview) ─────────────────────────
// renderOverlayBitmap()-এর সাথে একই TextStyleSpec / TextPx ব্যবহার করে।
@Composable
internal fun StyledTextOverlay(text: String, spec: TextStyleSpec, unit: Float) {
    val density = LocalDensity.current
    val context = LocalContext.current
    val family = remember(spec.font, spec.customFont) {
        spec.customFont?.let { CustomFonts.family(context, it) } ?: spec.font.family
    }
    val px = remember(spec, unit) { TextPx(spec, unit) }
    val shadowObj = if (spec.shadow) Shadow(Color(spec.shadowColor), Offset(px.dx, px.dy), px.blur) else null
    val base = TextStyle(
        fontFamily = family,
        fontWeight = if (spec.bold) FontWeight.Bold else FontWeight.Normal,
        fontStyle = if (spec.italic) FontStyle.Italic else FontStyle.Normal,
        letterSpacing = spec.spacing.em,
        fontSize = with(density) { px.font.toSp() }
    )
    val bgMod = if (spec.bg) {
        Modifier.background(Color(px.bgArgb), RoundedCornerShape(with(density) { px.radius.toDp() }))
    } else Modifier
    Box(
        modifier = bgMod.padding(
            horizontal = with(density) { px.padH.toDp() },
            vertical = with(density) { px.padV.toDp() }
        )
    ) {
        if (spec.outline) {
            Text(
                text = text,
                style = base.copy(
                    color = Color(spec.outlineColor),
                    drawStyle = DrawStroke(width = px.stroke, join = StrokeJoin.Round),
                    shadow = shadowObj
                ),
                maxLines = 1,
                softWrap = false
            )
        }
        Text(
            text = text,
            style = base.copy(
                color = Color(spec.color),
                textDecoration = if (spec.underline) TextDecoration.Underline else null,
                shadow = if (spec.outline) null else shadowObj
            ),
            maxLines = 1,
            softWrap = false
        )
    }
}

// Procedural overlay renderer shared by offline export. It draws directly into a transparent bitmap.
internal fun drawOverlayFxBitmap(canvas: AndroidCanvas, type: OverlayFxType?, w: Float, h: Float) {
    if (type == null) return
    fun paint(color: Long, width: Float = 1f, style: Paint.Style = Paint.Style.FILL) =
        Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color.toInt(); strokeWidth = width; this.style = style }
    when (type) {
        OverlayFxType.OLD_FILM -> {
            canvas.drawRect(0f, 0f, w, h, paint(0x18D8B878))
            for (i in 0..90) {
                val x = ((i * 73) % 997) / 997f * w
                val y = ((i * 137) % 991) / 991f * h
                canvas.drawCircle(x, y, (i % 3 + 1).toFloat(), paint(0x55FFFFFF))
            }
            for (i in 0..18) {
                val x = ((i * 113) % 997) / 997f * w
                canvas.drawLine(x, 0f, x + 5f, h, paint(0x33FFFFFF, 1f, Paint.Style.STROKE))
            }
        }
        OverlayFxType.SPARKLE -> for (i in 0..20) {
            val x = ((i * 83 + 29) % 997) / 997f * w
            val y = ((i * 151 + 41) % 991) / 991f * h
            val r = 5f + (i % 5) * 2f
            val p = paint(0xCCFFF2B2, 2f, Paint.Style.STROKE)
            canvas.drawLine(x-r, y, x+r, y, p)
            canvas.drawLine(x, y-r, x, y+r, p)
            canvas.drawCircle(x, y, r*0.22f, paint(0xCCFFFFFF))
        }
        OverlayFxType.LOVE -> for (i in 0..12) {
            val x = ((i * 137 + 80) % 997) / 997f * w
            val y = ((i * 173 + 60) % 991) / 991f * h
            val r = 10f + (i % 4) * 3f
            val p = android.graphics.Path().apply {
                moveTo(x, y+r)
                cubicTo(x-r*1.8f,y-r*0.2f,x-r,y-r*1.5f,x,y-r*0.6f)
                cubicTo(x+r,y-r*1.5f,x+r*1.8f,y-r*0.2f,x,y+r)
                close()
            }
            canvas.drawPath(p, paint(0x99FF4F81))
        }
        OverlayFxType.FLOWER -> for (i in 0..8) {
            val x = ((i * 191 + 110) % 997) / 997f * w
            val y = ((i * 127 + 100) % 991) / 991f * h
            val r = 8f + (i % 4) * 2f
            for (k in 0..5) {
                val a = k * Math.PI / 3.0
                canvas.drawCircle(x + kotlin.math.cos(a).toFloat()*r, y + kotlin.math.sin(a).toFloat()*r, r,
                    paint(0x99FFB7D5))
            }
            canvas.drawCircle(x, y, r*0.35f, paint(0xCCFFE27A))
        }
        OverlayFxType.LIGHT_LEAK -> {
            for (i in 0..12) {
                val x = if (i % 2 == 0) w * 0.05f else w * 0.95f
                val y = h * ((i * 79 % 997) / 997f)
                canvas.drawCircle(x, y, w * (0.10f + (i % 4) * 0.035f), paint(if (i % 2 == 0) 0x22FF7A22 else 0x22FFD36A))
            }
            canvas.drawRect(0f, 0f, w, h, paint(0x12FF8A32))
        }
        OverlayFxType.BLUR -> canvas.drawRect(0f, 0f, w, h, paint(0x22DDEEFF))
        OverlayFxType.MOSAIC, OverlayFxType.PIXELATE -> {
            val step = if (type == OverlayFxType.PIXELATE) 22f else 34f
            var y = 0f; var row = 0
            while (y < h) {
                var x = 0f; var col = 0
                while (x < w) {
                    if ((row + col) % 2 == 0) canvas.drawRect(x, y, x+step, y+step, paint(0x22FFFFFF))
                    x += step; col++
                }
                y += step; row++
            }
        }
    }
}

// ───────────────────────── Overlay bitmap rendering (export) ─────────────────────────
// পুরো আউটপুট ফ্রেমের সমান একটি ট্রান্সপারেন্ট বিটম্যাপে আইটেমটি
// প্রিভিউর মতো একই পজিশন / স্কেল / রোটেশনে আঁকা হয়।
internal fun renderOverlayBitmap(context: Context, clip: Clip, outW: Int, outH: Int, aspectRatio: Float = 16f / 9f): Bitmap? {
    val unit = outH.toFloat()
    val bmp = createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bmp)

    canvas.save()
    canvas.translate(outW / 2f + clip.offsetX * unit, outH / 2f + clip.offsetY * unit)
    canvas.rotate(clip.rotation)
    canvas.scale(clip.scale, clip.scale * clip.stretchY)

    var ok = false
    if (clip.textOverlay != null) {
        val text = clip.textOverlay
        val spec = clip.textStyle
        val px = TextPx(spec, unit)
        val typefaceStyle = when {
            spec.bold && spec.italic -> Typeface.BOLD_ITALIC
            spec.bold -> Typeface.BOLD
            spec.italic -> Typeface.ITALIC
            else -> Typeface.NORMAL
        }
        // কাস্টম ফন্ট থাকলে সেটি যেমন আছে তেমনই (প্রিভিউর সাথে মেলাতে) — না থাকলে সিস্টেম ফন্ট
        val custom = spec.customFont?.let { CustomFonts.typeface(context, it) }
        val face = custom ?: Typeface.create(spec.font.face, typefaceStyle)
        fun newPaint() = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = px.font
            typeface = face
            letterSpacing = spec.spacing
        }
        val fill = newPaint().apply {
            color = spec.color
            isUnderlineText = spec.underline
        }
        val fm = fill.fontMetrics
        val textW = fill.measureText(text)
        val textH = fm.descent - fm.ascent
        val rect = RectF(-textW / 2f - px.padH, -textH / 2f - px.padV, textW / 2f + px.padH, textH / 2f + px.padV)
        if (spec.bg) {
            val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = px.bgArgb }
            canvas.drawRoundRect(rect, px.radius, px.radius, bg)
        }
        val baseY = -textH / 2f - fm.ascent
        // নিচের স্তর: outline থাকলে সেটি (শ্যাডোসহ), না থাকলে শুধু fill-এ শ্যাডো
        if (spec.outline) {
            val sp = newPaint().apply {
                style = Paint.Style.STROKE
                strokeWidth = px.stroke
                strokeJoin = Paint.Join.ROUND
                color = spec.outlineColor
                if (spec.shadow) setShadowLayer(px.blur, px.dx, px.dy, spec.shadowColor)
            }
            canvas.drawText(text, -textW / 2f, baseY, sp)
        } else if (spec.shadow) {
            fill.setShadowLayer(px.blur, px.dx, px.dy, spec.shadowColor)
        }
        canvas.drawText(text, -textW / 2f, baseY, fill)
        ok = true
    } else if (clip.overlayFx != null) {
        drawOverlayFxBitmap(canvas, clip.overlayFx, unit * aspectRatio, unit)
        ok = true
    } else if (clip.uri != null) {
        val src = decodeBitmapSampled(context, clip.uri, 2048)
        if (src != null) {
            val side = IMG_BOX * unit
            val s = minOf(side / src.width, side / src.height)
            val dw = src.width * s
            val dh = src.height * s
            val p = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
            canvas.drawBitmap(src, null, RectF(-dw / 2f, -dh / 2f, dw / 2f, dh / 2f), p)
            src.recycle()
            ok = true
        }
    }
    canvas.restore()
    if (!ok) {
        bmp.recycle()
        return null
    }
    return bmp
}
