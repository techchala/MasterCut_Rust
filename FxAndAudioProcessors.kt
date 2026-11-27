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
import com.dwp.mastercut.audio.MasterCutAudio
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

// ───────────────────────── Vignette / Sharpen / Grain (export, GL shader) ─────────────────────────
internal const val FX_VERTEX_SHADER = """
attribute vec4 aFramePosition;
varying vec2 vTexSamplingCoord;
void main() {
  gl_Position = aFramePosition;
  vTexSamplingCoord = vec2(aFramePosition.x * 0.5 + 0.5, aFramePosition.y * 0.5 + 0.5);
}
"""

internal const val FX_FRAGMENT_SHADER = """
precision highp float;
uniform sampler2D uTexSampler;
uniform vec2 uRes;
uniform float uVignette;
uniform float uSharpen;
uniform float uGrain;
uniform float uFilm;
uniform float uSeed;
uniform float uFilmSeed;
varying vec2 vTexSamplingCoord;

float hash(vec2 p) {
  p = fract(p * vec2(123.34, 456.21));
  p += dot(p, p + 45.32);
  return fract(p.x * p.y);
}

float vnoise(vec2 p) {
  vec2 i = floor(p);
  vec2 f = fract(p);
  f = f * f * (3.0 - 2.0 * f);
  float a = hash(i);
  float b = hash(i + vec2(1.0, 0.0));
  float c = hash(i + vec2(0.0, 1.0));
  float d = hash(i + vec2(1.0, 1.0));
  return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}

void main() {
  vec2 uv = vTexSamplingCoord;
  vec4 color = texture2D(uTexSampler, uv);
  vec3 rgb = color.rgb;

  if (uSharpen > 0.0) {
    vec2 t = 1.0 / uRes;
    vec3 n = texture2D(uTexSampler, uv + vec2(t.x, 0.0)).rgb
           + texture2D(uTexSampler, uv - vec2(t.x, 0.0)).rgb
           + texture2D(uTexSampler, uv + vec2(0.0, t.y)).rgb
           + texture2D(uTexSampler, uv - vec2(0.0, t.y)).rgb;
    float a = uSharpen * 0.5;
    rgb = rgb * (1.0 + 4.0 * a) - a * n;
  }

  if (uVignette > 0.0) {
    vec2 p = (uv - 0.5) * uRes;
    float r = length(p) / (0.5 * length(uRes));
    float v = smoothstep(0.35, 1.0, r);
    rgb *= 1.0 - uVignette * 0.9 * v;
  }

  if (uGrain > 0.0) {
    float g = hash(floor(uv * uRes) + vec2(uSeed * 13.7, uSeed * 7.3)) - 0.5;
    rgb += g * uGrain * 0.35;
  }

  if (uFilm > 0.0) {
    float cell = max(1.0, uRes.y / 180.0);
    float f = vnoise(uv * uRes / cell + vec2(uFilmSeed * 17.0, uFilmSeed * 5.0)) - 0.5;
    float lum = dot(rgb, vec3(0.299, 0.587, 0.114));
    float w = 1.0 - abs(lum * 2.0 - 1.0) * 0.6;
    rgb += f * uFilm * 0.6 * w;
  }

  gl_FragColor = vec4(clamp(rgb, 0.0, 1.0), color.a);
}
"""

@OptIn(UnstableApi::class)
internal fun createFxProgram(): GlProgram {
    try {
        val p = GlProgram(FX_VERTEX_SHADER, FX_FRAGMENT_SHADER)
        p.setBufferAttribute(
            "aFramePosition",
            GlUtil.getNormalizedCoordinateBounds(),
            GlUtil.HOMOGENEOUS_COORDINATE_VECTOR_SIZE
        )
        return p
    } catch (e: Exception) {
        throw VideoFrameProcessingException(e)
    }
}

