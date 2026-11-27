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

// ───────────────────────── FX / Transition pop-up ─────────────────────────
@Composable
internal fun TransitionDialog(state: EditorState) {
    val joinId = remember { state.transitionJoinClipId }
    val preset = remember { state.transitionPresetTarget }
    val targetId = remember { joinId ?: state.transitionTargetClip()?.id }
    val clip = state.clips.firstOrNull { it.id == targetId }
    val close = {
        state.transitionJoinClipId = null
        state.transitionPresetTarget = null
        state.panel = null
    }

    var tgt by remember {
        mutableStateOf(
            if (joinId != null) TransTarget.JOIN_PREV
            else preset ?: clip?.let { state.defaultTransitionTarget(it) } ?: TransTarget.START
        )
    }
    // এখন এই জায়গায় যা বসানো আছে — সেটাই শুরুতে সিলেক্ট দেখাবে
    val existing = when (tgt) {
        TransTarget.START, TransTarget.JOIN_PREV, TransTarget.BOTH -> clip?.transIn ?: TransitionType.NONE
        TransTarget.END, TransTarget.JOIN_NEXT -> clip?.transOut ?: TransitionType.NONE
    }
    var sel by remember { mutableStateOf(if (existing != TransitionType.NONE) existing else TransitionType.FADE) }
    var durSec by remember {
        val ms = when (tgt) {
            TransTarget.START, TransTarget.JOIN_PREV, TransTarget.BOTH -> clip?.transInMs
            TransTarget.END, TransTarget.JOIN_NEXT -> clip?.transOutMs
        } ?: TRANS_DEFAULT_MS
        mutableFloatStateOf(if (ms > 0L) ms / 1000f else TRANS_DEFAULT_MS / 1000f)
    }

    Dialog(
        onDismissRequest = { close() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 760.dp)
                .heightIn(max = 340.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF1E1E1E))
                .border(1.dp, Stroke, RoundedCornerShape(14.dp))
                .padding(12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0x33FFFFFF))
                        .clickable { close() },
                    contentAlignment = Alignment.Center
                ) {
                    Text("✕", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
                Text("Transition", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                if (clip != null) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Accent)
                            .clickable {
                                val maxS = transitionMaxSec(state, clip, tgt)
                                val ms = (durSec.coerceAtMost(maxS) * 1000f).toLong()
                                state.applyTransition(clip.id, tgt, sel, ms)
                                close()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("✓", fontSize = 15.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Spacer(Modifier.size(28.dp))
                }
            }

            if (clip == null) {
                Text(
                    "Select a Video or Overlay clip on the timeline first\n(or tap the small + between two clips), then open FX again.",
                    color = TextDim,
                    fontSize = 12.sp
                )
            } else {
                val maxSec = transitionMaxSec(state, clip, tgt)
                val shown = durSec.coerceAtMost(maxSec)
                val targets = state.transitionTargets(clip)
                val trackLabel = state.tracks.firstOrNull { it.id == clip.trackId }?.label ?: ""
                val isOverlayClip = state.tracks.firstOrNull { it.id == clip.trackId }?.category == TrackCategory.OVERLAY

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // বাঁ পাশ: লাইভ প্রিভিউ (A → B)
                    Column(
                        modifier = Modifier.width(190.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TransitionPreview(sel, (shown * 1000f).toLong(), Modifier.fillMaxWidth())
                        Text(
                            if (joinId != null) "Between clips  •  $trackLabel" else "${clip.name}  •  $trackLabel",
                            color = TextDim,
                            fontSize = 10.sp,
                            maxLines = 1
                        )
                        Text(
                            if (isOverlayClip) "Overlay: fades make it transparent."
                            else "Video: Fade/Dissolve → black, Flash → white.",
                            color = Color(0xFF666666),
                            fontSize = 9.sp
                        )
                    }

                    // ডান পাশ: জায়গা, সময় (স্লাইডার), ইফেক্ট তালিকা
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (joinId == null) {
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                targets.forEach { t -> ChipBtn(t.label, tgt == t) { tgt = t } }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color(0xFF2A2A2A))
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("⏱", fontSize = 14.sp)
                            Slider(
                                value = shown,
                                onValueChange = { durSec = it },
                                valueRange = 0.2f..maxSec,
                                colors = SliderDefaults.colors(
                                    thumbColor = Color.White,
                                    activeTrackColor = Accent,
                                    inactiveTrackColor = Color(0xFF444444)
                                ),
                                modifier = Modifier.weight(1f).height(32.dp).padding(horizontal = 8.dp)
                            )
                            Text(
                                String.format(Locale.getDefault(), "%.1fs", shown),
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TransitionType.entries.chunked(5).forEach { rowItems ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    rowItems.forEach { type ->
                                        TransitionCard(type, active = type == sel) { sel = type }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

internal val TEXT_COLORS: List<Int> = listOf(
    0xFFFFFFFF, 0xFF000000, 0xFFFF4757, 0xFFFF9F43, 0xFFFFD32A, 0xFF2ED573,
    0xFF1ABC9C, 0xFF1E90FF, 0xFF8E44AD, 0xFFFF6B9D, 0xFF888888, 0xFFD4AF37
).map { it.toInt() }

@Composable
internal fun MiniChip(text: String, selected: Boolean, weight: FontWeight = FontWeight.Bold, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) Accent else Color(0xFF2B2B2B))
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 10.sp, color = Color.White, fontWeight = weight, maxLines = 1)
    }
}

@Composable
internal fun ColorRow(selected: Int, onPick: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        TEXT_COLORS.forEach { argb ->
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Color(argb))
                    .border(if (argb == selected) 2.dp else 1.dp, if (argb == selected) Accent else Color(0xFF666666), CircleShape)
                    .clickable { onPick(argb) }
            )
        }
    }
}

