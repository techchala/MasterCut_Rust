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

// ───────────────────────── Dedicated Volume & Audio Panel ─────────────────────────
@Composable
internal fun VolumeAudioPanel(state: EditorState, modifier: Modifier) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sel = state.selectedClip
    val currentTrack = state.tracks.firstOrNull { it.id == sel?.trackId }
    val hasAudio = currentTrack != null && (
            currentTrack.category == TrackCategory.VIDEO ||
                    currentTrack.category == TrackCategory.AUDIO ||
                    (currentTrack.category == TrackCategory.OVERLAY && sel?.isVideoOverlay == true)
            )

    var isNormalizing by remember(sel?.id) { mutableStateOf(false) }
    var isDetecting by remember(sel?.id) { mutableStateOf(false) }

    Column(
        modifier = modifier
            .padding(vertical = 4.dp)
            .background(Color(0xFF141414), RoundedCornerShape(8.dp))
            .border(1.dp, Stroke, RoundedCornerShape(8.dp))
            .padding(6.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (sel != null && hasAudio) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(if (sel.volume == 0f) Color(0xFFE84118) else Color(0xFF2B2B2B))
                        .border(1.dp, Stroke, CircleShape)
                        .clickable { state.toggleClipMute(sel.id) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (sel.volume == 0f) "🎧‍✕" else "🎧", fontSize = 14.sp, color = Color.White)
                }
            }
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(if (state.isAllMuted) Color(0xFFE84118) else Color(0xFF2B2B2B))
                    .border(1.dp, Stroke, CircleShape)
                    .clickable { state.toggleMuteAll() },
                contentAlignment = Alignment.Center
            ) {
                Text(if (state.isAllMuted) "🔇" else "🔊", fontSize = 14.sp, color = Color.White)
            }
        }

        HorizontalDivider(color = Stroke, thickness = 0.5.dp)

        if (sel != null && hasAudio) {
            if (sel.isVideoOverlay && currentTrack?.category == TrackCategory.OVERLAY) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF2B6CB0))
                        .clickable { state.showOverlayProps = true }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) { Text("⚙ Props", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold) }
            }
            Text(
                text = "${(sel.volume * 100).toInt()}%",
                color = Color(0xFF1E90FF),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Box(
                modifier = Modifier
                    .width(34.dp)
                    .height(104.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF1E1E1E))
                    .border(1.dp, Stroke, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .holdRepeat(
                                onStart = { state.beginChange() },
                                onStep = { state.stepClipVolume(sel.id, 0.1f) }
                            ),
                        contentAlignment = Alignment.Center
                    ) { Text("+", fontSize = 20.sp, color = Color.White, fontWeight = FontWeight.Bold) }

                    Box(
                        modifier = Modifier
                            .width(6.dp)
                            .weight(1f)
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color(0xFF333333))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(sel.volume / 2f)
                                .align(Alignment.BottomCenter)
                                .background(Color(0xFF1E90FF))
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .holdRepeat(
                                onStart = { state.beginChange() },
                                onStep = { state.stepClipVolume(sel.id, -0.1f) }
                            ),
                        contentAlignment = Alignment.Center
                    ) { Text("−", fontSize = 20.sp, color = Color.White, fontWeight = FontWeight.Bold) }
                }
            }

            Text(
                text = "⟲ 100%",
                color = TextDim,
                fontSize = 9.sp,
                modifier = Modifier
                    .clickable {
                        state.beginChange()
                        state.updateClipVolume(sel.id, 1.0f)
                    }
                    .padding(4.dp)
            )

            HorizontalDivider(color = Stroke, thickness = 0.5.dp)

            Text("FADE", color = TextDim, fontSize = 8.sp, fontWeight = FontWeight.Bold)

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val fadeInText = if (sel.fadeInMs == 0L) "In: off" else "In: ${(sel.fadeInMs / 1000f)}s"
                val fadeOutText = if (sel.fadeOutMs == 0L) "Out: off" else "Out: ${(sel.fadeOutMs / 1000f)}s"

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (sel.fadeInMs > 0) Color(0xFF1E90FF) else Color(0xFF222222))
                        .clickable { state.toggleFade(true) }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("⏪ $fadeInText", fontSize = 8.sp, color = Color.White, maxLines = 1)
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (sel.fadeOutMs > 0) Color(0xFF1E90FF) else Color(0xFF222222))
                        .clickable { state.toggleFade(false) }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("$fadeOutText ⏩", fontSize = 8.sp, color = Color.White, maxLines = 1)
                }
            }

            // ── Normalize ──
            HorizontalDivider(color = Stroke, thickness = 0.5.dp)
            Text("LOUDNESS", color = TextDim, fontSize = 8.sp, fontWeight = FontWeight.Bold)

            val normalizeEnabled = sel.uri != null && !isNormalizing && RustEngine.available
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        when {
                            isNormalizing -> Color(0xFF555555)
                            normalizeEnabled -> Color(0xFF9B59B6)
                            else -> Color(0xFF333333)
                        }
                    )
                    .clickable(enabled = normalizeEnabled) {
                        val clip = sel ?: return@clickable
                        val clipUri = clip.uri ?: return@clickable
                        val clipId = clip.id
                        val clipVolume = clip.volume
                        scope.launch {
                            isNormalizing = true
                            try {
                                val samples = withContext(Dispatchers.IO) {
                                    AudioDecoder.decodeToFloatArray(context, clipUri)
                                }
                                if (samples == null) {
                                    state.status = "Audio decode failed"
                                    return@launch
                                }
                                val currentLufs = withContext(Dispatchers.IO) {
                                    RustEngine.loudness(samples.floats, samples.channels, samples.sampleRate)
                                }
                                if (currentLufs == null || currentLufs < -70f) {
                                    state.status = "Too quiet to measure"
                                    return@launch
                                }
                                val targetLufs = -14f
                                val gainDb = targetLufs - currentLufs
                                val gain = Math.pow(10.0, gainDb / 20.0).toFloat()
                                val newVolume = (clipVolume * gain).coerceIn(0f, 2f)
                                state.beginChange()
                                state.updateClipVolume(clipId, newVolume)
                                state.status = String.format(
                                    Locale.US,
                                    "Normalized: %.1f → %.1f LUFS (%+.1f dB)",
                                    currentLufs, targetLufs, gainDb
                                )
                            } catch (t: Throwable) {
                                state.status = "Normalize failed: ${t.message}"
                            } finally {
                                isNormalizing = false
                            }
                        }
                    }
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when {
                        isNormalizing -> "⏳ Measuring..."
                        !RustEngine.available -> "🎚 Rust offline"
                        sel.uri == null -> "🎚 No source"
                        else -> "🎚 Normalize -14"
                    },
                    fontSize = 9.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }

            // ── Silence ──
            if (sel.uri != null && RustEngine.available) {
                HorizontalDivider(color = Stroke, thickness = 0.5.dp)
                Text("SILENCE", color = TextDim, fontSize = 8.sp, fontWeight = FontWeight.Bold)

                val markers = state.silenceMarkers[sel.id] ?: emptyList()

                if (markers.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (isDetecting) Color(0xFF555555) else Color(0xFF3498DB))
                            .clickable(enabled = !isDetecting) {
                                val c = sel ?: return@clickable
                                scope.launch {
                                    isDetecting = true
                                    try {
                                        val r = state.detectSilenceForClip(context, c.id)
                                        state.status = r
                                    } catch (t: Throwable) {
                                        state.status = "Detect failed: ${t.message}"
                                    } finally {
                                        isDetecting = false
                                    }
                                }
                            }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (isDetecting) "⏳ Detecting..." else "✂ Detect Silence",
                            fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFFE74C3C))
                            .clickable {
                                val c = sel ?: return@clickable
                                val r = state.removeSilence(c.id)
                                state.status = r
                            }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "✂ Remove (${markers.size})",
                            fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF333333))
                            .clickable {
                                val c = sel ?: return@clickable
                                state.clearSilenceMarkers(c.id)
                                state.status = "Markers cleared"
                            }
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("✕ Clear", fontSize = 8.sp, color = TextDim, maxLines = 1)
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("No audio", color = Color(0xFF555555), fontSize = 10.sp)
                Text("clip selected", color = Color(0xFF555555), fontSize = 10.sp)
            }
        }
    }
}


