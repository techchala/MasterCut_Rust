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

// ───────────────────────── Preview Area ─────────────────────────
internal fun fitBox(boxW: Float, boxH: Float, aspect: Float): Pair<Float, Float> =
    if (aspect > boxW / boxH) boxW to boxW / aspect else boxH * aspect to boxH

@Composable
internal fun rememberVideoAspect(uri: String?): Float {
    val context = LocalContext.current
    val s = produceState(16f / 9f, uri) {
        if (uri != null) value = withContext(Dispatchers.IO) { readVideoAspect(context, uri) }
    }
    return s.value
}

// Mosaic (প্রিভিউ): Android 13+ এ AGSL। Blur: Android 12+ এ RenderEffect।
internal const val MOSAIC_AGSL = """
uniform shader inputShader;
uniform float block;
half4 main(float2 coord) {
    float2 c = (floor(coord / block) + 0.5) * block;
    return inputShader.eval(c);
}
"""

internal fun regionRadiusPx(strength: Float, unit: Float) = unit * (0.01f + 0.06f * strength)
internal fun regionBlockPx(strength: Float, unit: Float) = unit * (0.015f + 0.06f * strength)

internal fun buildRegionRenderEffect(type: RegionFxType, strength: Float, unit: Float): androidx.compose.ui.graphics.RenderEffect? {
    if (unit <= 0f || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
    return try {
        val sigma = (regionRadiusPx(strength, unit) * 0.5f).coerceAtLeast(1f)
        val blur = android.graphics.RenderEffect.createBlurEffect(sigma, sigma, android.graphics.Shader.TileMode.CLAMP)
        val mosaic: android.graphics.RenderEffect? =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val sh = android.graphics.RuntimeShader(MOSAIC_AGSL)
                sh.setFloatUniform("block", regionBlockPx(strength, unit).coerceAtLeast(2f))
                android.graphics.RenderEffect.createRuntimeShaderEffect(sh, "inputShader")
            } else null
        val e = when (type) {
            RegionFxType.BLUR -> blur
            RegionFxType.MOSAIC -> mosaic ?: blur
            RegionFxType.MOSAIC_BLUR ->
                if (mosaic != null) android.graphics.RenderEffect.createChainEffect(blur, mosaic) else blur
        }
        e.asComposeRenderEffect()
    } catch (t: Throwable) {
        null
    }
}

/** Blur / Mosaic এলাকা: নিচের ভিডিওর ছবি (base layer) থেকে নিয়ে শুধু ঘোরানো আয়তক্ষেত্রের ভেতরে ঝাপসা করে আঁকে */
@Composable
internal fun RegionFxLayer(state: EditorState, r: Clip, base: GraphicsLayer, unit: Float) {
    val effLayer = rememberGraphicsLayer()
    val type = r.regionFx ?: return
    val strength = r.regionStrength
    val effect = remember(type, strength, unit) { buildRegionRenderEffect(type, strength, unit) }
    Box(
        Modifier
            .fillMaxSize()
            .drawBehind {
                val sc = state.tfScale(r)
                val sy = sc * state.tfStretchY(r)
                val cx = size.width / 2f + state.tfOx(r) * unit
                val cy = size.height / 2f + state.tfOy(r) * unit
                val hw = REGION_W * unit * sc / 2f
                val hh = REGION_H * unit * sy / 2f
                val rad = Math.toRadians(r.rotation.toDouble())
                val ca = cos(rad).toFloat()
                val sa = sin(rad).toFloat()
                fun pt(ax: Float, ay: Float) = Offset(cx + ax * ca - ay * sa, cy + ax * sa + ay * ca)
                val path = Path().apply {
                    val p0 = pt(-hw, -hh); moveTo(p0.x, p0.y)
                    val p1 = pt(hw, -hh); lineTo(p1.x, p1.y)
                    val p2 = pt(hw, hh); lineTo(p2.x, p2.y)
                    val p3 = pt(-hw, hh); lineTo(p3.x, p3.y)
                    close()
                }
                if (effect != null) {
                    val sz = IntSize(size.width.roundToInt(), size.height.roundToInt())
                    effLayer.renderEffect = effect
                    effLayer.record(this, layoutDirection, sz) { drawLayer(base) }
                    clipPath(path) { drawLayer(effLayer) }
                } else {
                    drawPath(path, Color(0xCC202020))
                }
            }
    )
}

