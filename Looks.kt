package com.dwp.mastercut

import android.graphics.Bitmap
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

// ───────────────────────── Pro "Look" (3D LUT) ─────────────────────────
// একটি Look = রং-গ্রেডিংয়ের কয়েকটি মান (exposure, S-curve, fade, ছায়া/মধ্য/আলোর রঙিন টোন ইত্যাদি)।
// এটা থেকে একবার 33×33×33 এর রঙের ছক (LUT) বানানো হয়। প্রিভিউ (AGSL) আর এক্সপোর্ট (GLSL) দুই জায়গায়
// একই ছক একই গণিতে বসে, তাই যা দেখবেন তাই এক্সপোর্ট হবে।

/** ছায়া/মধ্য/আলোতে যোগ হওয়া রঙের টোন (প্রতিটি -0.1..0.1 এর মধ্যে ছোট মান) */
data class Tint(val r: Float = 0f, val g: Float = 0f, val b: Float = 0f)

data class Look(
    val key: String,                 // ক্যাশের নাম, প্রতিটি Look-এর আলাদা
    val exposure: Float = 0f,        // স্টপ (+ উজ্জ্বল)
    val contrast: Float = 0f,        // S-curve: -1..1
    val fade: Float = 0f,            // কালো উঠিয়ে ম্যাট করা 0..0.2
    val highRoll: Float = 0f,        // হাইলাইট নরম করা 0..1
    val saturation: Float = 1f,      // 1 = অপরিবর্তিত
    val vibrance: Float = 0f,        // ফ্যাকাশে রং বেশি বাড়ানো
    val shadows: Tint = Tint(),
    val mids: Tint = Tint(),
    val highs: Tint = Tint()
)

/** তৈরি করা Look-এর তালিকা */
object Looks {
    /** Teal&Orange */
    val TEAL_ORANGE = Look(
        key = "teal_orange",
        exposure = 0.000f, contrast = 0.280f, fade = 0.010f, highRoll = 0.120f,
        saturation = 1.100f, vibrance = 0.150f,
        shadows = Tint(-0.045f, 0.000f, 0.050f),
        mids = Tint(0.000f, 0.000f, 0.000f),
        highs = Tint(0.060f, 0.020f, -0.050f)
    )

    /** Golden Hour */
    val GOLDEN_HOUR = Look(
        key = "golden_hour",
        exposure = 0.100f, contrast = 0.180f, fade = 0.000f, highRoll = 0.150f,
        saturation = 1.120f, vibrance = 0.100f,
        shadows = Tint(0.015f, 0.000f, -0.005f),
        mids = Tint(0.030f, 0.010f, -0.015f),
        highs = Tint(0.060f, 0.025f, -0.040f)
    )

    /** Portra */
    val PORTRA = Look(
        key = "portra",
        exposure = 0.050f, contrast = 0.120f, fade = 0.030f, highRoll = 0.200f,
        saturation = 0.920f, vibrance = 0.200f,
        shadows = Tint(0.000f, 0.012f, 0.018f),
        mids = Tint(0.012f, 0.006f, -0.006f),
        highs = Tint(0.030f, 0.015f, -0.020f)
    )

    /** Velvia */
    val VELVIA = Look(
        key = "velvia",
        exposure = 0.000f, contrast = 0.320f, fade = 0.000f, highRoll = 0.050f,
        saturation = 1.280f, vibrance = 0.200f,
        shadows = Tint(0.000f, 0.000f, 0.010f),
        mids = Tint(0.000f, 0.000f, 0.000f),
        highs = Tint(0.010f, 0.000f, -0.010f)
    )

    /** Matte Film */
    val MATTE_FILM = Look(
        key = "matte_film",
        exposure = 0.000f, contrast = 0.100f, fade = 0.085f, highRoll = 0.250f,
        saturation = 0.860f, vibrance = 0.100f,
        shadows = Tint(0.005f, 0.012f, 0.022f),
        mids = Tint(0.000f, 0.004f, 0.000f),
        highs = Tint(0.020f, 0.010f, -0.010f)
    )