@Composable
internal fun TextSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    display: String,
    onChange: (Float) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(26.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.White, fontSize = 10.sp, modifier = Modifier.width(62.dp), maxLines = 1)
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Accent,
                inactiveTrackColor = Color(0xFF444444)
            ),
            modifier = Modifier.weight(1f).height(24.dp)
        )
        Text(
            display,
            color = Accent,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End,
            modifier = Modifier.width(30.dp)
        )
    }
}

@Composable
internal fun TextSectionTitle(text: String) {
    Text(text, color = TextDim, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 3.dp, bottom = 1.dp))
}

/** Text প্যানেলের লক্ষ্য: বাছাই করা টেক্সট ক্লিপ, না থাকলে প্লেহেডের নিচের টেক্সট ক্লিপ */
@Composable
internal fun rememberTextTarget(state: EditorState): Clip? {
    val c: Clip? = state.selectedClip?.takeIf { it.textOverlay != null }
        ?: state.clips.firstOrNull {
            it.textOverlay != null && state.playheadMs >= it.startMs && state.playheadMs < it.endMs
        }
    LaunchedEffect(c?.id) {
        if (c == null) {
            state.textDraft = null
        } else {
            if (state.textDraft?.first != c.id) state.textDraft = c.id to c.textStyle
            if (state.playheadMs < c.startMs || state.playheadMs >= c.endMs) {
                state.isPlaying = false
                state.seek(c.startMs + minOf(c.durationMs / 2, 1000L))
            }
        }
    }
    return c
}