/** ওভারলে আইটেমের মোড়ক: অফসেট + স্কেল + রোটেশন + ট্রান্সিশন। জেসচার চলাকালীন live মান পড়ে, তাই recomposition লাগে না। */
@Composable
internal fun OverlayTransformBox(
    state: EditorState,
    ov: Clip,
    unit: Float,
    ratio: Float,
    applyBlend: Boolean = true,
    extra: Modifier = Modifier,
    onMeasured: ((IntSize) -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = Modifier
            // লেখা বড় হলেও প্রিভিউয়ের সীমায় আটকে না গিয়ে নিজের স্বাভাবিক মাপ নেয়
            .wrapContentSize(Alignment.Center, unbounded = true)
            .then(
                if (!applyBlend || ov.blend == ClipBlend.NORMAL) Modifier
                else Modifier.drawWithContent {
                    drawIntoCanvas { canvas ->
                        val paint = ComposePaint().apply { blendMode = ov.blend.mode }
                        canvas.saveLayer(Rect(-100000f, -100000f, 100000f, 100000f), paint)
                        drawContent()
                        canvas.restore()
                    }
                }
            )
            .graphicsLayer {
                // Read live transform values at the render-layer stage; avoid remeasuring the overlay on every pointer move.
                val fx = clipFx(ov, state.playheadMs - ov.startMs)
                val s = state.tfScale(ov)
                translationX = state.tfOx(ov) * unit + fx.tx * unit * ratio
                translationY = state.tfOy(ov) * unit + fx.ty * unit
                scaleX = s * fx.scale
                scaleY = s * state.tfStretchY(ov) * fx.scale
                rotationZ = ov.rotation
                alpha = (((1f - fx.darken) * (1f - fx.whiten)) * ov.opacity).coerceIn(0f, 1f)
            }
            .then(extra)
            .then(if (onMeasured != null) Modifier.onSizeChanged(onMeasured) else Modifier),
        contentAlignment = Alignment.Center,
        content = content
    )
}

/** ওভারলের গায়ে এক আঙুলে টেনে সরানো — প্রিভিউর কিনারা/মাঝের সাথে snap করে */
internal fun Modifier.overlayGesture(
    state: EditorState,
    id: Int,
    unit: Float,
    ratio: Float,
    base: () -> Pair<Float, Float>?
): Modifier = this.pointerInput(id, unit) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false)
        state.selectClip(id)
        var begun = false
        var rawX = 0f
        var rawY = 0f
        val thr = 8.dp.toPx()
        try {
            do {
                val event = awaitPointerEvent()
                val pan = event.calculatePan()
                val c = state.clips.firstOrNull { it.id == id } ?: break
                if (!c.locked && event.changes.count { it.pressed } == 1 && pan != Offset.Zero) {
                    if (!begun) {
                        state.beginTransform(id)
                        begun = true
                        rawX = state.tfOx(c) * unit
                        rawY = state.tfOy(c) * unit
                    }
                    val sx = state.tfScale(c)
                    val st = state.tfStretchY(c)
                    val sy = sx * st
                    val rad = Math.toRadians(c.rotation.toDouble())
                    val ca = cos(rad).toFloat()
                    val sa = sin(rad).toFloat()
                    val px = pan.x * sx
                    val py = pan.y * sy
                    rawX += px * ca - py * sa
                    rawY += px * sa + py * ca
                    val b = base()
                    var nx = rawX
                    var ny = rawY
                    if (b != null) {
                        val snapped = state.snapCenter(c, rawX, rawY, sx, sy, b.first, b.second, unit * ratio, unit, thr)
                        nx = snapped.x
                        ny = snapped.y
                    }
                    state.setLiveTransform(id, sx, st, nx / unit, ny / unit)
                    event.changes.forEach { it.consume() }
                }
            } while (event.changes.any { it.pressed })
        } finally {
            if (begun) state.commitTransform()
        }
    }
}