    /** Bleach Bypass */
    val BLEACH_BYPASS = Look(
        key = "bleach_bypass",
        exposure = 0.000f, contrast = 0.450f, fade = 0.000f, highRoll = 0.120f,
        saturation = 0.450f, vibrance = 0.000f,
        shadows = Tint(0.000f, 0.000f, 0.000f),
        mids = Tint(0.000f, 0.000f, 0.000f),
        highs = Tint(0.000f, 0.000f, 0.000f)
    )

    /** Moody Blue */
    val MOODY_BLUE = Look(
        key = "moody_blue",
        exposure = -0.150f, contrast = 0.300f, fade = 0.020f, highRoll = 0.150f,
        saturation = 0.850f, vibrance = 0.050f,
        shadows = Tint(-0.020f, 0.000f, 0.050f),
        mids = Tint(-0.010f, 0.000f, 0.020f),
        highs = Tint(0.000f, 0.010f, 0.035f)
    )

    /** Cold Steel */
    val COLD_STEEL = Look(
        key = "cold_steel",
        exposure = 0.000f, contrast = 0.300f, fade = 0.010f, highRoll = 0.100f,
        saturation = 0.700f, vibrance = 0.000f,
        shadows = Tint(-0.025f, 0.010f, 0.040f),
        mids = Tint(-0.010f, 0.000f, 0.015f),
        highs = Tint(-0.010f, 0.000f, 0.030f)
    )

    /** Clean Bright */
    val CLEAN_BRIGHT = Look(
        key = "clean_bright",
        exposure = 0.200f, contrast = 0.150f, fade = 0.000f, highRoll = 0.000f,
        saturation = 1.100f, vibrance = 0.300f,
        shadows = Tint(0.000f, 0.000f, 0.000f),
        mids = Tint(0.000f, 0.000f, 0.000f),
        highs = Tint(0.000f, 0.000f, 0.000f)
    )

    /** Pastel Dream */
    val PASTEL_DREAM = Look(
        key = "pastel_dream",
        exposure = 0.150f, contrast = -0.100f, fade = 0.100f, highRoll = 0.100f,
        saturation = 0.900f, vibrance = 0.100f,
        shadows = Tint(0.010f, 0.000f, 0.020f),
        mids = Tint(0.010f, 0.000f, 0.015f),
        highs = Tint(0.020f, 0.000f, 0.030f)
    )

    /** Vintage 70s */
    val VINTAGE_70S = Look(
        key = "vintage_70s",
        exposure = 0.000f, contrast = 0.150f, fade = 0.065f, highRoll = 0.200f,
        saturation = 0.800f, vibrance = 0.000f,
        shadows = Tint(0.025f, 0.010f, -0.020f),
        mids = Tint(0.015f, 0.008f, -0.015f),
        highs = Tint(0.065f, 0.030f, -0.045f)
    )

    /** Silver B&W */
    val SILVER_BW = Look(
        key = "silver_bw",
        exposure = 0.000f, contrast = 0.450f, fade = 0.020f, highRoll = 0.120f,
        saturation = 0.000f, vibrance = 0.000f,
        shadows = Tint(0.000f, 0.000f, 0.000f),
        mids = Tint(0.000f, 0.000f, 0.000f),
        highs = Tint(0.000f, 0.000f, 0.000f)
    )

    /** Cyberpunk */
    val CYBERPUNK = Look(
        key = "cyberpunk",
        exposure = 0.000f, contrast = 0.300f, fade = 0.010f, highRoll = 0.050f,
        saturation = 1.250f, vibrance = 0.100f,
        shadows = Tint(0.035f, -0.015f, 0.075f),
        mids = Tint(0.000f, 0.000f, 0.000f),
        highs = Tint(-0.025f, 0.040f, 0.050f)
    )
}

/** Look → LUT ছবি (প্রস্থ N*N, উচ্চতা N): পিক্সেল (x = b*N + r, y = g) এ রঙ (r,g,b) এর ফলাফল */
object LookLut {
    const val N = 33
    private val cache = HashMap<String, Bitmap>()