/** ডান প্রান্তে লাগানো Text প্যানেল — ফন্ট, রঙ, স্টাইল, শ্যাডো, আউটলাইন, ব্যাকগ্রাউন্ড। প্রিভিউতে সঙ্গে সঙ্গে দেখা যায়। */
@Composable
internal fun TextPanel(state: EditorState, modifier: Modifier, onPickFont: () -> Unit) {
    val context = LocalContext.current
    val c = rememberTextTarget(state)
    val spec = c?.let { state.effectiveTextStyle(it) } ?: TextStyleSpec()
    val shape = RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp)

    Column(
        modifier = modifier
            .width(240.dp)
            .fillMaxHeight()
            .background(Color(0xF2191919), shape)
            .border(1.dp, Stroke, shape)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FxTabs(state, 2, Modifier.weight(1f))
            FxCloseButton(state)
        }

        if (c == null) {
            Text(
                "Select a text clip on the timeline.",
                color = TextDim,
                fontSize = 11.sp
            )
        } else {
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                fun set(n: TextStyleSpec) { state.textDraft = c.id to n }

                TextSectionTitle("FONT")
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextFont.entries.forEach { f ->
                        FxChip(f.label, spec.customFont == null && spec.font == f) { set(spec.copy(font = f, customFont = null)) }
                    }
                }
                val myFonts = remember(state.fontsVersion) { CustomFonts.list(context) }
                if (myFonts.isNotEmpty()) {
                    Text("My fonts", color = TextDim, fontSize = 9.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        myFonts.forEach { name ->
                            FxChip(CustomFonts.label(name), spec.customFont == name) { set(spec.copy(customFont = name)) }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    FxChip("+ Add font", false) { onPickFont() }
                    if (spec.customFont != null) {
                        FxChip("Delete font", false) {
                            spec.customFont?.let { gone ->
                                CustomFonts.delete(context, gone)
                                state.fontsVersion++
                                set(spec.copy(customFont = null))
                                state.status = "Font deleted: ${CustomFonts.label(gone)}"
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    FxChip("B", spec.bold) { set(spec.copy(bold = !spec.bold)) }
                    FxChip("I", spec.italic) { set(spec.copy(italic = !spec.italic)) }
                    FxChip("U", spec.underline) { set(spec.copy(underline = !spec.underline)) }
                }
                TextSlider("Size", spec.size, 0.4f..2.5f, "${(spec.size * 100).roundToInt()}%") { set(spec.copy(size = it)) }
                TextSlider("Spacing", spec.spacing, -0.05f..0.5f, "${(spec.spacing * 100).roundToInt()}") { set(spec.copy(spacing = it)) }

                TextSectionTitle("COLOR")
                ColorRow(spec.color) { set(spec.copy(color = it)) }

                TextSectionTitle("SHADOW")
                FxChip(if (spec.shadow) "Shadow: ON" else "Shadow: OFF", spec.shadow) { set(spec.copy(shadow = !spec.shadow)) }
                if (spec.shadow) {
                    ColorRow(spec.shadowColor) { set(spec.copy(shadowColor = it)) }
                    TextSlider("Blur", spec.shadowBlur, 0f..1f, "${(spec.shadowBlur * 100).roundToInt()}") { set(spec.copy(shadowBlur = it)) }
                    TextSlider("Offset X", spec.shadowDx, -1f..1f, "${(spec.shadowDx * 100).roundToInt()}") { set(spec.copy(shadowDx = it)) }
                    TextSlider("Offset Y", spec.shadowDy, -1f..1f, "${(spec.shadowDy * 100).roundToInt()}") { set(spec.copy(shadowDy = it)) }
                }

                TextSectionTitle("OUTLINE")
                FxChip(if (spec.outline) "Outline: ON" else "Outline: OFF", spec.outline) { set(spec.copy(outline = !spec.outline)) }
                if (spec.outline) {
                    ColorRow(spec.outlineColor) { set(spec.copy(outlineColor = it)) }
                    TextSlider("Width", spec.outlineWidth, 0f..1f, "${(spec.outlineWidth * 100).roundToInt()}") { set(spec.copy(outlineWidth = it)) }
                }

                TextSectionTitle("BACKGROUND")
                FxChip(if (spec.bg) "Background: ON" else "Background: OFF", spec.bg) { set(spec.copy(bg = !spec.bg)) }
                if (spec.bg) {
                    ColorRow(spec.bgColor) { set(spec.copy(bgColor = it)) }
                    TextSlider("Opacity", spec.bgAlpha, 0f..1f, "${(spec.bgAlpha * 100).roundToInt()}") { set(spec.copy(bgAlpha = it)) }
                    TextSlider("Corners", spec.bgRadius, 0f..4f, "${(spec.bgRadius * 100).roundToInt()}") { set(spec.copy(bgRadius = it)) }
                }

                Text(
                    "Reset style",
                    color = Accent,
                    fontSize = 10.sp,
                    modifier = Modifier
                        .clickable { state.textDraft = c.id to TextStyleSpec() }
                        .padding(vertical = 6.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FxPillBtn("Apply") {
                    state.applyTextDraft()
                    state.panel = null
                }
                FxPillBtn("Apply all", Color(0xFF2B6CB0)) {
                    state.applyTextStyleToAll(spec)
                    state.panel = null
                }
            }
        }
    }
}

/** Adjust ও Filter প্যানেলের লক্ষ্য ক্লিপ; ক্লিপ বদলালে দুই খসড়াই নতুন করে শুরু, প্লেহেড ক্লিপের বাইরে থাকলে ভেতরে এনে প্রিভিউতে দেখানো */
@Composable
internal fun rememberFxTarget(state: EditorState): Clip? {
    val c: Clip? = state.selectedClip?.takeIf { state.canAdjust(it) }
        ?: state.clips.firstOrNull {
            state.canAdjust(it) && state.playheadMs >= it.startMs && state.playheadMs < it.endMs
        }
    LaunchedEffect(c?.id) {
        if (c == null) {
            state.adjustDraft = null
            state.filterDraft = null
        } else {
            if (state.adjustDraft?.first != c.id) state.adjustDraft = c.id to c.adj
            if (state.filterDraft?.first != c.id) state.filterDraft = c.id to c.filter
            if (state.playheadMs < c.startMs || state.playheadMs >= c.endMs) {
                state.isPlaying = false
                state.seek(c.startMs + minOf(c.durationMs / 2, 1000L))
            }
        }
    }
    return c
}

/** Adjust | Filter ট্যাব-চিপ */
@Composable
internal fun FxTabs(state: EditorState, tab: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        FxChip("Adjust", tab == 0) { state.panel = FX_ADJUST_PANEL }
        FxChip("Filter", tab == 1) { state.panel = FX_FILTER_PANEL }
        FxChip("Text", tab == 2) { state.panel = FX_TEXT_PANEL }
        FxChip("Video fx", tab == 3) { state.panel = FX_VIDEO_PANEL }
        FxChip("Overlay FX", tab == 4) { state.panel = FX_OVERLAY_PANEL }
        FxChip("Keyframe", tab == 5) { state.panel = FX_KEY_PANEL }
    }
}

@Composable
internal fun FxCloseButton(state: EditorState) {
    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(Color(0x33FFFFFF))
            .clickable { state.panel = null },
        contentAlignment = Alignment.Center
    ) {
        Text("✕", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
    }
}

/** ডান প্রান্তে লাগানো Filter প্যানেল — ১২টি প্রিসেটের গ্রিড। Adjust-এর সাথে একসাথে কাজ করে। */
@Composable
internal fun FilterPanel(state: EditorState, modifier: Modifier) {
    val c = rememberFxTarget(state)
    val selected = c?.let { state.draftFilter(it) } ?: FilterPreset.NONE
    val shape = RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp)

    Column(
        modifier = modifier
            .width(240.dp)
            .fillMaxHeight()
            .background(Color(0xF2191919), shape)
            .border(1.dp, Stroke, shape)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FxTabs(state, 1, Modifier.weight(1f))
            FxCloseButton(state)
        }

        if (c == null) {
            Text(
                "Select a video clip on the timeline.",
                color = TextDim,
                fontSize = 11.sp
            )
        } else {

            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FilterPreset.entries.chunked(4).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        rowItems.forEach { p ->
                            Box(modifier = Modifier.weight(1f)) {
                                FilterCard(p, p == selected) { state.filterDraft = c.id to p }
                            }
                        }
                        repeat(4 - rowItems.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }

            // ফিল্টারের তীব্রতা (Strength): নির্বাচিত ফিল্টার কতটা প্রয়োগ হবে
            if (selected != FilterPreset.NONE) {
                val ad = state.draftAdj(c)
                StrengthSlider(ad.filterMix) { v -> state.adjustDraft = c.id to ad.copy(filterMix = v) }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FxPillBtn("Apply") {
                    state.applyDrafts()
                    state.panel = null
                }
                FxPillBtn("Apply all", Color(0xFF2B6CB0)) {
                    state.applyFilterToAll(selected, state.draftAdj(c).filterMix)
                    state.panel = null
                }
            }
        }
    }
}

