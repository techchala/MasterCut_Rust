package com.dwp.mastercut

import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs
import kotlin.math.pow

// ───────────────────────── Keyframes: zoom / position / opacity সময়ের সাথে ─────────────────────────
// Keyframe-এর মান ক্লিপের নিজের (স্থির) অবস্থানের ওপর "বাড়তি" হিসেবে কাজ করে:
//   scale   = গুণক (1 = স্বাভাবিক, 2 = দ্বিগুণ বড়)
//   dx, dy  = সরণ, ফ্রেমের প্রস্থ/উচ্চতার ভগ্নাংশ (dx: ডানে +, dy: নিচে +)
//   opacity = গুণক 0..1
// মানগুলো ট্রান্সিশনের হিসাব (TransFx) এর সাথে মিশে যায়, তাই প্রিভিউ ও এক্সপোর্ট একই পথে একই ফল দেয়।
// timeMs = ক্লিপের শুরু থেকে কত ms (ক্লিপের সাথেই সরে যায়)।

const val KF_SNAP_MS = 80L

data class Keyframe(
    val timeMs: Long = 0L,
    val scale: Float = 1f,
    val dx: Float = 0f,
    val dy: Float = 0f,
    val opacity: Float = 1f,
    val smooth: Boolean = true      // true = এই keyframe থেকে পরেরটায় নরম (ease) গতি, false = সমান গতি
)

/** keys সময়-অনুযায়ী সাজানো থাকতে হবে। localMs-এ interpolated মান ফেরত দেয়; keys খালি হলে null */
internal fun kfEval(keys: List<Keyframe>, localMs: Long): Keyframe? {
    if (keys.isEmpty()) return null
    val first = keys.first()
    val last = keys.last()
    if (localMs <= first.timeMs) return first.copy(timeMs = localMs)
    if (localMs >= last.timeMs) return last.copy(timeMs = localMs)
    var i = 0
    while (i < keys.size - 1 && keys[i + 1].timeMs <= localMs) i++
    val a = keys[i]
    val b = keys[i + 1]
    val span = (b.timeMs - a.timeMs).coerceAtLeast(1L)
    val p = ((localMs - a.timeMs).toFloat() / span).coerceIn(0f, 1f)
    val e = if (a.smooth) p * p * (3f - 2f * p) else p
    val sa = a.scale.coerceAtLeast(0.01f)
    val sb = b.scale.coerceAtLeast(0.01f)
    return Keyframe(
        timeMs = localMs,
        scale = sa * (sb / sa).pow(e),                 // জুম গুণক-হিসেবে মসৃণ (সমান অনুভূত গতি)
        dx = a.dx + (b.dx - a.dx) * e,
        dy = a.dy + (b.dy - a.dy) * e,
        opacity = a.opacity + (b.opacity - a.opacity) * e,
        smooth = a.smooth
    )
}

/** localMs-এর কাছাকাছি (KF_SNAP_MS এর মধ্যে) থাকা keyframe */
internal fun kfNear(keys: List<Keyframe>, localMs: Long): Keyframe? =
    keys.filter { abs(it.timeMs - localMs) <= KF_SNAP_MS }.minByOrNull { abs(it.timeMs - localMs) }

/** ট্রান্সিশনের প্রভাবের সাথে keyframe মেশানো: জুম গুণ, সরণ যোগ, opacity গুণ */
internal fun composeKeyframe(base: TransFx, k: Keyframe): TransFx = TransFx(
    darken = 1f - (1f - base.darken) * k.opacity.coerceIn(0f, 1f),
    whiten = base.whiten,
    scale = base.scale * k.scale,
    tx = base.tx + k.dx,
    ty = base.ty + k.dy
)

internal fun upsertKeyframe(keys: List<Keyframe>, k: Keyframe): List<Keyframe> =
    (keys.filter { it.timeMs != k.timeMs } + k).sortedBy { it.timeMs }

/** ক্লিপের শুরু সরলে (ছাঁটা/কাটা) keyframe টাইমলাইনের একই জায়গায় রাখতে সময় সরানো */
internal fun shiftKeyframes(keys: List<Keyframe>, deltaMs: Long): List<Keyframe> =
    if (keys.isEmpty() || deltaMs == 0L) keys else keys.map { it.copy(timeMs = it.timeMs + deltaMs) }

/** গতি বদলালে ক্লিপের দৈর্ঘ্য বদলায়; অ্যানিমেশনও সেই অনুপাতে ছোট/বড় হয় */
internal fun scaleKeyframeTimes(keys: List<Keyframe>, factor: Double): List<Keyframe> =
    if (keys.isEmpty() || factor == 1.0) keys else keys.map { it.copy(timeMs = Math.round(it.timeMs * factor)) }

internal fun keyframesToJson(keys: List<Keyframe>): JSONArray {
    val arr = JSONArray()
    for (k in keys) {
        val o = JSONObject()
        o.put("t", k.timeMs)
        o.put("s", k.scale.toDouble())
        o.put("x", k.dx.toDouble())
        o.put("y", k.dy.toDouble())
        o.put("o", k.opacity.toDouble())
        o.put("sm", k.smooth)
        arr.put(o)
    }
    return arr
}

internal fun keyframesFromJson(arr: JSONArray?): List<Keyframe> {
    if (arr == null) return emptyList()
    val out = ArrayList<Keyframe>()
    for (i in 0 until arr.length()) {
        val o = arr.optJSONObject(i) ?: continue
        out.add(
            Keyframe(
                timeMs = o.optLong("t", 0L),
                scale = o.optDouble("s", 1.0).toFloat(),
                dx = o.optDouble("x", 0.0).toFloat(),
                dy = o.optDouble("y", 0.0).toFloat(),
                opacity = o.optDouble("o", 1.0).toFloat(),
                smooth = o.optBoolean("sm", true)
            )
        )
    }
    return out.sortedBy { it.timeMs }
}
