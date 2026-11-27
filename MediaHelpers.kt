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

// ───────────────────────── Media helpers ─────────────────────────
internal fun readDurationMs(context: Context, uri: Uri): Long {
    return try {
        val retriever = MediaMetadataRetriever()
        retriever.setDataSource(context, uri)
        val d = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
        retriever.release()
        d
    } catch (e: Exception) {
        e.printStackTrace()
        0L
    }
}

internal fun readVideoAspect(context: Context, uriString: String?): Float {
    if (uriString == null) return 16f / 9f
    return try {
        val r = MediaMetadataRetriever()
        r.setDataSource(context, uriString.toUri())
        val w = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toFloatOrNull() ?: 0f
        val h = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toFloatOrNull() ?: 0f
        val rot = r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)?.toIntOrNull() ?: 0
        r.release()
        if (w <= 0f || h <= 0f) 16f / 9f
        else if (rot == 90 || rot == 270) h / w else w / h
    } catch (e: Exception) {
        e.printStackTrace()
        16f / 9f
    }
}

internal fun decodeBitmapSampled(context: Context, uriString: String, maxDim: Int): Bitmap? {
    return try {
        val uri = uriString.toUri()
        fun open() = if (uri.scheme == "file") {
            File(uri.path ?: "").inputStream()
        } else {
            context.contentResolver.openInputStream(uri)
        }

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        open()?.use { BitmapFactory.decodeStream(it, null, bounds) }

        var sample = 1
        while (bounds.outWidth / (sample * 2) >= maxDim || bounds.outHeight / (sample * 2) >= maxDim) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        open()?.use { BitmapFactory.decodeStream(it, null, opts) }
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

internal fun importMedia(
    context: Context,
    state: EditorState,
    uri: Uri,
    isVideoOverlay: Boolean = false,
    category: TrackCategory
) {
    try {
        context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
    } catch (e: Exception) {
        e.printStackTrace()
    }
    val duration = readDurationMs(context, uri)
    if (duration <= 0L) {
        state.status = "Could not read this file"
        return
    }
    state.addMediaToActiveTrack(
        uri.toString(), duration,
        isVideoOverlay = isVideoOverlay, category = category,
        sourceDurationMs = duration
    )
}

@OptIn(UnstableApi::class)
@Composable
internal fun rememberSyncedPlayer(
    state: EditorState,
    trackCategory: TrackCategory,
    isOverlayVideo: Boolean = false,
    trackId: String? = null   // দিলে শুধু এই ট্র্যাকের ক্লিপ চলে (প্রতি ট্র্যাকে আলাদা প্লেয়ারের জন্য)
): ExoPlayer {
    val context = LocalContext.current
    val player = remember { ExoPlayer.Builder(context).build() }
    DisposableEffect(player) { onDispose { player.release() } }

    // state.tracks ভেতরেই পড়া হচ্ছে, তাই নতুন ট্র্যাক যোগ হলেও এটি সঠিক থাকে।
    // ট্র্যাকের ক্রম অনুযায়ী ওপরের ট্র্যাক আগে বিবেচিত হয়।
    val active by remember {
        derivedStateOf {
            val pos = state.playheadMs
            state.tracks.filter { it.category == trackCategory && !it.isHidden && (trackId == null || it.id == trackId) }.firstNotNullOfOrNull { t ->
                state.clips.firstOrNull {
                    it.trackId == t.id && it.uri != null && !it.missing &&
                            (!isOverlayVideo || it.isVideoOverlay) &&
                            pos >= it.startMs && pos < it.endMs
                }
            }
        }
    }

    // ভলিউম + fade (প্রিভিউতে সর্বোচ্চ 100%, 100% এর উপরের অংশ শুধু এক্সপোর্টে কাজ করে)
    LaunchedEffect(Unit) {
        snapshotFlow {
            val c = active
            val track = state.tracks.firstOrNull { it.id == c?.trackId }
            if (c == null || track?.isMuted == true) 0f
            else (c.volume * fadeGain(c, state.playheadMs - c.startMs)).coerceIn(0f, 1f)
        }.collect { v -> player.volume = v }
    }

    // একই ট্র্যাকের ঠিক পরের লাগোয়া ক্লিপ — আগে থেকে লোড করে রাখা হয় যাতে কাটার সময় থেমে না যায়
    val nextClip by remember {
        derivedStateOf {
            val c = active
            if (c == null) null
            else state.clips.filter {
                it.trackId == c.trackId && it.uri != null && !it.missing &&
                        (!isOverlayVideo || it.isVideoOverlay) &&
                        it.startMs >= c.endMs && it.startMs - c.endMs <= ADJ_MS
            }.minByOrNull { it.startMs }
        }
    }

    // ক্লিপের শুরু (inMs) MediaItem-এর ক্লিপিংয়ে বসানো — তাই প্লেয়ারের পজিশন = ক্লিপের নিজস্ব সময়
    fun keyOf(x: Clip): String = "${x.id}_${x.inMs}"

    fun itemOf(x: Clip): MediaItem = MediaItem.Builder()
        .setUri(x.uri)
        .setMediaId(keyOf(x))
        .setClippingConfiguration(
            MediaItem.ClippingConfiguration.Builder().setStartPositionMs(x.inMs).build()
        )
        .build()

    // ক্লিপ বদলে পরের ক্লিপে নিজে থেকে এগোলে সেই ক্লিপের গতি বসানো
    DisposableEffect(player) {
        val l = object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                val id = mediaItem?.mediaId?.substringBefore('_')?.toIntOrNull() ?: return
                val sp = state.clips.firstOrNull { it.id == id }?.speed ?: return
                player.playbackParameters = PlaybackParameters(sp, 1f)
            }
        }
        player.addListener(l)
        onDispose { player.removeListener(l) }
    }

    LaunchedEffect(active?.id, active?.uri, active?.inMs, active?.speed, nextClip?.id, nextClip?.uri, nextClip?.inMs) {
        val c = active
        if (c?.uri == null) {
            player.pause()
            player.clearMediaItems()
            return@LaunchedEffect
        }
        val n = nextClip
        val pos = srcPosMs(c, state.playheadMs)
        player.playbackParameters = PlaybackParameters(c.speed, 1f)

        fun fixTail() {
            val idx = player.currentMediaItemIndex
            val wantId = n?.let { keyOf(it) }
            val hasTail = player.mediaItemCount > idx + 1
            val tailId = if (hasTail) player.getMediaItemAt(idx + 1).mediaId else null
            if (tailId == wantId) return
            if (hasTail) player.removeMediaItems(idx + 1, player.mediaItemCount)
            if (n != null) player.addMediaItem(itemOf(n))
        }

        val curId = player.currentMediaItem?.mediaId
        val idx = player.currentMediaItemIndex
        val nextLoadedId =
            if (player.mediaItemCount > idx + 1) player.getMediaItemAt(idx + 1).mediaId else null

        when {
            // এই ক্লিপই এখন চলছে (নিজে থেকে এগিয়ে এসেছে) — শুধু লেজ ঠিক করা
            curId == keyOf(c) -> {
                if (kotlin.math.abs(player.currentPosition - pos) > 300L) player.seekTo(pos)
                fixTail()
            }
            // এই ক্লিপ আগেই লোড করা ছিল — সোজা সেখানে লাফ (থামে না)
            nextLoadedId == keyOf(c) -> {
                player.seekTo(idx + 1, pos)
                if (player.currentMediaItemIndex > 0) player.removeMediaItems(0, player.currentMediaItemIndex)
                fixTail()
            }
            // নতুন করে লোড
            else -> {
                val items = listOfNotNull(itemOf(c), n?.let { itemOf(it) })
                player.setMediaItems(items, 0, pos)
                player.prepare()
            }
        }
        player.playWhenReady = state.isPlaying
    }

    LaunchedEffect(state.isPlaying) {
        val c = active ?: return@LaunchedEffect
        player.seekTo(srcPosMs(c, state.playheadMs))
        player.playWhenReady = state.isPlaying
    }

    LaunchedEffect(Unit) {
        snapshotFlow { state.playheadMs }.collect { ms ->
            val c = active
            if (c != null) {
                if (!state.isPlaying) {
                    player.seekTo(srcPosMs(c, ms))
                } else if (player.playbackState == Player.STATE_READY && player.playWhenReady) {
                    // প্লেহেড ও ExoPlayer আলাদা ঘড়িতে চলে — বেশি সরে গেলে প্লেয়ারকে প্লেহেডের জায়গায় টেনে আনি
                    val want = srcPosMs(c, ms)
                    if (kotlin.math.abs(player.currentPosition - want) > 600L) player.seekTo(want)
                }
            }
        }
    }

    return player
}

/** একটা ক্যাটাগরির প্রতিটি ট্র্যাকের জন্য আলাদা প্লেয়ার (ট্র্যাকের তালিকা বদলালেও key দিয়ে ঠিক থাকে) */
@Composable
internal fun rememberTrackPlayers(
    state: EditorState,
    category: TrackCategory,
    isOverlayVideo: Boolean = false
): Map<String, ExoPlayer> {
    val result = LinkedHashMap<String, ExoPlayer>()
    state.tracks.filter { it.category == category }.forEach { t ->
        key(t.id) {
            result[t.id] = rememberSyncedPlayer(state, category, isOverlayVideo, trackId = t.id)
        }
    }
    return result
}