@Composable
internal fun OverlayFxContent(ov: Clip, unit: Float, ratio: Float) {
    val fx = ov.overlayFx ?: return
    Canvas(Modifier.size(with(LocalDensity.current) { (unit * ratio).toDp() }, with(LocalDensity.current) { unit.toDp() })) {
        val w = size.width
        val h = size.height
        when (fx) {
            OverlayFxType.OLD_FILM -> {
                drawRect(Color(0x18D8B878))
                for (i in 0..24) {
                    val x = ((i * 73) % 997) / 997f * w
                    val y = ((i * 137) % 991) / 991f * h
                    drawCircle(Color.White.copy(alpha = 0.12f), (i % 3 + 1).dp.toPx(), Offset(x, y))
                }
                for (i in 0..8) {
                    val x = ((i * 113) % 997) / 997f * w
                    drawLine(Color.White.copy(alpha = 0.18f), Offset(x, 0f), Offset(x + 4.dp.toPx(), h), 1.dp.toPx())
                }
            }
            OverlayFxType.SPARKLE -> for (i in 0..11) {
                val x = ((i * 83 + 29) % 997) / 997f * w
                val y = ((i * 151 + 41) % 991) / 991f * h
                val r = (5 + i % 5).dp.toPx()
                drawLine(Color.White.copy(alpha = 0.75f), Offset(x-r, y), Offset(x+r, y), 1.4.dp.toPx())
                drawLine(Color.White.copy(alpha = 0.75f), Offset(x, y-r), Offset(x, y+r), 1.4.dp.toPx())
                drawCircle(Color(0xCCFFF2B2), r * 0.22f, Offset(x,y))
            }
            OverlayFxType.LOVE -> for (i in 0..6) {
                val x = ((i * 137 + 80) % 997) / 997f * w
                val y = ((i * 173 + 60) % 991) / 991f * h
                val r = (9 + i % 4).dp.toPx()
                val p = Path().apply {
                    moveTo(x, y + r)
                    cubicTo(x-r*1.8f,y-r*0.2f,x-r,y-r*1.5f,x,y-r*0.6f)
                    cubicTo(x+r,y-r*1.5f,x+r*1.8f,y-r*0.2f,x,y+r)
                    close()
                }
                drawPath(p, Color(0x99FF4F81))
            }
            OverlayFxType.FLOWER -> for (i in 0..4) {
                val x = ((i * 191 + 110) % 997) / 997f * w
                val y = ((i * 127 + 100) % 991) / 991f * h
                val r = (7 + i % 4).dp.toPx()
                for (k in 0..5) {
                    val a = k * (Math.PI / 3.0)
                    drawCircle(Color(0x99FFB7D5), r, Offset(x + cos(a).toFloat()*r, y + sin(a).toFloat()*r))
                }
                drawCircle(Color(0xCCFFE27A), r*0.35f, Offset(x,y))
            }
            OverlayFxType.LIGHT_LEAK -> {
                drawRect(Brush.horizontalGradient(listOf(Color(0x66FF4A00), Color.Transparent, Color(0x44FFCE70))))
                drawCircle(Brush.radialGradient(listOf(Color(0x66FFB347), Color.Transparent), center = Offset(w*0.08f,h*0.22f), radius = w*0.55f), w*0.55f, Offset(w*0.08f,h*0.22f))
            }
            OverlayFxType.BLUR -> drawRect(Color(0x22DDEEFF))
            OverlayFxType.MOSAIC, OverlayFxType.PIXELATE -> {
                val step = if (fx == OverlayFxType.PIXELATE) 18.dp.toPx() else 28.dp.toPx()
                var y = 0f
                var row = 0
                while (y < h) {
                    var x = 0f
                    var col = 0
                    while (x < w) {
                        if ((row + col) % 2 == 0) drawRect(Color(0x22FFFFFF), Offset(x,y), Size(step,step))
                        x += step; col++
                    }
                    y += step; row++
                }
            }
        }
    }
}

@Composable
internal fun StaticOverlayContent(state: EditorState, ov: Clip, unit: Float) {
    val context = LocalContext.current
    val density = LocalDensity.current
    if (ov.overlayFx != null) {
        OverlayFxContent(ov, unit, state.selectedRatio.ratio)
    } else if (ov.textOverlay != null) {
        StyledTextOverlay(ov.textOverlay, state.effectiveTextStyle(ov), unit)
    } else if (ov.uri != null) {
        // বড় ছবি মেইন থ্রেডে ডিকোড করলে জার্ক হয় — তাই ব্যাকগ্রাউন্ডে
        val bitmap = produceState<Bitmap?>(initialValue = null, ov.uri) {
            value = withContext(Dispatchers.IO) { decodeBitmapSampled(context, ov.uri, 1024) }
        }.value
        if (bitmap != null) {
            val img = remember(bitmap) { bitmap.asImageBitmap() }
            val side = IMG_BOX * unit
            val sc = minOf(side / bitmap.width, side / bitmap.height)
            with(density) {
                Image(
                    bitmap = img,
                    contentDescription = "Overlay Image",
                    modifier = Modifier.size((bitmap.width * sc).toDp(), (bitmap.height * sc).toDp()),
                    contentScale = ContentScale.FillBounds
                )
            }
        }
    }
}

internal val CORNER_HANDLES = listOf(-1 to -1, 1 to -1, 1 to 1, -1 to 1)
internal val ALL_HANDLES = CORNER_HANDLES + listOf(0 to -1, 1 to 0, 0 to 1, -1 to 0)

