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

// ───────────────────────── Multi-layer Export (MP4) ─────────────────────────
internal class SeqMeta(val isOverlay: Boolean, val clips: List<Clip>)

@OptIn(UnstableApi::class)
class ExportManager(private val context: Context, private val state: EditorState) {
    var running by mutableStateOf(false)
        private set
    var progress by mutableFloatStateOf(0f)
        private set

    private val mainHandler = Handler(Looper.getMainLooper())
    private val progressHolder = ProgressHolder()
    private var transformer: Transformer? = null
    private var currentFile: File? = null

    private val progressTicker = object : Runnable {
        override fun run() {
            val t = transformer ?: return
            if (t.getProgress(progressHolder) == Transformer.PROGRESS_STATE_AVAILABLE) {
                progress = progressHolder.progress / 100f
                state.status = "Exporting ${progressHolder.progress}%"
            }
            if (running) mainHandler.postDelayed(this, 300)
        }
    }

    fun start(outputHeight: Int) {
        if (running) return
        val trackById = state.tracks.associateBy { it.id }

        // ভিডিও/অডিও ট্র্যাকের ক্লিপ + ওভারলে ট্র্যাকের ভিডিও ক্লিপ
        val exportable = state.clips.filter { c ->
            val t = trackById[c.trackId] ?: return@filter false
            !t.isHidden && c.uri != null && !c.missing && when (t.category) {
                TrackCategory.VIDEO, TrackCategory.AUDIO -> true
                TrackCategory.OVERLAY -> c.isVideoOverlay
            }
        }
        if (exportable.isEmpty()) {
            state.status = "Nothing to export"
            return
        }
        state.isPlaying = false

        val t0 = exportable.minOf { it.startMs }
        val outputWidth = ((outputHeight * state.selectedRatio.ratio) / 2).toInt() * 2

        // সিকোয়েন্সের ক্রম: নিচের ভিডিও আগে, ওপরের পরে, তারপর ওভারলে ভিডিও, শেষে শুধু অডিও।
        // (ভিডিও সিকোয়েন্সগুলো তালিকার শুরুতে থাকে বলে compositor-এর inputId ঠিক থাকে)
        val sequences = mutableListOf<EditedMediaItemSequence>()
        val metas = mutableListOf<SeqMeta>()

        state.tracks.filter { it.category == TrackCategory.VIDEO }.reversed().forEach { track ->
            buildSequence(exportable, track, t0)?.let { sequences.add(it); metas.add(SeqMeta(false, emptyList())) }
        }
        state.tracks.filter { it.category == TrackCategory.OVERLAY }.reversed().forEach { track ->
            val cl = exportable.filter { it.trackId == track.id }
            buildSequence(exportable, track, t0)?.let { sequences.add(it); metas.add(SeqMeta(true, cl)) }
        }
        state.tracks.filter { it.category == TrackCategory.AUDIO }.forEach { track ->
            buildSequence(exportable, track, t0)?.let { sequences.add(it) }
        }
        if (sequences.isEmpty()) {
            state.status = "Nothing to export"
            return
        }

        // ইমেজ ও টেক্সট ওভারলে
        val overlayTrackOrder = state.tracks.filter { it.category == TrackCategory.OVERLAY }.map { it.id }
        val overlayTrackIds = state.tracks.filter { it.category == TrackCategory.OVERLAY && !it.isHidden }.map { it.id }.toSet()
        // স্তরক্রম: নিচের ট্র্যাক আগে আঁকা, ওপরের ট্র্যাক পরে (উপরে); একই ট্র্যাকে id ধরে — প্রিভিউর সাথে একই নিয়ম
        val staticOverlayClips = state.clips.filter {
            it.trackId in overlayTrackIds && !it.isVideoOverlay && !it.missing && it.regionFx == null &&
                    (it.uri != null || it.textOverlay != null || it.overlayFx != null)
        }.sortedWith(
            compareByDescending<Clip> { overlayTrackOrder.indexOf(it.trackId) }.thenBy { it.id }
        )

        val empty = createBitmap(1, 1, Bitmap.Config.ARGB_8888)
        val shownSettings = StaticOverlaySettings.Builder().build()
        val hiddenSettings = StaticOverlaySettings.Builder().setAlphaScale(0f).build()

        val textureOverlays = mutableListOf<TextureOverlay>()
        for (clip in staticOverlayClips) {
            var cached: Bitmap? = null
            var failed = false
            val ctx = context
            textureOverlays.add(object : BitmapOverlay() {
                private fun isActive(us: Long): Boolean {
                    val ms = t0 + us / 1000L
                    return ms >= clip.startMs && ms < clip.endMs
                }

                override fun getBitmap(presentationTimeUs: Long): Bitmap {
                    if (!isActive(presentationTimeUs) || failed) return empty
                    val existing = cached
                    if (existing != null) return existing
                    val made = renderOverlayBitmap(ctx, clip, outputWidth, outputHeight, state.selectedRatio.ratio)
                    if (made == null) {
                        failed = true
                        return empty
                    }
                    cached = made
                    return made
                }

                override fun getOverlaySettings(presentationTimeUs: Long): OverlaySettings {
                    if (!isActive(presentationTimeUs) || failed) return hiddenSettings
                    val fx = clipFx(clip, t0 + presentationTimeUs / 1000L - clip.startMs)
                    return if (fx.isIdentity && clip.opacity >= 1f) shownSettings
                    else staticFxSettings(
                        fx, clip.opacity,
                        clip.offsetX * outputHeight / (outputWidth / 2f),
                        -clip.offsetY * 2f
                    )
                }
            })
        }

        val compositionEffects = mutableListOf<Effect>()
        compositionEffects.add(
            Presentation.createForWidthAndHeight(outputWidth, outputHeight, Presentation.LAYOUT_SCALE_TO_FIT)
        )

        // ভিডিও ট্র্যাকের ট্রান্সিশন (ফেড / ফ্ল্যাশ / জুম / স্লাইড) — টাইমলাইনের সময় ধরে পুরো ফ্রেমে
        val videoTrackOrder = state.tracks.filter { it.category == TrackCategory.VIDEO }.map { it.id }
        val videoClipsTopFirst = exportable
            .filter { it.trackId in videoTrackOrder }
            .sortedBy { videoTrackOrder.indexOf(it.trackId) }
        if (videoClipsTopFirst.any { it.transIn != TransitionType.NONE || it.transOut != TransitionType.NONE || it.keyframes.isNotEmpty() }) {
            fun videoFxAt(us: Long): TransFx {
                val ms = t0 + us / 1000L
                val c = videoClipsTopFirst.firstOrNull { ms >= it.startMs && ms < it.endMs } ?: return NO_FX
                return clipFx(c, ms - c.startMs)
            }

            compositionEffects.add(object : MatrixTransformation {
                override fun getMatrix(presentationTimeUs: Long): Matrix {
                    val fx = videoFxAt(presentationTimeUs)
                    val m = Matrix()
                    if (fx.scale != 1f) m.postScale(fx.scale, fx.scale)
                    if (fx.tx != 0f || fx.ty != 0f) m.postTranslate(fx.tx * 2f, -fx.ty * 2f)
                    return m
                }
            })

            compositionEffects.add(object : RgbMatrix {
                override fun getMatrix(presentationTimeUs: Long, useHdr: Boolean): FloatArray {
                    val fx = videoFxAt(presentationTimeUs)
                    val k = (1f - fx.darken) * (1f - fx.whiten)
                    val w = fx.whiten
                    // 4x4 কলাম-মেজর: শেষ কলাম = ধ্রুবক যোগ (সাদা ফ্ল্যাশের জন্য)
                    return floatArrayOf(
                        k, 0f, 0f, 0f,
                        0f, k, 0f, 0f,
                        0f, 0f, k, 0f,
                        w, w, w, 1f
                    )
                }
            })
        }

        // Blur / Mosaic এলাকা — ভিডিও (ও ওভারলে ভিডিও) এর ওপর, ছবি/টেক্সটের নিচে
        val regionClips = state.clips.filter { c ->
            c.regionFx != null && trackById[c.trackId]?.let { it.category == TrackCategory.OVERLAY && !it.isHidden } == true
        }
        if (regionClips.isNotEmpty()) {
            compositionEffects.add(RegionFxEffect { us, fw, fh ->
                val ms = t0 + us / 1000L
                val unitPx = fh.toFloat()
                regionClips.filter { ms >= it.startMs && ms < it.endMs }.take(3).map { c ->
                    val sy = c.scale * c.stretchY
                    val cxDown = fw / 2f + c.offsetX * unitPx
                    val cyDown = fh / 2f + c.offsetY * unitPx
                    RegionSpec(
                        cx = cxDown,
                        cy = fh - cyDown,
                        hw = REGION_W * unitPx * c.scale / 2f,
                        hh = REGION_H * unitPx * sy / 2f,
                        rot = Math.toRadians(c.rotation.toDouble()).toFloat(),
                        mode = c.regionFx!!.mode,
                        radius = regionRadiusPx(c.regionStrength, unitPx),
                        block = regionBlockPx(c.regionStrength, unitPx)
                    )
                }
            })
        }

        if (textureOverlays.isNotEmpty()) {
            compositionEffects.add(OverlayEffect(ImmutableList.copyOf(textureOverlays)))
        }

        val compositionBuilder = Composition.Builder(sequences)
            .setEffects(Effects(emptyList(), compositionEffects))

        // ওভারলে ভিডিওর পজিশন / সাইজ / রোটেশন (compositor)
        if (metas.any { it.isOverlay }) {
            val aspects = HashMap<Int, Float>()
            metas.filter { it.isOverlay }.flatMap { it.clips }.forEach { aspects[it.id] = readVideoAspect(context, it.uri) }

            compositionBuilder.setVideoCompositorSettings(object : VideoCompositorSettings {
                override fun getOutputSize(inputSizes: List<MediaSize>): MediaSize =
                    MediaSize(outputWidth, outputHeight)

                override fun getOverlaySettings(inputId: Int, presentationTimeUs: Long): OverlaySettings {
                    val meta = metas.getOrNull(inputId)
                    if (meta == null || !meta.isOverlay) return StaticOverlaySettings.Builder().build()
                    val ms = t0 + presentationTimeUs / 1000L
                    val clip = meta.clips.firstOrNull { ms >= it.startMs && ms < it.endMs }
                        ?: return hiddenSettings

                    val aspect = aspects[clip.id] ?: (16f / 9f)
                    val boxW = VID_W * outputHeight
                    val boxH = VID_H * outputHeight
                    val w0: Float
                    val h0: Float
                    if (aspect > boxW / boxH) { w0 = boxW; h0 = boxW / aspect } else { h0 = boxH; w0 = boxH * aspect }
                    val w = w0 * clip.scale
                    val h = h0 * clip.scale * clip.stretchY

                    val fx = clipFx(clip, ms - clip.startMs)
                    val sw = w * fx.scale / outputWidth
                    val sh = h * fx.scale / outputHeight
                    val axTotal = clip.offsetX * outputHeight / (outputWidth / 2f) + fx.tx * 2f
                    val ayTotal = -clip.offsetY * outputHeight / (outputHeight / 2f) - fx.ty * 2f
                    val ax = splitAnchor(axTotal, sw)
                    val ay = splitAnchor(ayTotal, sh)
                    val alpha = ((1f - fx.darken) * (1f - fx.whiten) * clip.opacity).coerceIn(0f, 1f)
                    return StaticOverlaySettings.Builder()
                        .setScale(sw, sh)
                        .setAlphaScale(alpha)
                        .setRotationDegrees(-clip.rotation)
                        .setBackgroundFrameAnchor(ax.bg, ay.bg)
                        .setOverlayFrameAnchor(ax.ov, ay.ov)
                        .build()
                }
            })
        }

        val composition = compositionBuilder.build()

        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val file = File(dir, "MasterCut_$stamp.mp4")
        currentFile = file

        val listener = object : Transformer.Listener {
            override fun onCompleted(composition: Composition, result: ExportResult) {
                finishRunning()
                progress = 1f
                state.status = "Export done - saving..."
                saveToGallery(file)
            }

            override fun onError(composition: Composition, result: ExportResult, exception: ExportException) {
                finishRunning()
                exception.printStackTrace()
                state.status = "Export error: " + (exception.message ?: "unknown")
                file.delete()
            }
        }

        try {
            val t = Transformer.Builder(context).addListener(listener).build()
            transformer = t
            running = true
            progress = 0f
            state.status = "Exporting 0%"
            t.start(composition, file.absolutePath)
            mainHandler.postDelayed(progressTicker, 300)
        } catch (e: Exception) {
            e.printStackTrace()
            finishRunning()
            state.status = "Export error: " + (e.message ?: "unknown")
        }
    }