@OptIn(UnstableApi::class)
internal class AdjustFxShaderProgram(
    private val adj: Adjust,
    useHdr: Boolean
) : BaseGlShaderProgram(useHdr, 1) {
    private val program: GlProgram = createFxProgram()
    private var frameW = 1f
    private var frameH = 1f

    override fun configure(inputWidth: Int, inputHeight: Int): MediaSize {
        frameW = inputWidth.toFloat()
        frameH = inputHeight.toFloat()
        return MediaSize(inputWidth, inputHeight)
    }

    override fun drawFrame(inputTexId: Int, presentationTimeUs: Long) {
        try {
            program.use()
            program.setSamplerTexIdUniform("uTexSampler", inputTexId, 0)
            program.setFloatsUniform("uRes", floatArrayOf(frameW, frameH))
            program.setFloatUniform("uVignette", adj.vignette)
            program.setFloatUniform("uSharpen", adj.sharpen)
            program.setFloatUniform("uGrain", adj.grain)
            program.setFloatUniform("uFilm", adj.filmGrain)
            program.setFloatUniform("uSeed", ((presentationTimeUs / 16667L) % 997L).toFloat())
            program.setFloatUniform("uFilmSeed", ((presentationTimeUs / 41667L) % 997L).toFloat())
            program.bindAttributesAndUniforms()
            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
        } catch (e: Exception) {
            throw VideoFrameProcessingException(e)
        }
    }

    override fun release() {
        super.release()
        try {
            program.delete()
        } catch (e: Exception) {
            throw VideoFrameProcessingException(e)
        }
    }
}

@OptIn(UnstableApi::class)
internal class AdjustFxEffect(private val adj: Adjust) : GlEffect {
    override fun toGlShaderProgram(context: Context, useHdr: Boolean): GlShaderProgram =
        AdjustFxShaderProgram(adj, useHdr)
}


// ───────────────────────── Audio gain + fade processor (export) ─────────────────────────
// ───────────────────────── Blur / Mosaic area (export, GL shader) ─────────────────────────
internal class RegionSpec(
    val cx: Float, val cy: Float,      // কেন্দ্র (px, নিচের-বাঁ কোণ মূল)
    val hw: Float, val hh: Float,      // অর্ধেক প্রস্থ / উচ্চতা (px)
    val rot: Float,                    // রোটেশন (রেডিয়ান, ঘড়ির কাঁটার দিকে)
    val mode: Int,                     // 1 = blur, 2 = mosaic, 3 = mosaic + blur
    val radius: Float, val block: Float
)

internal const val RG_FRAGMENT_SHADER = """
precision highp float;
uniform sampler2D uTexSampler;
uniform vec2 uRes;
uniform vec4 uRA0; uniform vec4 uRB0;
uniform vec4 uRA1; uniform vec4 uRB1;
uniform vec4 uRA2; uniform vec4 uRB2;
varying vec2 vTexSamplingCoord;

vec3 samp(vec2 p, float mosaic, float blk) {
  if (mosaic > 0.5) { p = (floor(p / blk) + 0.5) * blk; }
  return texture2D(uTexSampler, clamp(p / uRes, vec2(0.0), vec2(1.0))).rgb;
}

vec3 applyRegion(vec3 base, vec2 p, vec4 A, vec4 B) {
  float mode = B.y;
  if (mode < 0.5) return base;
  vec2 d = p - A.xy;
  float c = cos(B.x);
  float s = sin(B.x);
  vec2 l = vec2(d.x * c - d.y * s, d.x * s + d.y * c);
  if (abs(l.x) > A.z || abs(l.y) > A.w) return base;
  float m = (mode > 1.5) ? 1.0 : 0.0;
  float blurOn = (mode < 1.5 || mode > 2.5) ? 1.0 : 0.0;
  float blk = max(B.w, 2.0);
  if (blurOn < 0.5) return samp(p, m, blk);
  float r = max(B.z, 1.0);
  vec3 acc = samp(p, m, blk);
  float wsum = 1.0;
  for (int i = 1; i <= 24; i++) {
    float fi = float(i);
    float rad = r * sqrt(fi / 24.0);
    float ang = fi * 2.399963;
    vec2 o = vec2(cos(ang), sin(ang)) * rad;
    acc += samp(p + o, m, blk);
    wsum += 1.0;
  }
  return acc / wsum;
}

void main() {
  vec2 p = vTexSamplingCoord * uRes;
  vec4 col = texture2D(uTexSampler, vTexSamplingCoord);
  vec3 rgb = col.rgb;
  rgb = applyRegion(rgb, p, uRA0, uRB0);
  rgb = applyRegion(rgb, p, uRA1, uRB1);
  rgb = applyRegion(rgb, p, uRA2, uRB2);
  gl_FragColor = vec4(clamp(rgb, 0.0, 1.0), col.a);
}
"""