/** নির্বাচিত ওভারলের চারপাশে ফ্রেম + কোনা/কিনারার হ্যান্ডেল। কোনা টেনে স্কেল (Ratio lock বা Free form)। */
@Composable
internal fun TransformControl(state: EditorState, ov: Clip, baseW: Float, baseH: Float, pw: Float, ph: Float) {
    val latest by rememberUpdatedState(ov)
    val bw by rememberUpdatedState(baseW)
    val bh by rememberUpdatedState(baseH)
    val keep = state.keepRatio
    val handles = if (keep) CORNER_HANDLES else ALL_HANDLES
    val editable = !ov.locked
    val hit = 44.dp
    val hitPx = with(LocalDensity.current) { hit.toPx() }

    fun handlePos(c: Clip, hx: Int, hy: Int): Offset {
        val sx = state.tfScale(c)
        val sy = sx * state.tfStretchY(c)
        val lx = hx * bw / 2f * sx
        val ly = hy * bh / 2f * sy
        val rad = Math.toRadians(c.rotation.toDouble())
        val ca = cos(rad).toFloat()
        val sa = sin(rad).toFloat()
        return Offset(
            pw / 2f + state.tfOx(c) * ph + lx * ca - ly * sa,
            ph / 2f + state.tfOy(c) * ph + lx * sa + ly * ca
        )
    }

    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            val c = latest
            state.guideX?.let { g ->
                val x = size.width / 2f + g
                drawLine(Color(0xFFFFD54F), Offset(x, 0f), Offset(x, size.height), 1.5.dp.toPx())
            }
            state.guideY?.let { g ->
                val y = size.height / 2f + g
                drawLine(Color(0xFFFFD54F), Offset(0f, y), Offset(size.width, y), 1.5.dp.toPx())
            }
            val p0 = handlePos(c, -1, -1)
            val p1 = handlePos(c, 1, -1)
            val p2 = handlePos(c, 1, 1)
            val p3 = handlePos(c, -1, 1)
            val path = Path().apply {
                moveTo(p0.x, p0.y); lineTo(p1.x, p1.y); lineTo(p2.x, p2.y); lineTo(p3.x, p3.y); close()
            }
            drawPath(path, Color(0xFF1E90FF), style = DrawStroke(width = 1.5.dp.toPx()))
            if (editable) {
                handles.forEach { (hx, hy) ->
                    val p = handlePos(c, hx, hy)
                    val r = (if (hx != 0 && hy != 0) 7.dp else 5.dp).toPx()
                    drawCircle(Color.White, r, p)
                    drawCircle(Color(0xFF1E90FF), r, p, style = DrawStroke(width = 2.dp.toPx()))
                }
            }
        }
        if (editable) {
            handles.forEach { (hx, hy) ->
                key(hx, hy) {
                    Box(
                        Modifier
                            .offset {
                                val p = handlePos(latest, hx, hy)
                                IntOffset((p.x - hitPx / 2f).roundToInt(), (p.y - hitPx / 2f).roundToInt())
                            }
                            .size(hit)
                            .pointerInput(hx, hy) {
                                val thr = 8.dp.toPx()
                                var pos = Offset.Zero
                                var s0 = 1f
                                var st0 = 1f
                                var dist0 = 1f
                                fun snapHalf(v: Float, a: Float, b: Float): Float {
                                    var best = v
                                    var bd = thr
                                    for (cand in floatArrayOf(a, b)) {
                                        val d = abs(v - cand)
                                        if (cand > 0f && d < bd) { bd = d; best = cand }
                                    }
                                    return best
                                }
                                detectDragGestures(
                                    onDragStart = {
                                        val c = latest
                                        state.beginTransform(c.id)
                                        s0 = state.tfScale(c)
                                        st0 = state.tfStretchY(c)
                                        val lx = hx * bw / 2f * s0
                                        val ly = hy * bh / 2f * s0 * st0
                                        val rad = Math.toRadians(c.rotation.toDouble())
                                        val ca = cos(rad).toFloat()
                                        val sa = sin(rad).toFloat()
                                        pos = Offset(lx * ca - ly * sa, lx * sa + ly * ca)
                                        dist0 = hypot(lx, ly).coerceAtLeast(1f)
                                    },
                                    onDragEnd = { state.commitTransform() },
                                    onDragCancel = { state.commitTransform() }
                                ) { change, amount ->
                                    change.consume()
                                    pos += amount
                                    val c = latest
                                    val rad = Math.toRadians(c.rotation.toDouble())
                                    val ca = cos(rad).toFloat()
                                    val sa = sin(rad).toFloat()
                                    val lx = pos.x * ca + pos.y * sa
                                    val ly = -pos.x * sa + pos.y * ca
                                    val lockRatio = hx != 0 && hy != 0 && state.keepRatio
                                    var nsx: Float
                                    var nsy: Float
                                    if (lockRatio) {
                                        val k = hypot(lx, ly) / dist0
                                        nsx = s0 * k
                                        nsy = nsx * st0
                                    } else {
                                        nsx = if (hx != 0) abs(lx) / (bw / 2f) else s0
                                        nsy = if (hy != 0) abs(ly) / (bh / 2f) else s0 * st0
                                    }
                                    nsx = nsx.coerceIn(0.05f, 8f)
                                    nsy = nsy.coerceAtLeast(0.05f * nsx.coerceAtMost(1f))
                                    // ফ্রেমের কিনারায় লেগে যাওয়া (snap) — রোটেশন 0°/180° হলে
                                    if (abs(sa) < 0.01f) {
                                        val ctrX = state.tfOx(c) * ph
                                        val ctrY = state.tfOy(c) * ph
                                        var snappedX = false
                                        if (hx != 0) {
                                            val h = snapHalf(nsx * bw / 2f, pw / 2f - ctrX, pw / 2f + ctrX)
                                            val n = h * 2f / bw
                                            if (n != nsx) {
                                                nsx = n
                                                snappedX = true
                                                if (lockRatio) nsy = nsx * st0
                                            }
                                        }
                                        if (hy != 0 && !(lockRatio && snappedX)) {
                                            val h = snapHalf(nsy * bh / 2f, ph / 2f - ctrY, ph / 2f + ctrY)
                                            val n = h * 2f / bh
                                            if (n != nsy) {
                                                nsy = n
                                                if (lockRatio) nsx = (nsy / st0).coerceIn(0.05f, 8f)
                                            }
                                        }
                                    }
                                    state.setLiveTransform(c.id, nsx, nsy / nsx, state.tfOx(c), state.tfOy(c))
                                }
                            }
                    )
                }
            }
        }
    }
}

