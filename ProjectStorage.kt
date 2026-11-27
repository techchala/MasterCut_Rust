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

// ───────────────────────── Project save / load (multi-project) ─────────────────────────
data class ProjectMeta(
    val id: String,
    val name: String,
    val ratio: AspectRatio,
    val clipCount: Int,
    val durationMs: Long,
    val modified: Long
)

object ProjectStorage {
    private const val DIR_NAME = "projects"
    private const val LEGACY_FILE = "project.json"

    /** লোডের সময় যে ক্লিপগুলোর ফাইল পাওয়া যায়নি তাদের নাম */
    var lastMissing: List<String> = emptyList()
        private set

    private fun dir(context: Context) = File(context.filesDir, DIR_NAME).apply { mkdirs() }
    private fun fileOf(context: Context, id: String) = File(dir(context), "$id.json")

    private fun migrateLegacy(context: Context) {
        val old = File(context.filesDir, LEGACY_FILE)
        if (!old.exists()) return
        try {
            val dest = fileOf(context, "legacy")
            if (!dest.exists()) old.copyTo(dest)
            old.delete()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun list(context: Context): List<ProjectMeta> {
        migrateLegacy(context)
        val files = dir(context).listFiles { f -> f.extension == "json" } ?: return emptyList()
        return files.mapNotNull { f ->
            try {
                val root = JSONObject(f.readText())
                val arr = root.optJSONArray("clips") ?: JSONArray()
                var maxEnd = 0L
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    maxEnd = maxOf(maxEnd, o.optLong("startMs", 0L) + o.optLong("durationMs", 0L))
                }
                val ratio = try {
                    AspectRatio.valueOf(root.optString("aspectRatio", AspectRatio.RATIO_16_9.name))
                } catch (e: Exception) {
                    AspectRatio.RATIO_16_9
                }
                ProjectMeta(
                    id = f.nameWithoutExtension,
                    name = root.optString("projectName", "Project"),
                    ratio = ratio,
                    clipCount = arr.length(),
                    durationMs = maxOf(15000L, maxEnd + 3000L),
                    modified = f.lastModified()
                )
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }.sortedByDescending { it.modified }
    }

    fun delete(context: Context, id: String) {
        try {
            fileOf(context, id).delete()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun save(context: Context, state: EditorState): Boolean {
        if (state.projectId.isBlank()) return false
        return try {
            val root = JSONObject()
            root.put("version", 8)
            root.put("projectName", state.projectName)
            root.put("aspectRatio", state.selectedRatio.name)
            root.put("nextId", state.nextId)
            root.put("playheadMs", state.playheadMs)
            root.put("zoom", state.zoom.toDouble())
            root.put("rippleOn", state.rippleOn)

            val tracksArr = JSONArray()
            state.tracks.forEach { t ->
                val o = JSONObject()
                o.put("id", t.id)
                o.put("label", t.label)
                o.put("category", t.category.name)
                o.put("isMuted", t.isMuted)
                o.put("isLocked", t.isLocked)
                o.put("isHidden", t.isHidden)
                tracksArr.put(o)
            }
            root.put("tracks", tracksArr)

            val arr = JSONArray()
            state.clips.forEach { c ->
                val o = JSONObject()
                o.put("id", c.id)
                o.put("name", c.name)
                o.put("trackId", c.trackId)
                o.put("startMs", c.startMs)
                o.put("durationMs", c.durationMs)
                o.put("inMs", c.inMs)
                o.put("sourceDurationMs", c.sourceDurationMs)
                if (c.uri != null) o.put("uri", c.uri)
                if (c.textOverlay != null) o.put("textOverlay", c.textOverlay)
                o.put("isVideoOverlay", c.isVideoOverlay)
                if (c.locked) o.put("locked", true)
                o.put("scale", c.scale.toDouble())
                o.put("rotation", c.rotation.toDouble())
                o.put("offsetX", c.offsetX.toDouble())
                o.put("offsetY", c.offsetY.toDouble())
                o.put("volume", c.volume.toDouble())
                o.put("opacity", c.opacity.toDouble())
                if (c.stretchY != 1f) o.put("stretchY", c.stretchY.toDouble())
                if (c.regionFx != null) {
                    o.put("regionFx", c.regionFx.name)
                    o.put("regionStrength", c.regionStrength.toDouble())
                }
                if (c.overlayFx != null) o.put("overlayFx", c.overlayFx.name)
                if (c.speed != 1f) o.put("speed", c.speed.toDouble())
                if (c.blend != ClipBlend.NORMAL) o.put("blend", c.blend.name)
                o.put("fadeInMs", c.fadeInMs)
                o.put("fadeOutMs", c.fadeOutMs)
                o.put("transIn", c.transIn.name)
                o.put("transInMs", c.transInMs)
                o.put("transOut", c.transOut.name)
                o.put("transOutMs", c.transOutMs)
                if (c.filter != FilterPreset.NONE) o.put("filter", c.filter.name)
                if (c.keyframes.isNotEmpty()) o.put("keyframes", keyframesToJson(c.keyframes))
                if (c.textOverlay != null && c.textStyle != TextStyleSpec()) o.put("textStyle", textStyleToJson(c.textStyle))
                if (!c.adj.isDefault) {
                    val ao = JSONObject()
                    ao.put("brightness", c.adj.brightness.toDouble())
                    ao.put("contrast", c.adj.contrast.toDouble())
                    ao.put("saturation", c.adj.saturation.toDouble())
                    ao.put("temperature", c.adj.temperature.toDouble())
                    ao.put("tint", c.adj.tint.toDouble())
                    ao.put("hue", c.adj.hue.toDouble())
                    ao.put("vignette", c.adj.vignette.toDouble())
                    ao.put("sharpen", c.adj.sharpen.toDouble())
                    ao.put("grain", c.adj.grain.toDouble())
                    ao.put("filmGrain", c.adj.filmGrain.toDouble())
                    ao.put("filterMix", c.adj.filterMix.toDouble())
                    o.put("adj", ao)
                }
                arr.put(o)
            }
            root.put("clips", arr)

            val dest = fileOf(context, state.projectId)
            val tmp = File(dest.parentFile, dest.name + ".tmp")
            tmp.writeText(root.toString())
            if (!tmp.renameTo(dest)) {
                dest.writeText(root.toString())
                tmp.delete()
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /** সফল হলে হারানো ক্লিপের সংখ্যা (0 = সব ঠিক), ব্যর্থ হলে -1 */
    fun load(context: Context, state: EditorState, id: String): Int {
        val file = fileOf(context, id)
        if (!file.exists()) return -1
        return try {
            val root = JSONObject(file.readText())
            val version = root.optInt("version", 1)

            val loadedTracks = mutableListOf<TrackInfo>()
            if (root.has("tracks")) {
                val tArr = root.getJSONArray("tracks")
                for (i in 0 until tArr.length()) {
                    val o = tArr.getJSONObject(i)
                    val cat = TrackCategory.valueOf(o.getString("category"))
                    val col = when (cat) {
                        TrackCategory.VIDEO -> Color(0xFFFF4757)
                        TrackCategory.OVERLAY -> Color(0xFF2ED573)
                        TrackCategory.AUDIO -> Color(0xFF1E90FF)
                    }
                    loadedTracks.add(
                        TrackInfo(
                            id = o.getString("id"),
                            label = o.getString("label"),
                            category = cat,
                            color = col,
                            isMuted = o.optBoolean("isMuted", false),
                            isLocked = o.optBoolean("isLocked", false),
                            isHidden = o.optBoolean("isHidden", false)
                        )
                    )
                }
            }

            val arr = root.getJSONArray("clips")
            loadedTracks.filter { it.category == TrackCategory.VIDEO }.toList().forEach { video ->
                val suffix = video.id.removePrefix("V").ifBlank { "1" }
                val fxId = "FX$suffix"
                if (loadedTracks.none { it.id == fxId }) {
                    val index = loadedTracks.indexOfFirst { it.id == video.id }
                    loadedTracks.add((index + 1).coerceIn(0, loadedTracks.size),
                        TrackInfo(fxId, "Overlay FX $suffix", TrackCategory.OVERLAY, Color(0xFF9B59B6)))
                }
            }
            val loaded = mutableListOf<Clip>()
            val missingNames = mutableListOf<String>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val uri = if (o.has("uri")) o.getString("uri") else null
                val textOverlay = if (o.has("textOverlay")) o.getString("textOverlay") else null

                // ফাইল না পেলে ক্লিপ মুছি না — "missing" চিহ্ন দিয়ে রেখে দিই, যাতে সাময়িক সমস্যায় (SD কার্ড, পারমিশন) কাজ না হারায়
                val isMissing = uri != null && !canOpen(context, uri)
                if (isMissing) missingNames.add(o.optString("name", "clip"))
                // সোর্স-দৈর্ঘ্য: সেভ করা থাকলে সেটা, নইলে (পুরনো প্রজেক্ট) ফাইল থেকে পড়ি
                val srcDur = if (o.has("sourceDurationMs")) o.optLong("sourceDurationMs", 0L)
                else if (uri != null && !isMissing && textOverlay == null) readDurationMs(context, uri.toUri())
                else 0L
                // পুরনো সংস্করণে (v<6) offset px ছিল, এখন প্রিভিউ-উচ্চতার ভগ্নাংশ — তাই রিসেট
                val oldOffsets = version < 6
                loaded.add(
                    Clip(
                        id = o.getInt("id"),
                        name = o.getString("name"),
                        trackId = o.optString("trackId", "V1"),
                        startMs = o.getLong("startMs"),
                        durationMs = o.getLong("durationMs"),
                        uri = uri,
                        inMs = o.optLong("inMs", 0L),
                        textOverlay = textOverlay,
                        isVideoOverlay = o.optBoolean("isVideoOverlay", false),
                        scale = o.optDouble("scale", 1.0).toFloat(),
                        rotation = o.optDouble("rotation", 0.0).toFloat(),
                        offsetX = if (oldOffsets) 0f else o.optDouble("offsetX", 0.0).toFloat(),
                        offsetY = if (oldOffsets) 0f else o.optDouble("offsetY", 0.0).toFloat(),
                        volume = o.optDouble("volume", 1.0).toFloat(),
                        opacity = o.optDouble("opacity", 1.0).toFloat(),
                        stretchY = o.optDouble("stretchY", 1.0).toFloat(),
                        regionFx = o.optString("regionFx", "").let { n -> RegionFxType.entries.firstOrNull { it.name == n } },
                        regionStrength = o.optDouble("regionStrength", 0.5).toFloat(),
                        overlayFx = o.optString("overlayFx", "").let { n ->
                            OverlayFxType.entries.firstOrNull { it.name == n }
                        },
                        speed = o.optDouble("speed", 1.0).toFloat().coerceIn(MIN_SPEED, MAX_SPEED),
                        // Blend Mode এক্সপোর্টে নেই, তাই প্রিভিউ-এক্সপোর্ট না মেলা এড়াতে সবসময় Normal
                        blend = ClipBlend.NORMAL,
                        sourceDurationMs = srcDur,
                        missing = isMissing,
                        locked = o.optBoolean("locked", false),
                        fadeInMs = o.optLong("fadeInMs", 0L),
                        fadeOutMs = o.optLong("fadeOutMs", 0L),
                        transIn = parseTransition(o.optString("transIn", "NONE")),
                        transInMs = o.optLong("transInMs", TRANS_DEFAULT_MS),
                        transOut = parseTransition(o.optString("transOut", "NONE")),
                        transOutMs = o.optLong("transOutMs", TRANS_DEFAULT_MS),
                        adj = o.optJSONObject("adj")?.let { ao ->
                            Adjust(
                                brightness = ao.optDouble("brightness", 0.0).toFloat(),
                                contrast = ao.optDouble("contrast", 0.0).toFloat(),
                                saturation = ao.optDouble("saturation", 0.0).toFloat(),
                                temperature = ao.optDouble("temperature", 0.0).toFloat(),
                                tint = ao.optDouble("tint", 0.0).toFloat(),
                                hue = ao.optDouble("hue", 0.0).toFloat(),
                                vignette = ao.optDouble("vignette", 0.0).toFloat(),
                                sharpen = ao.optDouble("sharpen", 0.0).toFloat(),
                                grain = ao.optDouble("grain", 0.0).toFloat(),
                                filmGrain = ao.optDouble("filmGrain", 0.0).toFloat(),
                                filterMix = ao.optDouble("filterMix", 1.0).toFloat()
                            )
                        } ?: Adjust(),
                        filter = o.optString("filter", "NONE").let { n ->
                            FilterPreset.entries.firstOrNull { it.name == n } ?: FilterPreset.NONE
                        },
                        textStyle = o.optJSONObject("textStyle")?.let { textStyleFromJson(it) } ?: TextStyleSpec(),
                        keyframes = keyframesFromJson(o.optJSONArray("keyframes"))
                    )
                )
            }
            val loadedRatio = try {
                AspectRatio.valueOf(root.optString("aspectRatio", AspectRatio.RATIO_16_9.name))
            } catch (e: Exception) {
                AspectRatio.RATIO_16_9
            }
            val loadedName = root.optString("projectName", "Project")

            state.restoreProject(
                id = id,
                savedTracks = loadedTracks,
                savedClips = loaded,
                savedNextId = root.optInt("nextId", 100),
                savedPlayheadMs = root.optLong("playheadMs", 0L),
                savedZoom = root.optDouble("zoom", 1.0).toFloat(),
                savedRipple = root.optBoolean("rippleOn", false),
                savedRatio = loadedRatio,
                savedProjectName = loadedName
            )
            lastMissing = missingNames
            missingNames.size
        } catch (e: Exception) {
            e.printStackTrace()
            -1
        }
    }

    private fun parseTransition(name: String): TransitionType =
        TransitionType.entries.firstOrNull { it.name == name } ?: TransitionType.NONE

    private fun canOpen(context: Context, uriString: String): Boolean {
        return try {
            val uri = uriString.toUri()
            if (uri.scheme == "file") {
                File(uri.path ?: "").exists()
            } else {
                val fd = context.contentResolver.openAssetFileDescriptor(uri, "r")
                fd?.close()
                fd != null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