/** ফিল্টারের তীব্রতা 0%..100%। মানের লেখায় চাপ দিলে 100% এ ফেরে। */
@Composable
internal fun StrengthSlider(value: Float, onChange: (Float) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Strength", color = Color.White, fontSize = 10.sp, modifier = Modifier.width(50.dp), maxLines = 1)
        Slider(
            value = value,
            onValueChange = { onChange(if (it > 0.97f) 1f else it) },
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Accent,
                inactiveTrackColor = Color(0xFF444444)
            ),
            modifier = Modifier.weight(1f).height(20.dp)
        )
        Text(
            "${(value * 100).roundToInt()}%",
            color = if (value == 1f) TextDim else Accent,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End,
            modifier = Modifier
                .width(34.dp)
                .clickable { onChange(1f) }
        )
    }
}

@Composable
internal fun FilterCard(preset: FilterPreset, active: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) Color(0xFF3A2024) else Color(0xFF2A2A2A))
            .border(1.dp, if (active) Accent else Stroke, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        Text(preset.icon, fontSize = 16.sp)
        Text(
            preset.label,
            fontSize = 8.sp,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}

/** ডান প্রান্তে লাগানো Adjust প্যানেল — প্রিভিউ ঢাকে না। স্লাইডার টানলে প্রিভিউতে সঙ্গে সঙ্গে দেখা যায়; Apply / Apply all চাপলে তবেই ক্লিপে বসে। */
@Composable
internal fun AdjustPanel(state: EditorState, modifier: Modifier) {
    val c = rememberFxTarget(state)
    val draft = c?.let { state.draftAdj(it) } ?: Adjust()
    val shape = RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp)

    Column(
        modifier = modifier
            .width(240.dp)
            .fillMaxHeight()
            .background(Color(0xF2191919), shape)
            .border(1.dp, Stroke, shape)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FxTabs(state, 0, Modifier.weight(1f))
            FxCloseButton(state)
        }

        if (c == null) {
            Text(
                "Select a video clip on the timeline.",
                color = TextDim,
                fontSize = 11.sp
            )
        } else {

            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                fun setDraft(a: Adjust) { state.adjustDraft = c.id to a }
                AdjustSlider("Brightness", draft.brightness) { setDraft(draft.copy(brightness = it)) }
                AdjustSlider("Contrast", draft.contrast) { setDraft(draft.copy(contrast = it)) }
                AdjustSlider("Saturation", draft.saturation) { setDraft(draft.copy(saturation = it)) }
                AdjustSlider("White bal.", draft.temperature) { setDraft(draft.copy(temperature = it)) }
                AdjustSlider("Tint", draft.tint) { setDraft(draft.copy(tint = it)) }
                AdjustSlider("Hue", draft.hue) { setDraft(draft.copy(hue = it)) }
                Text("EFFECTS", color = TextDim, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 3.dp))
                AdjustSlider("Vignette", draft.vignette, 0f..1f) { setDraft(draft.copy(vignette = it)) }
                AdjustSlider("Sharpen", draft.sharpen, 0f..1f) { setDraft(draft.copy(sharpen = it)) }
                AdjustSlider("Grain", draft.grain, 0f..1f) { setDraft(draft.copy(grain = it)) }
                AdjustSlider("Film grain", draft.filmGrain, 0f..1f) { setDraft(draft.copy(filmGrain = it)) }
                Text(
                    "Reset all",
                    color = Accent,
                    fontSize = 10.sp,
                    modifier = Modifier
                        .clickable { state.adjustDraft = c.id to Adjust() }
                        .padding(vertical = 4.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FxPillBtn("Apply") {
                    state.applyDrafts()
                    state.panel = null
                }
                FxPillBtn("Apply all", Color(0xFF2B6CB0)) {
                    state.applyAdjustToAll(draft)
                    state.panel = null
                }
            }
        }
    }
}