@Composable
internal fun PreviewArea(
    state: EditorState,
    exporter: ExportManager,
    onPickVideo: () -> Unit,
    onPickVideoFile: () -> Unit,
    onPickAudio: () -> Unit,
    onPickImage: () -> Unit,
    onPickOverlayVideo: () -> Unit,
    onPickImageFile: () -> Unit,
    onPickOverlayVideoFile: () -> Unit,
    onAddText: () -> Unit,
    modifier: Modifier
) {
    val density = LocalDensity.current
    val videoPlayer = rememberSyncedPlayer(state, TrackCategory.VIDEO)
    // প্রতিটি ওভারলে ট্র্যাকের নিজস্ব ভিডিও প্লেয়ার — দুটো ওভারলে ভিডিও একসাথে থাকলেও একে অন্যের প্লেয়ার কাড়ে না
    val overlayPlayers = rememberTrackPlayers(state, TrackCategory.OVERLAY, isOverlayVideo = true)
    // প্রতিটি অডিও ট্র্যাকের নিজস্ব প্লেয়ার — একাধিক অডিও ট্র্যাক একসাথে শোনা যায় (এক্সপোর্টের মতোই)
    rememberTrackPlayers(state, TrackCategory.AUDIO)

    val baseLayer = rememberGraphicsLayer()
    val overlaySizes = remember { mutableStateMapOf<Int, IntSize>() }

    // Hide করা ট্র্যাকের ক্লিপ প্রিভিউতে আসে না
    val visibleOverlayIds = remember(state.tracks) {
        state.tracks.filter { it.category == TrackCategory.OVERLAY && !it.isHidden }.map { it.id }.toSet()
    }

    // স্তরক্রম: নিচের ট্র্যাক আগে আঁকা, ওপরের ট্র্যাক পরে (উপরে), একই ট্র্যাকে id ধরে — এক্সপোর্টের সাথে একই নিয়ম।
    val currentOverlays by remember(visibleOverlayIds) {
        derivedStateOf {
            val order = state.tracks.filter { it.category == TrackCategory.OVERLAY }.map { it.id }
            state.clips.filter {
                it.trackId in visibleOverlayIds &&
                        state.playheadMs >= it.startMs && state.playheadMs < it.endMs
            }.sortedWith(compareByDescending<Clip> { order.indexOf(it.trackId) }.thenBy { it.id })
        }
    }

    val activeVideoClip by remember {
        derivedStateOf {
            val pos = state.playheadMs
            state.tracks.filter { it.category == TrackCategory.VIDEO && !it.isHidden }.firstNotNullOfOrNull { t ->
                state.clips.firstOrNull {
                    it.trackId == t.id && it.uri != null && !it.missing && pos >= it.startMs && pos < it.endMs
                }
            }
        }
    }
    val activeVideoRotation by remember { derivedStateOf { activeVideoClip?.rotation ?: 0f } }

    val unit = state.previewHeightPx.toFloat()
    fun u2dp(v: Float): Dp = with(density) { v.toDp() }

    val selOv = currentOverlays.firstOrNull { it.id == state.selectedId }
    val selAspect = rememberVideoAspect(if (selOv?.isVideoOverlay == true) selOv.uri else null)

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .aspectRatio(state.selectedRatio.ratio)
                .onSizeChanged { state.previewHeightPx = it.height }
                .background(Color.Black, RoundedCornerShape(8.dp))
                .border(1.dp, Stroke, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            val ratio = state.selectedRatio.ratio
            val quarterTurn = abs(((activeVideoRotation % 180f) + 180f) % 180f - 90f) < 1f
            val fitScale = if (quarterTurn) minOf(ratio, 1f / ratio) else 1f

            val videoFxNow: () -> TransFx = {
                val vc = activeVideoClip
                if (vc == null) NO_FX else clipFx(vc, state.playheadMs - vc.startMs)
            }

            val videoOverlays = currentOverlays.filter { it.isVideoOverlay }
            val regionOverlays = currentOverlays.filter { it.regionFx != null }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(8.dp))
                    .pointerInput(state.selectedId, unit) {
                        // দুই আঙুলে pinch / pan — live মানে বদলায়, শেষে একবারে ক্লিপে বসে
                        awaitEachGesture {
                            awaitFirstDown(
                                requireUnconsumed = false,
                                pass = PointerEventPass.Initial
                            )
                            var begun = false
                            try {
                                do {
                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                    val pressedCount = event.changes.count { it.pressed }
                                    val sel = state.selectedClip?.takeIf { state.canTransform(it) && !it.locked }
                                    if (pressedCount >= 2 && sel != null && unit > 0f) {
                                        val zoomChange = event.calculateZoom()
                                        val pan = event.calculatePan()
                                        if (zoomChange != 1f || pan != Offset.Zero) {
                                            if (!begun) {
                                                state.beginTransform(sel.id)
                                                begun = true
                                            }
                                            state.setLiveTransform(
                                                sel.id,
                                                state.tfScale(sel) * zoomChange,
                                                state.tfStretchY(sel),
                                                state.tfOx(sel) + pan.x / unit,
                                                state.tfOy(sel) + pan.y / unit
                                            )
                                            event.changes.forEach { it.consume() }
                                        }
                                    }
                                } while (event.changes.any { it.pressed })
                            } finally {
                                if (begun) state.commitTransform()
                            }
                        }
                    }
                    // Blend Mode নিচের লেয়ারের পিক্সেলের সাথে মেশে, তাই এই স্তরকে আলাদা অফস্ক্রিন বাফারে আঁকা হয়
                    .then(
                        if (currentOverlays.any { it.blend != ClipBlend.NORMAL })
                            Modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                        else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                // ── ভিডিও স্তর: মূল ভিডিও + ওভারলে ভিডিও (Blur/Mosaic এই স্তরের ওপর কাজ করে) ──
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (regionOverlays.isNotEmpty()) Modifier.drawWithContent {
                                val sz = IntSize(size.width.roundToInt(), size.height.roundToInt())
                                baseLayer.record(this, layoutDirection, sz) {
                                    this@drawWithContent.drawContent()
                                }
                                drawLayer(baseLayer)
                            } else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    val mainAdj = activeVideoClip?.let { state.effectiveAdj(it) } ?: Adjust()
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val fx = videoFxNow()
                                rotationZ = activeVideoRotation
                                scaleX = fitScale * fx.scale
                                scaleY = fitScale * fx.scale
                                translationX = fx.tx * size.width
                                translationY = fx.ty * size.height
                            }
                            .clip(RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        VideoSurface(videoPlayer, mainAdj, frameIndex = { state.playheadMs / 33L })
                        // গ্যাপের সময় আগের ফ্রেম আটকে না থেকে কালো দেখাবে
                        if (activeVideoClip == null) {
                            Box(Modifier.fillMaxSize().background(Color.Black))
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = videoFxNow().darken }
                            .background(Color.Black)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = videoFxNow().whiten }
                            .background(Color.White)
                    )

                    if (unit > 0f) {
                        videoOverlays.forEach { ov ->
                            key(ov.id) {
                                val asp = rememberVideoAspect(ov.uri)
                                val (bw, bh) = fitBox(VID_W * unit, VID_H * unit, asp)
                                OverlayTransformBox(state, ov, unit, ratio) {
                                    val ovPlayer = overlayPlayers[ov.trackId]
                                    if (ovPlayer != null && !ov.missing) {
                                        VideoSurface(
                                            ovPlayer,
                                            state.effectiveAdj(ov),
                                            modifier = Modifier
                                                .size(u2dp(bw), u2dp(bh))
                                                .clip(RoundedCornerShape(4.dp)),
                                            frameIndex = { state.playheadMs / 33L }
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(u2dp(bw), u2dp(bh))
                                                .background(Color(0x66000000), RoundedCornerShape(4.dp))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (unit > 0f) {
                    regionOverlays.forEach { r ->
                        key(r.id) { RegionFxLayer(state, r, baseLayer, unit) }
                    }
                }

                // ব্যাকগ্রাউন্ড ট্যাপ (টাইমলাইন টগল এবং ডিসিলেক্ট)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onTap = { state.clearSelection() },
                                onDoubleTap = {
                                    state.timelineVisible = !state.timelineVisible
                                    state.status = if (state.timelineVisible) "Timeline shown" else "Big preview mode"
                                }
                            )
                        }
                )

                // ── ইন্টারঅ্যাক্টিভ স্তর: প্রতিটি ওভারলে (ছবি/টেক্সট এখানেই আঁকা, ভিডিও/Blur শুধু ধরার বাক্স) ──
                if (unit > 0f) {
                    currentOverlays.forEach { ov ->
                        key(ov.id) {
                            when {
                                ov.isVideoOverlay -> {
                                    val asp = rememberVideoAspect(ov.uri)
                                    val (bw, bh) = fitBox(VID_W * unit, VID_H * unit, asp)
                                    OverlayTransformBox(
                                        state, ov, unit, ratio, applyBlend = false,
                                        extra = Modifier.overlayGesture(state, ov.id, unit, ratio) { bw to bh }
                                    ) { Spacer(Modifier.size(u2dp(bw), u2dp(bh))) }
                                }
                                ov.regionFx != null -> {
                                    val bw = REGION_W * unit
                                    val bh = REGION_H * unit
                                    OverlayTransformBox(
                                        state, ov, unit, ratio, applyBlend = false,
                                        extra = Modifier.overlayGesture(state, ov.id, unit, ratio) { bw to bh }
                                    ) { Spacer(Modifier.size(u2dp(bw), u2dp(bh))) }
                                }
                                else -> {
                                    OverlayTransformBox(
                                        state, ov, unit, ratio,
                                        extra = Modifier.overlayGesture(state, ov.id, unit, ratio) {
                                            overlaySizes[ov.id]?.let { it.width.toFloat() to it.height.toFloat() }
                                        },
                                        onMeasured = { overlaySizes[ov.id] = it }
                                    ) { StaticOverlayContent(state, ov, unit) }
                                }
                            }
                        }
                    }
                }

                if (state.clips.isEmpty()) {
                    Text(
                        text = "Tap Media ▸ Add video",
                        color = Color(0xFF666666),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Transform control: কিনারা ছাড়িয়ে হ্যান্ডেল দেখা যাবে বলে ক্লিপ-করা বাক্সের বাইরে
            if (unit > 0f && selOv != null) {
                val base: Pair<Float, Float>? = when {
                    selOv.regionFx != null -> (REGION_W * unit) to (REGION_H * unit)
                    selOv.overlayFx != null -> (unit * ratio) to unit
                    selOv.isVideoOverlay -> fitBox(VID_W * unit, VID_H * unit, selAspect)
                    else -> overlaySizes[selOv.id]?.let { it.width.toFloat() to it.height.toFloat() }
                }
                if (base != null) {
                    TransformControl(state, selOv, base.first, base.second, unit * ratio, unit)
                }
            }

            state.panel?.let { p ->
                if (p != FX_PANEL && p != FX_ADJUST_PANEL && p != FX_FILTER_PANEL && p != FX_TEXT_PANEL && p != FX_VIDEO_PANEL && p != FX_OVERLAY_PANEL && p != FX_KEY_PANEL) PanelOverlay(
                    state = state,
                    exporter = exporter,
                    panel = p,
                    onPickVideo = onPickVideo,
                    onPickVideoFile = onPickVideoFile,
                    onPickAudio = onPickAudio,
                    onPickImage = onPickImage,
                    onPickOverlayVideo = onPickOverlayVideo,
                    onPickImageFile = onPickImageFile,
                    onPickOverlayVideoFile = onPickOverlayVideoFile,
                    onAddText = onAddText,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
internal fun MediaSelectionDialog(
    uris: List<Uri>,
    previewUri: Uri?,
    onPreview: (Uri) -> Unit,
    onBackToList: () -> Unit,
    onAddOne: (Uri) -> Unit,
    onAddAll: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val player = remember { ExoPlayer.Builder(context).build() }
    DisposableEffect(player) { onDispose { player.release() } }

    LaunchedEffect(previewUri) {
        player.stop()
        player.clearMediaItems()
        if (previewUri != null) {
            player.setMediaItem(MediaItem.fromUri(previewUri))
            player.repeatMode = Player.REPEAT_MODE_ONE
            player.prepare()
            player.playWhenReady = true
        }
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(18.dp)
                .background(Color(0xFF171717), RoundedCornerShape(16.dp))
                .border(1.dp, Stroke, RoundedCornerShape(16.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (previewUri != null) {
                Text("Video Preview", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(Modifier.height(12.dp))
                VideoSurface(
                    player = player,
                    adj = Adjust(),
                    modifier = Modifier.fillMaxWidth().weight(1f)
                        .background(Color.Black, RoundedCornerShape(10.dp))
                )
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onBackToList,
                        modifier = Modifier.weight(1f)
                    ) { Text("Back") }
                    Button(
                        onClick = { onAddOne(previewUri) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Accent)
                    ) { Text("Add to Timeline") }
                }
            } else {
                Text("Select videos (${uris.size})", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Tap a clip to preview it. Your selection stays here when you go back.",
                    color = TextDim, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
                    items(uris, key = { it.toString() }) { uri ->
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 5.dp)
                                .background(Color(0xFF252525), RoundedCornerShape(8.dp))
                                .clickable { onPreview(uri) }.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(uri.lastPathSegment ?: "Video", color = Color.White,
                                modifier = Modifier.weight(1f), maxLines = 2)
                            Text("Preview  ›", color = Accent, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onClose, modifier = Modifier.weight(1f)) { Text("Back") }
                    Button(
                        onClick = onAddAll,
                        enabled = uris.isNotEmpty(),
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Accent)
                    ) { Text("Add all to Timeline") }
                }
            }
        }
    }
}

@Composable
internal fun PanelOverlay(
    state: EditorState,
    exporter: ExportManager,
    panel: String,
    onPickVideo: () -> Unit,
    onPickVideoFile: () -> Unit,
    onPickAudio: () -> Unit,
    onPickImage: () -> Unit,
    onPickOverlayVideo: () -> Unit,
    onPickImageFile: () -> Unit,
    onPickOverlayVideoFile: () -> Unit,
    onAddText: () -> Unit,
    modifier: Modifier
) {
    val context = LocalContext.current
    Column(
        modifier = modifier
            .padding(8.dp)
            .background(Color(0xEE1E1E1E), RoundedCornerShape(10.dp))
            .border(1.dp, Stroke, RoundedCornerShape(10.dp))
            .padding(12.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(panel, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        when (panel) {
            "Media" -> {
                Text("Adds to a Video track", color = TextDim, fontSize = 10.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PillBtn("Gallery") { state.panel = null; onPickVideo() }
                    PillBtn("Files") { state.panel = null; onPickVideoFile() }
                }
            }
            "Overlay" -> {
                Text("Add Overlay from:", color = TextDim, fontSize = 10.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    PillBtn("🖼 Gallery") { state.panel = null; onPickImage() }
                    PillBtn("📁 Files") { state.panel = null; onPickImageFile() }
                }
                PillBtn("✍ Text") { state.panel = null; onAddText() }
                Text("Blur / Mosaic area on video:", color = TextDim, fontSize = 10.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PillBtn("▒ Blur") { state.addRegionFx(RegionFxType.BLUR); state.panel = null }
                    PillBtn("▦ Mosaic") { state.addRegionFx(RegionFxType.MOSAIC); state.panel = null }
                }
            }
            "Project" -> {
                Text(state.projectName, color = TextDim, fontSize = 11.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PillBtn("Save now") {
                        val ok = ProjectStorage.save(context, state)
                        state.status = if (ok) "Project saved" else "Save failed"
                        state.panel = null
                    }
                    PillBtn("Clear all") { state.panel = "Clear project?" }
                }
                PillBtn("Reset toolbar", Color(0xFF2B6CB0)) {
                    state.resetToolbarOrder()
                    ToolbarLayoutStore.reset(context)
                    state.status = "Toolbar layout reset"
                    state.panel = null
                }
                Text("Tip: touch & hold a timeline toolbar button, then drag to move it", color = TextDim, fontSize = 10.sp, textAlign = TextAlign.Center)
                Text("Your work is also saved automatically", color = TextDim, fontSize = 10.sp)
            }
            "Clear project?" -> {
                Text("Remove all clips from this project?\n(You can undo this.)", color = TextDim, fontSize = 11.sp, textAlign = TextAlign.Center)
                PillBtn("Yes, clear") {
                    state.clearAllClips()
                    state.panel = null
                }
            }
            "Audio" -> {
                Text("Adds to an Audio track", color = TextDim, fontSize = 10.sp)
                PillBtn("+ Add audio file") { state.panel = null; onPickAudio() }
            }
            "Export" -> {
                if (exporter.running) {
                    Text(
                        "Exporting ${(exporter.progress * 100).toInt()}% - keep the app open",
                        color = TextDim,
                        fontSize = 11.sp
                    )
                    Box(
                        modifier = Modifier
                            .width(200.dp)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF333333))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(exporter.progress.coerceIn(0f, 1f))
                                .background(Accent)
                        )
                    }
                    PillBtn("Cancel export", Color(0xFFE84118)) { exporter.cancel() }
                } else {
                    Text("Save MP4 (${state.selectedRatio.label}):", color = TextDim, fontSize = 11.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PillBtn("480p") { exporter.start(480) }
                        PillBtn("720p") { exporter.start(720) }
                        PillBtn("1080p") { exporter.start(1080) }
                    }
                }
            }
            else -> Text("Effects coming soon", color = TextDim, fontSize = 11.sp)
        }
        PillBtn("Close", Color(0xFF333333)) { state.panel = null }
    }
}

/** FX প্যানেলের ছোটো চিপ (ট্যাব, ফন্ট, B/I/U ইত্যাদি) */
@Composable
internal fun FxChip(text: String, selected: Boolean, weight: FontWeight = FontWeight.Bold, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) Accent else Color(0xFF2B2B2B))
            .clickable(onClick = onClick)
            .padding(horizontal = 7.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 9.sp, color = Color.White, fontWeight = weight, maxLines = 1)
    }
}

/** FX প্যানেলের ছোটো Apply / Apply all বাটন */
@Composable
internal fun FxPillBtn(text: String, color: Color = Accent, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .heightIn(min = 24.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(color)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
internal fun PillBtn(text: String, color: Color = Accent, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .heightIn(min = 32.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(color)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}
