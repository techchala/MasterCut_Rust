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

// ───────────────────────── Video surface (live colour + effects) ─────────────────────────
// প্রিভিউর দানা (grain) এর জন্য আগে থেকে বানানো noise ছবি: সাদা/কালো বিন্দু, স্বচ্ছতা র‍্যান্ডম
internal fun makeNoiseBitmap(w: Int, h: Int, seed: Long, maxAlpha: Float): Bitmap {
    val r = java.util.Random(seed)
    val px = IntArray(w * h)
    for (i in px.indices) {
        val g = r.nextFloat() - 0.5f                    // -0.5..0.5
        val a = (abs(g) * 2f * maxAlpha * 255f).toInt().coerceIn(0, 255)
        px[i] = (a shl 24) or (if (g > 0f) 0x00FFFFFF else 0x00000000)
    }
    val bmp = createBitmap(w, h, Bitmap.Config.ARGB_8888)
    bmp.setPixels(px, 0, w, 0, 0, w, h)
    return bmp
}

internal val FINE_NOISE: ImageBitmap by lazy { makeNoiseBitmap(480, 270, 11L, 0.35f).asImageBitmap() }
internal val FILM_NOISE: ImageBitmap by lazy { makeNoiseBitmap(150, 85, 23L, 0.7f).asImageBitmap() }

internal fun DrawScope.drawNoise(img: ImageBitmap, strength: Float, seed: Long, quality: FilterQuality) {
    val w = size.width
    val h = size.height
    val dw = w * 1.25f
    val dh = h * 1.25f
    val r = java.util.Random(seed)
    val ox = -r.nextFloat() * (dw - w)
    val oy = -r.nextFloat() * (dh - h)
    clipRect(0f, 0f, w, h) {
        drawImage(
            image = img,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(img.width, img.height),
            dstOffset = IntOffset(ox.roundToInt(), oy.roundToInt()),
            dstSize = IntSize(dw.roundToInt(), dh.roundToInt()),
            alpha = strength.coerceIn(0f, 1f),
            filterQuality = quality
        )
    }
}

// Sharpen (প্রিভিউ): Android 13+ এ AGSL শেডার দিয়ে। এক্সপোর্টে সব ফোনেই কাজ করে।
internal const val SHARPEN_AGSL = """
uniform shader inputShader;
uniform float amount;
half4 main(float2 coord) {
    half4 c = inputShader.eval(coord);
    half3 n = inputShader.eval(coord + float2(1.0, 0.0)).rgb
            + inputShader.eval(coord - float2(1.0, 0.0)).rgb
            + inputShader.eval(coord + float2(0.0, 1.0)).rgb
            + inputShader.eval(coord - float2(0.0, 1.0)).rgb;
    half3 rgb = c.rgb * (1.0 + 4.0 * amount) - amount * n;
    return half4(clamp(rgb, 0.0, 1.0), c.a);
}
"""

/** TextureView-তে ভিডিও দেখায়; রং, vignette, sharpen, grain Compose স্তরে সরাসরি বসায় — তাই স্লাইডার টানলেই সঙ্গে সঙ্গে বদলায় */
@Composable
internal fun VideoSurface(
    player: ExoPlayer,
    adj: Adjust,
    modifier: Modifier = Modifier,
    frameIndex: () -> Long = { 0L }
) {
    val context = LocalContext.current
    val tv = remember { TextureView(context) }
    var aspect by remember { mutableFloatStateOf(16f / 9f) }

    DisposableEffect(player, tv) {
        fun refresh(v: VideoSize) {
            if (v.width > 0 && v.height > 0) aspect = v.width * v.pixelWidthHeightRatio / v.height
        }
        refresh(player.videoSize)
        val listener = object : Player.Listener {
            override fun onVideoSizeChanged(videoSize: VideoSize) {
                refresh(videoSize)
            }
        }
        player.addListener(listener)
        player.setVideoTextureView(tv)
        onDispose {
            player.removeListener(listener)
            player.clearVideoTextureView(tv)
        }
    }

    val filter = remember(adj.brightness, adj.contrast, adj.saturation, adj.temperature, adj.tint, adj.hue) {
        if (adj.colorDefault) null else ColorFilter.colorMatrix(ColorMatrix(buildAdjustColorMatrix(adj)))
    }

    val sharpenEffect = remember(adj.sharpen) {
        if (adj.sharpen <= 0f || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            null
        } else {
            try {
                val sh = android.graphics.RuntimeShader(SHARPEN_AGSL)
                sh.setFloatUniform("amount", adj.sharpen * 0.5f)
                android.graphics.RenderEffect.createRuntimeShaderEffect(sh, "inputShader").asComposeRenderEffect()
            } catch (e: Throwable) {
                null
            }
        }
    }

    // প্রো লুক (LUT): কাঁচা ভিডিওর ওপর সবার আগে বসে; তারপর রং-ম্যাট্রিক্স, তারপর vignette/grain (এক্সপোর্টেও একই ক্রম)
    val lutEffect = remember(adj.look, adj.filterMix) { buildLutRenderEffect(adj.look, adj.filterMix) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { renderEffect = sharpenEffect },
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { tv },
            modifier = Modifier
                .aspectRatio(aspect.coerceIn(0.1f, 10f))
                .drawWithContent {
                    val f = filter
                    if (f == null) {
                        drawContent()
                    } else {
                        drawIntoCanvas { canvas ->
                            val paint = ComposePaint().apply { colorFilter = f }
                            canvas.saveLayer(Rect(0f, 0f, size.width, size.height), paint)
                            drawContent()
                            canvas.restore()
                        }
                    }

                    val w = size.width
                    val h = size.height
                    if (adj.vignette > 0f) {
                        val a = (adj.vignette * 0.9f).coerceIn(0f, 1f)
                        drawRect(
                            brush = Brush.radialGradient(
                                0.00f to Color.Transparent,
                                0.35f to Color.Transparent,
                                0.50f to Color.Black.copy(alpha = a * 0.13f),
                                0.65f to Color.Black.copy(alpha = a * 0.44f),
                                0.80f to Color.Black.copy(alpha = a * 0.77f),
                                1.00f to Color.Black.copy(alpha = a),
                                center = Offset(w / 2f, h / 2f),
                                radius = kotlin.math.hypot(w, h) / 2f
                            )
                        )
                    }
                    if (adj.grain > 0f) {
                        drawNoise(FINE_NOISE, adj.grain, frameIndex(), FilterQuality.None)
                    }
                    if (adj.filmGrain > 0f) {
                        drawNoise(FILM_NOISE, adj.filmGrain, frameIndex() / 2L + 7919L, FilterQuality.Low)
                    }
                }
                .graphicsLayer { renderEffect = lutEffect }
        )
    }
}