    @Synchronized
    fun bitmap(look: Look): Bitmap = cache.getOrPut(look.key) { bake(look) }

    private fun bake(look: Look): Bitmap {
        val n = N
        val w = n * n
        val px = IntArray(w * n)
        val out = FloatArray(3)
        val m = (n - 1).toFloat()
        for (b in 0 until n) {
            for (g in 0 until n) {
                for (r in 0 until n) {
                    grade(r / m, g / m, b / m, look, out)
                    val ri = (out[0] * 255f + 0.5f).toInt().coerceIn(0, 255)
                    val gi = (out[1] * 255f + 0.5f).toInt().coerceIn(0, 255)
                    val bi = (out[2] * 255f + 0.5f).toInt().coerceIn(0, 255)
                    px[g * w + (b * n + r)] = (0xFF shl 24) or (ri shl 16) or (gi shl 8) or bi
                }
            }
        }
        val bmp = Bitmap.createBitmap(w, n, Bitmap.Config.ARGB_8888)
        bmp.setPixels(px, 0, w, 0, 0, w, n)
        return bmp
    }

    /** একটি রঙের গ্রেডিং (0..1 ইনপুট/আউটপুট)। এই ক্রম বদলালে সব Look-এর চেহারা বদলে যাবে। */
    internal fun grade(r0: Float, g0: Float, b0: Float, L: Look, out: FloatArray) {
        var r = r0.coerceIn(0f, 1f)
        var g = g0.coerceIn(0f, 1f)
        var b = b0.coerceIn(0f, 1f)

        // ১) exposure (আলোর স্টপ, মোটামুটি লিনিয়ার স্পেসে)
        if (L.exposure != 0f) {
            val k = 2f.pow(L.exposure)
            r = (r.pow(2.2f) * k).coerceIn(0f, 1f).pow(1f / 2.2f)
            g = (g.pow(2.2f) * k).coerceIn(0f, 1f).pow(1f / 2.2f)
            b = (b.pow(2.2f) * k).coerceIn(0f, 1f).pow(1f / 2.2f)
        }

        // ২) S-curve কনট্রাস্ট
        r += L.contrast * (r * r * (3f - 2f * r) - r)
        g += L.contrast * (g * g * (3f - 2f * g) - g)
        b += L.contrast * (b * b * (3f - 2f * b) - b)

        // ৩) fade (কালো উঠানো)
        r = L.fade + r * (1f - L.fade)
        g = L.fade + g * (1f - L.fade)
        b = L.fade + b * (1f - L.fade)

        // ৪) highlight roll-off
        r *= 1f - L.highRoll * 0.25f * smooth01((r - 0.6f) / 0.4f)
        g *= 1f - L.highRoll * 0.25f * smooth01((g - 0.6f) / 0.4f)
        b *= 1f - L.highRoll * 0.25f * smooth01((b - 0.6f) / 0.4f)

        // ৫) ছায়া / মধ্য / আলোর রঙিন টোন
        var l = 0.2126f * r + 0.7152f * g + 0.0722f * b
        val ws = (1f - l) * (1f - l)
        val wh = l * l
        val wm = 4f * l * (1f - l)
        r += L.shadows.r * ws + L.mids.r * wm + L.highs.r * wh
        g += L.shadows.g * ws + L.mids.g * wm + L.highs.g * wh
        b += L.shadows.b * ws + L.mids.b * wm + L.highs.b * wh

        // ৬) saturation + vibrance
        l = 0.2126f * r + 0.7152f * g + 0.0722f * b
        val sat0 = max(r, max(g, b)) - min(r, min(g, b))
        val k = L.saturation * (1f + L.vibrance * (1f - sat0))
        r = l + (r - l) * k
        g = l + (g - l) * k
        b = l + (b - l) * k

        out[0] = r.coerceIn(0f, 1f)
        out[1] = g.coerceIn(0f, 1f)
        out[2] = b.coerceIn(0f, 1f)
    }

    private fun smooth01(x: Float): Float {
        val t = x.coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }
}