/** Built-in offline overlay FX browser. Effects are generated procedurally by the app. */
@Composable
internal fun OverlayFxPanel(state: EditorState, modifier: Modifier) {
    val shape = RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp)
    Column(
        modifier = modifier.width(260.dp).fillMaxHeight()
            .background(Color(0xF2191919), shape)
            .border(1.dp, Stroke, shape)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            FxTabs(state, 4, Modifier.weight(1f))
            FxCloseButton(state)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            OverlayFxType.entries.chunked(3).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    pair.forEach { fx ->
                        Box(
                            Modifier.weight(1f).height(40.dp).clip(RoundedCornerShape(7.dp))
                                .background(Color(0xFF292432)).border(1.dp, Color(0xFF57466B), RoundedCornerShape(7.dp))
                                .clickable { state.addOverlayFx(fx); state.panel = null }
                                .padding(3.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(fx.label, color = Color.White, fontSize = 9.sp, textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    repeat(3 - pair.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

/** FX ▸ Video fx — Speed। বদল সঙ্গে সঙ্গে ক্লিপে বসে (Undo করা যায়)। */
@Composable
internal fun VideoFxPanel(state: EditorState, modifier: Modifier) {
    val c: Clip? = state.selectedClip?.takeIf { state.canVideoFx(it) || state.canBlend(it) || it.regionFx != null }
        ?: state.clips.firstOrNull {
            (state.canVideoFx(it) || state.canBlend(it) || it.regionFx != null) &&
                    state.playheadMs >= it.startMs && state.playheadMs < it.endMs
        }
    val shape = RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp)

    Column(
        modifier = modifier
            .width(240.dp)
            .fillMaxHeight()
            .background(Color(0xF2191919), shape)
            .border(1.dp, Stroke, shape)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FxTabs(state, 3, Modifier.weight(1f))
            FxCloseButton(state)
        }

        if (c == null) {
            Text(
                "Select a video clip on the timeline.",
                color = TextDim,
                fontSize = 11.sp
            )
        } else {
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (c.regionFx != null) {
                    TextSectionTitle("AREA EFFECT")
                    RegionFxType.entries.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            row.forEach { t -> FxChip(t.label, c.regionFx == t) { state.setRegionFx(c.id, t) } }
                        }
                    }
                    TextSlider("Strength", c.regionStrength, 0f..1f, "${(c.regionStrength * 100).roundToInt()}") {
                        state.setRegionStrength(c.id, it)
                    }
                }

                if (state.supportsSpeed(c)) {
                    TextSectionTitle("SPEED")
                    SPEED_STEPS.chunked(4).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            row.forEach { sp ->
                                FxChip(speedLabel(sp), c.speed == sp) { state.setClipSpeed(c.id, sp) }
                            }
                        }
                    }
                    Text(
                        String.format(Locale.getDefault(), "Clip length: %.1fs", c.durationMs / 1000f),
                        color = TextDim,
                        fontSize = 10.sp
                    )
                }

                if (state.canBlend(c)) {
                    TextSectionTitle("BLEND MODE")
                    ClipBlend.entries.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            row.forEach { blend ->
                                FxChip(blend.label, c.blend == blend) {
                                    state.setClipBlend(c.id, blend)
                                }
                            }
                        }
                    }
                }

                // Reverse export support is not available.
            }
        }
    }
}

