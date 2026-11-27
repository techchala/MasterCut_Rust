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

// ───────────────────────── Editor Screen ─────────────────────────
@Composable
fun EditorScreen(state: EditorState, exporter: ExportManager, onBackToWelcome: () -> Unit) {
    val context = LocalContext.current
    var showTextDialog by remember { mutableStateOf(false) }

    val view = LocalView.current
    LaunchedEffect(exporter.running) { view.keepScreenOn = exporter.running }

    var pickedVideoUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var previewVideoUri by remember { mutableStateOf<Uri?>(null) }
    var showMediaSelection by remember { mutableStateOf(false) }

    fun addOverlayImage(uri: Uri) {
        val savedUri = try {
            val dir = File(context.filesDir, "overlays").apply { mkdirs() }
            val stamp = "${System.currentTimeMillis()}_${System.nanoTime()}"
            val file = File(dir, "overlay_$stamp.png")
            context.contentResolver.openInputStream(uri)?.use { input ->
                file.outputStream().use { output -> input.copyTo(output) }
            }
            Uri.fromFile(file).toString()
        } catch (e: Exception) {
            e.printStackTrace()
            uri.toString()
        }
        state.addMediaToActiveTrack(savedUri, 3000L, customName = "Image", category = TrackCategory.OVERLAY)
    }

    fun addImageToVideoLayer(uri: Uri) {
        val savedUri = try {
            val dir = File(context.filesDir, "overlays").apply { mkdirs() }
            val stamp = "${System.currentTimeMillis()}_${System.nanoTime()}"
            val file = File(dir, "vidlayer_$stamp.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                file.outputStream().use { output -> input.copyTo(output) }
            }
            Uri.fromFile(file).toString()
        } catch (e: Exception) {
            e.printStackTrace()
            uri.toString()
        }
        state.addMediaToActiveTrack(
            savedUri, 3000L,
            customName = "Image",
            category = TrackCategory.VIDEO,
            sourceDurationMs = 0L
        )
    }

    val videoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(50)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            val videos = mutableListOf<Uri>()
            val images = mutableListOf<Uri>()
            uris.forEach { uri ->
                val mimeType = context.contentResolver.getType(uri).orEmpty()
                if (mimeType.startsWith("video/")) videos.add(uri) else images.add(uri)
            }
            images.forEach { addImageToVideoLayer(it) }
            if (videos.isNotEmpty()) {
                pickedVideoUris = videos.distinct()
                previewVideoUri = null
                showMediaSelection = true
            } else if (images.isNotEmpty()) {
                state.status = "Added ${images.size} image(s) to video layer"
            }
        }
    }

    val overlayVideoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) importMedia(context, state, uri, isVideoOverlay = true, category = TrackCategory.OVERLAY)
    }

    // একটি Gallery picker থেকেই Image অথবা Video — দুটোই Overlay হিসেবে নেওয়া যাবে।
    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(50)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            uris.forEach { uri ->
                val mimeType = context.contentResolver.getType(uri).orEmpty()
                if (mimeType.startsWith("video/")) {
                    importMedia(context, state, uri, isVideoOverlay = true, category = TrackCategory.OVERLAY)
                } else {
                    addOverlayImage(uri)
                }
            }
        }
    }

    // একটি Files picker থেকেই Image অথবা Video নির্বাচন করা যাবে।
    val imageFilePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            uris.forEach { uri ->
                val mimeType = context.contentResolver.getType(uri).orEmpty()
                if (mimeType.startsWith("video/")) {
                    importMedia(context, state, uri, isVideoOverlay = true, category = TrackCategory.OVERLAY)
                } else {
                    addOverlayImage(uri)
                }
            }
        }
    }

    // পুরোনো আলাদা Video picker আর দরকার নেই; callback compatibility-র জন্য
    // declaration রাখা হয়েছে, কিন্তু Overlay menu থেকে এটি ব্যবহার করা হয় না।
    val overlayVideoFilePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) importMedia(context, state, uri, isVideoOverlay = true, category = TrackCategory.OVERLAY)
    }

    val audioPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) importMedia(context, state, uri, category = TrackCategory.AUDIO)
    }
    val videoFilePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            val videos = mutableListOf<Uri>()
            val images = mutableListOf<Uri>()
            uris.forEach { uri ->
                val mimeType = context.contentResolver.getType(uri).orEmpty()
                if (mimeType.startsWith("video/")) videos.add(uri) else images.add(uri)
            }
            images.forEach { addImageToVideoLayer(it) }
            if (videos.isNotEmpty()) {
                pickedVideoUris = videos.distinct()
                previewVideoUri = null
                showMediaSelection = true
            } else if (images.isNotEmpty()) {
                state.status = "Added ${images.size} image(s) to video layer"
            }
        }
    }

    val fontPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val (name, error) = CustomFonts.import(context, uri)
            if (name != null) {
                state.fontsVersion++
                // বাছাই করা টেক্সটের খসড়ায় সঙ্গে সঙ্গে নতুন ফন্ট বসানো
                val d = state.textDraft
                if (d != null) state.textDraft = d.first to d.second.copy(customFont = name)
                state.status = "Font added: ${CustomFonts.label(name)}"
            } else {
                state.status = error ?: "Font import failed"
                Toast.makeText(context, error ?: "Font import failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // ভলিউম + fade (প্রিভিউতে সর্বোচ্চ 100%, 100% এর উপরের অংশ শুধু এক্সপোর্টে কাজ করে)
    if (showMediaSelection) {
        MediaSelectionDialog(
            uris = pickedVideoUris,
            previewUri = previewVideoUri,
            onPreview = { previewVideoUri = it },
            onBackToList = { previewVideoUri = null },
            onAddOne = { uri ->
                importMedia(context, state, uri, category = TrackCategory.VIDEO)
                pickedVideoUris = pickedVideoUris.filterNot { it == uri }
                previewVideoUri = null
                if (pickedVideoUris.isEmpty()) showMediaSelection = false
            },
            onAddAll = {
                val toAdd = pickedVideoUris.toList()
                toAdd.forEach { importMedia(context, state, it, category = TrackCategory.VIDEO) }
                pickedVideoUris = emptyList()
                previewVideoUri = null
                showMediaSelection = false
            },
            onClose = { showMediaSelection = false }
        )
    }

    LaunchedEffect(Unit) {
        snapshotFlow {
            listOf(state.clips, state.tracks, state.zoom, state.rippleOn, state.projectName, state.selectedRatio)
        }
            .drop(1)
            .collectLatest {
                delay(500.milliseconds)
                // ফাইল লেখা মেইন থ্রেডে নয়
                withContext(Dispatchers.IO) { ProjectStorage.save(context, state) }
            }
    }

    LaunchedEffect(state.isPlaying) {
        if (!state.isPlaying) return@LaunchedEffect
        if (state.playheadMs >= state.totalMs) state.playheadMs = 0L
        var last = withFrameMillis { it }
        while (state.isPlaying) {
            val now = withFrameMillis { it }
            state.playheadMs += now - last
            last = now
            if (state.playheadMs >= state.totalMs) {
                state.playheadMs = state.totalMs
                state.isPlaying = false
            }
        }
    }

    // টেক্সট পরে সম্পাদনা
    state.textEditId?.let { editId ->
        val editClip = state.clips.firstOrNull { it.id == editId }
        if (editClip?.textOverlay != null) {
            TextInputDialog(
                title = "Edit Text",
                initial = editClip.textOverlay,
                confirmLabel = "Save",
                onDismiss = { state.textEditId = null },
                onConfirm = { t ->
                    state.setClipText(editId, t)
                    state.textEditId = null
                }
            )
        }
    }

    if (showTextDialog) {
        TextInputDialog(
            onDismiss = { showTextDialog = false },
            onConfirm = { text ->
                state.addTextOverlay(text)
                showTextDialog = false
            }
        )
    }

    if (state.panel == FX_PANEL) {
        TransitionDialog(state)
    }

    Column(modifier = Modifier.fillMaxSize().background(BgDark).safeDrawingPadding()) {
        if (state.timelineFullscreen) {
            Timeline(state, Modifier.fillMaxSize())
        } else {
            Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PanelDark)
                        .padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SideActionBar(state, onHomeClick = onBackToWelcome)

                    SideInfoPanel(state, modifier = Modifier.width(90.dp).fillMaxHeight())

                    PreviewArea(
                        state = state,
                        exporter = exporter,
                        onPickVideo = {
                            videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                        },
                        onPickVideoFile = { videoFilePicker.launch(arrayOf("video/*", "image/*")) },
                        onPickAudio = { audioPicker.launch(arrayOf("audio/*")) },
                        onPickImage = {
                            imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                        },
                        onPickOverlayVideo = {
                            overlayVideoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                        },
                        onPickImageFile = { imageFilePicker.launch(arrayOf("image/*", "video/*")) },
                        onPickOverlayVideoFile = { overlayVideoFilePicker.launch(arrayOf("video/*")) },
                        onAddText = { showTextDialog = true },
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )

                    val selClip = state.selectedClip
                    val track = state.tracks.firstOrNull { it.id == selClip?.trackId }
                    val isAudio = track != null && (track.category == TrackCategory.AUDIO || track.category == TrackCategory.VIDEO || (track.category == TrackCategory.OVERLAY && selClip?.isVideoOverlay == true))

                    // ওভারলে-ভিডিওতে ভলিউম ও Properties (Opacity/Scale/Rotate) দুটোই লাগে — তাই প্যানেলে টগল বাটন আছে
                    val overlayVideoSel = selClip != null && track?.category == TrackCategory.OVERLAY && selClip.isVideoOverlay
                    if (selClip != null && isAudio && !(overlayVideoSel && state.showOverlayProps)) {
                        VolumeAudioPanel(state, modifier = Modifier.padding(start = 8.dp).width(90.dp).fillMaxHeight())
                    } else {
                        PropertiesPanel(state, modifier = Modifier.padding(start = 8.dp).width(90.dp).fillMaxHeight())
                    }

                    RightPanel(state, Modifier.fillMaxHeight().width(120.dp))
                }

                if (state.panel == FX_ADJUST_PANEL) {
                    AdjustPanel(state, Modifier.align(Alignment.CenterEnd))
                } else if (state.panel == FX_FILTER_PANEL) {
                    FilterPanel(state, Modifier.align(Alignment.CenterEnd))
                } else if (state.panel == FX_TEXT_PANEL) {
                    TextPanel(state, Modifier.align(Alignment.CenterEnd), onPickFont = { fontPicker.launch(arrayOf("*/*")) })
                } else if (state.panel == FX_VIDEO_PANEL) {
                    VideoFxPanel(state, Modifier.align(Alignment.CenterEnd))
                } else if (state.panel == FX_OVERLAY_PANEL) {
                    OverlayFxPanel(state, Modifier.align(Alignment.CenterEnd))
                } else if (state.panel == FX_KEY_PANEL) {
                    KeyframePanel(state, Modifier.align(Alignment.CenterEnd))
                }

                // দুই প্যানেলের কোনোটিই খোলা না থাকলে না-বসানো খসড়া ফেলে দেওয়া (ট্যাব বদলালে খসড়া থাকে)
                LaunchedEffect(state.panel) {
                    if (state.panel != FX_ADJUST_PANEL && state.panel != FX_FILTER_PANEL && state.panel != FX_TEXT_PANEL && state.panel != FX_VIDEO_PANEL && state.panel != FX_OVERLAY_PANEL && state.panel != FX_KEY_PANEL) {
                        state.adjustDraft = null
                        state.filterDraft = null
                        state.textDraft = null
                    }
                }
            }

            if (state.timelineVisible) {
                Timeline(state)
            }
        }
    }
}