@OptIn(UnstableApi::class)
internal fun createRegionProgram(): GlProgram {
    try {
        val p = GlProgram(FX_VERTEX_SHADER, RG_FRAGMENT_SHADER)
        p.setBufferAttribute(
            "aFramePosition",
            GlUtil.getNormalizedCoordinateBounds(),
            GlUtil.HOMOGENEOUS_COORDINATE_VECTOR_SIZE
        )
        return p
    } catch (e: Exception) {
        throw VideoFrameProcessingException(e)
    }
}

@OptIn(UnstableApi::class)
internal class RegionFxShaderProgram(
    private val regionsAt: (Long, Int, Int) -> List<RegionSpec>,
    useHdr: Boolean
) : BaseGlShaderProgram(useHdr, 1) {
    private val program: GlProgram = createRegionProgram()
    private var frameW = 1f
    private var frameH = 1f
    private val zero = floatArrayOf(0f, 0f, 0f, 0f)

    override fun configure(inputWidth: Int, inputHeight: Int): MediaSize {
        frameW = inputWidth.toFloat()
        frameH = inputHeight.toFloat()
        return MediaSize(inputWidth, inputHeight)
    }

    override fun drawFrame(inputTexId: Int, presentationTimeUs: Long) {
        try {
            val list = regionsAt(presentationTimeUs, frameW.toInt(), frameH.toInt())
            program.use()
            program.setSamplerTexIdUniform("uTexSampler", inputTexId, 0)
            program.setFloatsUniform("uRes", floatArrayOf(frameW, frameH))
            for (i in 0 until 3) {
                val r = list.getOrNull(i)
                if (r != null) {
                    program.setFloatsUniform("uRA$i", floatArrayOf(r.cx, r.cy, r.hw, r.hh))
                    program.setFloatsUniform("uRB$i", floatArrayOf(r.rot, r.mode.toFloat(), r.radius, r.block))
                } else {
                    program.setFloatsUniform("uRA$i", zero)
                    program.setFloatsUniform("uRB$i", zero)
                }
            }
            program.bindAttributesAndUniforms()
            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
        } catch (e: Exception) {
            throw VideoFrameProcessingException(e)
        }
    }

    override fun release() {
        super.release()
        try {
            program.delete()
        } catch (e: Exception) {
            throw VideoFrameProcessingException(e)
        }
    }
}

@OptIn(UnstableApi::class)
internal class RegionFxEffect(private val regionsAt: (Long, Int, Int) -> List<RegionSpec>) : GlEffect {
    override fun toGlShaderProgram(context: Context, useHdr: Boolean): GlShaderProgram =
        RegionFxShaderProgram(regionsAt, useHdr)
}