    fun cancel() {
        if (!running) return
        transformer?.cancel()
        finishRunning()
        currentFile?.delete()
        state.status = "Export cancelled"
    }

    private fun finishRunning() {
        running = false
        mainHandler.removeCallbacks(progressTicker)
        transformer = null
    }

    private fun buildSequence(clips: List<Clip>, track: TrackInfo, t0: Long): EditedMediaItemSequence? {
        val sorted = clips.filter { it.trackId == track.id }.sortedBy { it.startMs }
        if (sorted.isEmpty()) return null

        val trackTypes =
            if (track.category == TrackCategory.AUDIO) setOf(C.TRACK_TYPE_AUDIO)
            else setOf(C.TRACK_TYPE_AUDIO, C.TRACK_TYPE_VIDEO)
        val builder = EditedMediaItemSequence.Builder(trackTypes)

        var cursor = t0
        var added = 0
        for (c in sorted) {
            // নীরব (mute / volume 0) অডিও-ট্র্যাক ক্লিপ: setRemoveVideo + setRemoveAudio একসাথে দিলে Media3 এরর দেয়।
            // তাই এটা বাদ দিই — cursor না সরালে পরের আসল ক্লিপের আগে গ্যাপ নিজে থেকেই বসে (শেষে গ্যাপ থাকে না)।
            if (track.category == TrackCategory.AUDIO && (track.isMuted || c.volume <= 0f)) continue
            val gapMs = c.startMs - cursor
            if (gapMs >= MIN_GAP_MS) builder.addGap(gapMs * 1000L)
            val mediaItem = MediaItem.Builder()
                .setUri(c.uri)
                .setClippingConfiguration(
                    MediaItem.ClippingConfiguration.Builder()
                        .setStartPositionMs(c.inMs)
                        .setEndPositionMs(c.inMs + c.sourceSpanMs)
                        .build()
                )
                .build()
            val editedBuilder = EditedMediaItem.Builder(mediaItem)
            if (track.category == TrackCategory.AUDIO) editedBuilder.setRemoveVideo(true)

            val finalVol = if (track.isMuted) 0f else c.volume
            val audioProcessors = mutableListOf<AudioProcessor>()
            if (finalVol <= 0f) {
                editedBuilder.setRemoveAudio(true)
            } else if (finalVol != 1f || c.fadeInMs > 0 || c.fadeOutMs > 0) {
                // প্রসেসর সোর্স-সময়ে চলে (গতি-প্রসেসরের আগে), তাই ফেড ও দৈর্ঘ্য speed দিয়ে গুণ করে সোর্স-সময়ে পাঠাই
                val sp = c.speed.toDouble()
                audioProcessors.add(
                    GainAudioProcessor(
                        finalVol,
                        Math.round(c.fadeInMs * sp),
                        Math.round(c.fadeOutMs * sp),
                        c.sourceSpanMs
                    )
                )
            }

            // ভিডিও ট্র্যাকের ক্লিপ ঘোরানো (প্রিভিউর রোটেশন এক্সপোর্টেও প্রয়োগ হবে)
            val videoEffects = mutableListOf<Effect>()
            if (track.category == TrackCategory.VIDEO && c.rotation % 360f != 0f) {
                videoEffects.add(
                    ScaleAndRotateTransformation.Builder().setRotationDegrees(-c.rotation).build()
                )
            }
            // রং-অ্যাডজাস্টমেন্ট (ভিডিও ও PiP ভিডিও ক্লিপ)
            val fxAdj = combineAdjust(c.filter.adjust, c.adj)
            // প্রো লুক (3D LUT): রং-ম্যাট্রিক্সের আগে (প্রিভিউর ক্রমের সাথে মিলিয়ে)
            if (track.category != TrackCategory.AUDIO) {
                fxAdj.look?.let { videoEffects.add(LutFxEffect(it, fxAdj.filterMix)) }
            }
            if (track.category != TrackCategory.AUDIO && !fxAdj.colorDefault) {
                val adjMatrix = buildAdjustMatrix(fxAdj)
                videoEffects.add(object : RgbMatrix {
                    override fun getMatrix(presentationTimeUs: Long, useHdr: Boolean): FloatArray = adjMatrix
                })
            }
            // vignette / sharpen / grain / film grain (একটাই শেডার)
            if (track.category != TrackCategory.AUDIO && !fxAdj.fxDefault) {
                videoEffects.add(AdjustFxEffect(fxAdj))
            }
            // গতি: Media3 1.9+ এর setSpeed(SpeedProvider) — ভিডিও ও অডিও একসাথে (পিচ ঠিক রেখে) বদলায়।
            // SpeedProvider সেট করলে পুরনো speed-changing effect (SpeedChangeEffect/Sonic) ব্যবহার করা যায় না।
            if (c.speed != 1f) {
                val sp = c.speed
                editedBuilder.setSpeed(object : SpeedProvider {
                    override fun getSpeed(presentationTimeUs: Long): Float = sp
                    override fun getNextSpeedChangeTimeUs(timeUs: Long): Long = C.TIME_UNSET
                })
                // দ্রুত গতিতে আউটপুটের ফ্রেম-রেট যেন অতিরিক্ত না বাড়ে
                if (track.category != TrackCategory.AUDIO && sp > 1f) editedBuilder.setFrameRate(60)
            }
            if (audioProcessors.isNotEmpty() || videoEffects.isNotEmpty()) {
                editedBuilder.setEffects(Effects(audioProcessors, videoEffects))
            }

            builder.addItem(editedBuilder.build())
            added++
            cursor = c.endMs
        }
        // শুধু গ্যাপের (বা খালি) সিকোয়েন্স সমস্যা করে, তাই সেটা বাদ
        if (added == 0) return null
        return builder.build()
    }

    private fun saveToGallery(file: File) {
        Thread {
            val message = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val resolver = context.contentResolver
                    val values = ContentValues().apply {
                        put(MediaStore.Video.Media.DISPLAY_NAME, file.name)
                        put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                        put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/MasterCut")
                        put(MediaStore.Video.Media.IS_PENDING, 1)
                    }
                    val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                    if (uri == null) {
                        "Failed to save gallery"
                    } else {
                        resolver.openOutputStream(uri)?.use { out ->
                            file.inputStream().use { it.copyTo(out) }
                        }
                        values.clear()
                        values.put(MediaStore.Video.Media.IS_PENDING, 0)
                        resolver.update(uri, values, null, null)
                        "Saved: Movies/MasterCut"
                    }
                } else {
                    val dir = context.getExternalFilesDir(Environment.DIRECTORY_MOVIES) ?: context.filesDir
                    val dest = File(dir, file.name)
                    file.copyTo(dest, overwrite = true)
                    "Saved: ${dest.absolutePath}"
                }
            } catch (e: Exception) {
                e.printStackTrace()
                "Save failed"
            } finally {
                file.delete()
            }
            mainHandler.post { state.status = message }
        }.start()
    }
}
