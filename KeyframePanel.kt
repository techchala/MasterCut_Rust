package com.dwp.mastercut

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.roundToInt

// ───────────────────────── Keyframe প্যানেল ─────────────────────────
// ব্যবহার: ক্লিপ বাছুন → প্লেহেড সরান → Zoom/X/Y/Opacity স্লাইডার টানুন (বা ◆ Add)। দুই keyframe-এর মাঝে মান নিজে নিজে বদলায়।

private fun secs(ms: Long): String = String.format(Locale.US, "%.2fs", ms / 1000f)

@Composable
internal fun KeyframePanel(state: EditorState, modifier: Modifier) {
    val shape = RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp)
    val c: Clip? = state.selectedClip?.takeIf { state.canKeyframe(it) }

    // প্লেহেড ক্লিপের বাইরে থাকলে ক্লিপের শুরুতে আনা (নইলে প্রিভিউতে কিছু দেখা যায় না)
    LaunchedEffect(c?.id) {
        if (c != null && (state.playheadMs < c.startMs || state.playheadMs > c.endMs)) {
            state.isPlaying = false
            state.seek(c.startMs)
        }
    }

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
            FxTabs(state, 5, Modifier.weight(1f))
            FxCloseButton(state)
        }

        if (c == null) {
            Text(
                "Select a video or overlay clip on the timeline.",
                color = TextDim,
                fontSize = 11.sp
            )
        } else {
            KeyframeBody(state, c)
        }
    }
}

@Composable
private fun KeyframeBody(state: EditorState, c: Clip) {
    val inside = state.playheadMs >= c.startMs && state.playheadMs <= c.endMs
    val localMs = (state.playheadMs - c.startMs).coerceIn(0L, c.durationMs)
    val visible = c.keyframes.filter { it.timeMs in 0L..c.durationMs }
    val near = kfNear(c.keyframes, localMs)
    val cur = kfEval(c.keyframes, localMs) ?: Keyframe(timeMs = localMs)

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            "Keyframes: ${visible.size}   |   at ${secs(localMs)}",
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (near == null) {
                FxPillBtn("◆ Add keyframe") {
                    if (inside) state.editKeyframe(c.id, localMs, true) { it }
                }
            } else {
                FxPillBtn("Delete keyframe", Color(0xFF8B2E2E)) { state.deleteKeyframe(c.id, near.timeMs) }
                FxChip(if (near.smooth) "Smooth" else "Linear", true) {
                    state.editKeyframe(c.id, near.timeMs, true) { it.copy(smooth = !it.smooth) }
                }
            }
        }

        if (visible.isEmpty()) {
            Text(
                "Move the playhead, then drag a slider (or tap Add). Values animate between keyframes.",
                color = TextDim,
                fontSize = 9.sp
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                visible.forEach { k ->
                    FxChip(secs(k.timeMs), near?.timeMs == k.timeMs) { state.seek(c.startMs + k.timeMs) }
                }
            }
        }

        if (!inside) {
            Text("Move the playhead inside the clip.", color = TextDim, fontSize = 10.sp)
        } else {
            KfSlider("Zoom", cur.scale, 0.2f..4f, String.format(Locale.US, "%.2fx", cur.scale), 1f) { v, first ->
                state.editKeyframe(c.id, localMs, first) { it.copy(scale = v) }
            }
            KfSlider("X", cur.dx, -1f..1f, "${(cur.dx * 100).roundToInt()}%", 0f) { v, first ->
                state.editKeyframe(c.id, localMs, first) { it.copy(dx = v) }
            }
            KfSlider("Y", cur.dy, -1f..1f, "${(cur.dy * 100).roundToInt()}%", 0f) { v, first ->
                state.editKeyframe(c.id, localMs, first) { it.copy(dy = v) }
            }
            KfSlider("Opacity", cur.opacity, 0f..1f, "${(cur.opacity * 100).roundToInt()}%", 1f) { v, first ->
                state.editKeyframe(c.id, localMs, first) { it.copy(opacity = v) }
            }
        }

        if (c.keyframes.isNotEmpty()) {
            Text(
                "Remove all keyframes",
                color = Accent,
                fontSize = 10.sp,
                modifier = Modifier
                    .clickable { state.clearKeyframes(c.id) }
                    .padding(vertical = 4.dp)
            )
        }
    }
}

/** onChange(v, first): first = true হলে এটা টানার প্রথম পরিবর্তন (তখন undo-র জন্য একবার সেভ হয়)। মানের লেখায় চাপলে স্বাভাবিক মানে ফেরে। */
@Composable
private fun KfSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    text: String,
    neutral: Float,
    onChange: (Float, Boolean) -> Unit
) {
    var dragging by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth().height(24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.White, fontSize = 10.sp, modifier = Modifier.width(50.dp), maxLines = 1)
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = { v ->
                val first = !dragging
                dragging = true
                onChange(v, first)
            },
            onValueChangeFinished = { dragging = false },
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Accent,
                inactiveTrackColor = Color(0xFF444444)
            ),
            modifier = Modifier.weight(1f).height(20.dp)
        )
        Text(
            text,
            color = if (value == neutral) TextDim else Accent,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End,
            modifier = Modifier
                .width(44.dp)
                .clickable { onChange(neutral, true) }
        )
    }
}