// ───────────────────────── Eye icon (layer hide / show) ─────────────────────────
@Composable
internal fun EyeIcon(open: Boolean, modifier: Modifier = Modifier, tint: Color = Color.White) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val sw = 1.3.dp.toPx()
        if (open) {
            val p = Path().apply {
                moveTo(0f, h / 2f)
                quadraticBezierTo(w / 2f, -h * 0.3f, w, h / 2f)
                quadraticBezierTo(w / 2f, h * 1.3f, 0f, h / 2f)
                close()
            }
            drawPath(p, tint, style = DrawStroke(width = sw, join = StrokeJoin.Round))
            drawCircle(tint, radius = h * 0.2f, center = Offset(w / 2f, h / 2f))
        } else {
            val p = Path().apply {
                moveTo(0f, h * 0.35f)
                quadraticBezierTo(w / 2f, h * 0.95f, w, h * 0.35f)
            }
            drawPath(p, tint, style = DrawStroke(width = sw, cap = StrokeCap.Round))
            for (i in 0..2) {
                val x = w * (0.2f + 0.3f * i)
                drawLine(tint, Offset(x, h * 0.62f), Offset(x + (i - 1) * w * 0.06f, h * 0.9f), sw, StrokeCap.Round)
            }
        }
    }
}
@OptIn(UnstableApi::class)
internal class GainAudioProcessor(
    private val volume: Float,
    private val fadeInMs: Long,
    private val fadeOutMs: Long,
    private val durationMs: Long
) : BaseAudioProcessor() {
    private var sampleRate = 44100
    private var channels = 2
    private var isFloat = false
    private var framesDone = 0L

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        when (inputAudioFormat.encoding) {
            C.ENCODING_PCM_16BIT -> isFloat = false
            C.ENCODING_PCM_FLOAT -> isFloat = true
            else -> throw AudioProcessor.UnhandledAudioFormatException(inputAudioFormat)
        }
        sampleRate = inputAudioFormat.sampleRate.coerceAtLeast(1)
        channels = inputAudioFormat.channelCount.coerceAtLeast(1)
        framesDone = 0L
        return inputAudioFormat
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val bytesPerSample = if (isFloat) 4 else 2
        val frameBytes = bytesPerSample * channels
        val remaining = inputBuffer.remaining()
        val frames = remaining / frameBytes
        if (frames == 0) {
            inputBuffer.position(inputBuffer.limit())
            return
        }

        // ── Rust path (দ্রুত, SIMD) ──
        if (MasterCutAudio.isLoaded && remaining == frames * frameBytes) {
            val startPos = inputBuffer.position()
            val inputBytes = ByteArray(remaining)
            inputBuffer.get(inputBytes)

            val result = try {
                MasterCutAudio.processGainNative(
                    inputBytes, sampleRate, channels, isFloat,
                    volume, fadeInMs, fadeOutMs, durationMs, framesDone
                )
            } catch (t: Throwable) {
                null
            }

            if (result != null && result.size == remaining) {
                val out = replaceOutputBuffer(remaining)
                out.put(result)
                framesDone += frames
                out.flip()
                return
            }

            // Rust ব্যর্থ হলে buffer rewind → Kotlin fallback
            inputBuffer.position(startPos)
        }

        // ── Kotlin fallback (Rust না থাকলে বা error হলে) ──
        val out = replaceOutputBuffer(frames * frameBytes)
        repeat(frames) {
            val tMs = framesDone * 1000.0 / sampleRate
            var fade = 1.0
            if (fadeInMs > 0 && tMs < fadeInMs) fade = minOf(fade, tMs / fadeInMs)
            val remain = durationMs - tMs
            if (fadeOutMs > 0 && remain < fadeOutMs) fade = minOf(fade, remain.coerceAtLeast(0.0) / fadeOutMs)
            val g = (volume * fade).toFloat()
            repeat(channels) {
                if (isFloat) {
                    out.putFloat(inputBuffer.getFloat() * g)
                } else {
                    val s = (inputBuffer.getShort() * g).toInt().coerceIn(-32768, 32767)
                    out.putShort(s.toShort())
                }
            }
            framesDone++
        }
        inputBuffer.position(inputBuffer.limit())
        out.flip()
    }
}