@Composable
internal fun AdjustSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float> = -1f..1f,
    onChange: (Float) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(22.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.White, fontSize = 10.sp, modifier = Modifier.width(62.dp), maxLines = 1)
        Slider(
            value = value,
            onValueChange = { onChange(if (kotlin.math.abs(it) < 0.03f) 0f else it) },
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Accent,
                inactiveTrackColor = Color(0xFF444444)
            ),
            modifier = Modifier.weight(1f).height(20.dp)
        )
        Text(
            (value * 100).roundToInt().toString(),
            color = if (value == 0f) TextDim else Accent,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End,
            modifier = Modifier
                .width(30.dp)
                .clickable { onChange(0f) }
        )
    }
}

/** স্লাইডারের সর্বোচ্চ সময়: যে ক্লিপগুলো প্রভাবিত হবে তাদের ছোটটির অর্ধেক */
internal fun transitionMaxSec(state: EditorState, clip: Clip, tgt: TransTarget): Float {
    var minDur = clip.durationMs
    if (tgt == TransTarget.JOIN_PREV) state.prevAdjacent(clip)?.let { minDur = minOf(minDur, it.durationMs) }
    if (tgt == TransTarget.JOIN_NEXT) state.nextAdjacent(clip)?.let { minDur = minOf(minDur, it.durationMs) }
    return (minDur / 2000f).coerceIn(0.3f, 3f)
}