// ───────────────────────── Side Info Panel ─────────────────────────
@Composable
internal fun SideInfoPanel(state: EditorState, modifier: Modifier) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .padding(vertical = 4.dp)
            .background(Color(0xFF141414), RoundedCornerShape(8.dp))
            .border(1.dp, Stroke, RoundedCornerShape(8.dp))
            .padding(8.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("TIME (${state.selectedRatio.label})", color = TextDim, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text(
                text = state.fmt(state.rememberTenths().value * 100L),
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Total: ${state.fmt(state.totalMs)}",
                color = Color(0xFFAAAAAA),
                fontSize = 10.sp
            )
        }

        HorizontalDivider(color = Stroke, thickness = 0.5.dp)

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("ACTIVE TRACK", color = TextDim, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            val current = state.tracks.firstOrNull { it.id == state.activeTrackId }
            Text(
                text = (current?.label ?: "None") + if (current?.isMuted == true) " (Muted)" else "",
                color = current?.color ?: Accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }

        HorizontalDivider(color = Stroke, thickness = 0.5.dp)

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("PROPERTY", color = TextDim, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            val sel = state.selectedClip
            if (sel != null) {
                Text(
                    text = sel.name,
                    color = Accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = "Dur: ${(sel.durationMs / 1000f)}s",
                    color = Color.White,
                    fontSize = 10.sp
                )
                if (sel.transIn != TransitionType.NONE) {
                    Text(
                        text = "In: ${sel.transIn.icon} ${sel.transIn.label}",
                        color = Color(0xFFFFD32A),
                        fontSize = 10.sp
                    )
                }
                if (sel.transOut != TransitionType.NONE) {
                    Text(
                        text = "Out: ${sel.transOut.icon} ${sel.transOut.label}",
                        color = Color(0xFFFFD32A),
                        fontSize = 10.sp
                    )
                }
            } else {
                Text("No clip selected", color = Color(0xFF555555), fontSize = 10.sp)
            }
        }

        HorizontalDivider(color = Stroke, thickness = 0.5.dp)

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("STATUS", color = TextDim, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text(
                text = state.status,
                color = Color.White,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
internal fun TextInputDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    title: String = "Add Text Overlay",
    initial: String = "",
    confirmLabel: String = "Add"
) {
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, color = Color.White, fontSize = 16.sp) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Type here...") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Accent,
                    unfocusedBorderColor = Stroke
                )
            )
        },
        confirmButton = {
            Button(
                onClick = { if (text.isNotBlank()) onConfirm(text) },
                colors = ButtonDefaults.buttonColors(containerColor = Accent)
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextDim)
            }
        },
        containerColor = Color(0xFF222222)
    )
}

// ───────────────────────── Left action bar ─────────────────────────
@Composable
internal fun SideActionBar(state: EditorState, onHomeClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        RoundBtn("🏠") { onHomeClick() }
        RoundBtn("↶", enabled = state.canUndo) { state.undo() }
        RoundBtn("↷", enabled = state.canRedo) { state.redo() }
        RoundBtn(if (state.timelineVisible) "▾" else "▴") {
            state.timelineVisible = !state.timelineVisible
            state.status = if (state.timelineVisible) "Timeline shown" else "Timeline hidden"
        }
        RoundBtn("+") { state.zoomBy(0.25f) }
        RoundBtn("−") { state.zoomBy(-0.25f) }
        RoundBtn(if (state.timelineFullscreen) "⤢" else "⛶", size = 30) {
            state.timelineFullscreen = !state.timelineFullscreen
            state.status = if (state.timelineFullscreen) "Timeline full screen" else "Normal interface"
        }
    }
}

@Composable
internal fun RoundBtn(label: String, size: Int = 30, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(Color(0xFF242424))
            .border(1.dp, Color(0xFF444444), CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = if (enabled) Color.White else Color(0xFF555555)
        )
    }
}