/** A ক্লিপ থেকে B ক্লিপে যাওয়ার লুপ-প্রিভিউ (প্রিভিউ ও এক্সপোর্টের একই হিসাব ব্যবহার করে) */
@Composable
internal fun TransitionPreview(type: TransitionType, ms: Long, modifier: Modifier) {
    val d = ms.coerceAtLeast(100L)
    val hold = 700L
    val total = hold * 2 + d * 2
    var t by remember { mutableLongStateOf(0L) }
    LaunchedEffect(type, d) {
        val start = withFrameMillis { it }
        while (true) {
            val now = withFrameMillis { it }
            t = (now - start) % total
        }
    }
    val isA = t < hold + d
    val fx = when {
        type == TransitionType.NONE -> NO_FX
        t < hold -> NO_FX
        t < hold + d -> fxFor(type, 1f - (t - hold) / d.toFloat(), false)
        t < hold + 2 * d -> fxFor(type, (t - hold - d) / d.toFloat(), true)
        else -> NO_FX
    }

    Box(
        modifier = modifier
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Black)
            .border(1.dp, Stroke, RoundedCornerShape(8.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = fx.scale
                    scaleY = fx.scale
                    translationX = fx.tx * size.width
                    translationY = fx.ty * size.height
                }
                .background(
                    Brush.linearGradient(
                        if (isA) listOf(Color(0xFF1E90FF), Color(0xFF6C5CE7))
                        else listOf(Color(0xFFFF9F43), Color(0xFFEE5253))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(if (isA) "A" else "B", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
        }
        Box(Modifier.fillMaxSize().graphicsLayer { alpha = fx.darken }.background(Color.Black))
        Box(Modifier.fillMaxSize().graphicsLayer { alpha = fx.whiten }.background(Color.White))
    }
}

@Composable
internal fun ChipBtn(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .heightIn(min = 28.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) Accent else Color(0xFF2B2B2B))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

@Composable
internal fun TransitionCard(type: TransitionType, active: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(72.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) Color(0xFF3A2024) else Color(0xFF2A2A2A))
            .border(1.5.dp, if (active) Accent else Stroke, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(type.icon, fontSize = 22.sp)
        Text(
            if (type == TransitionType.NONE) "Remove" else type.label,
            fontSize = 10.sp,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * বাটন চাপলেই একবার onStep; ৩৫০ms ধরে রাখলে বারবার চলে; ছেড়ে দিলেই থামে।
 * onStart একবারই চলে, তাই একটি press-and-hold-এ Undo entry-ও একটি হয়।
 */
@Composable
internal fun Modifier.holdRepeat(onStart: () -> Unit, onStep: () -> Unit): Modifier {
    val scope = rememberCoroutineScope()
    val startNow by rememberUpdatedState(onStart)
    val stepNow by rememberUpdatedState(onStep)
    return this.pointerInput(Unit) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false)
            startNow()
            stepNow()
            val job = scope.launch {
                delay(350)
                while (true) {
                    stepNow()
                    delay(70)
                }
            }
            try {
                waitForUpOrCancellation()
            } finally {
                job.cancel()
            }
        }
    }
}
