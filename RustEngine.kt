package com.dwp.mastercut

import android.util.Log
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

/**
 * Rust ইঞ্জিনের Kotlin দরজা।
 * Rust লাইব্রেরি (libmastercut_engine.so) না থাকলেও অ্যাপ ক্র্যাশ করে না: [available] = false হয়,
 * আর নিচের ফাংশনগুলো null ফেরত দেয় (ডাকার জায়গায় Kotlin-এর পুরনো পদ্ধতি চালানো যাবে)।
 */
object RustEngine {
    private const val TAG = "RustEngine"

    val available: Boolean = try {
        System.loadLibrary("mastercut_core")
        true
    } catch (t: Throwable) {
        Log.w(TAG, "Rust library not loaded: ${t.message}")
        false
    }

    // ---- native (Rust-এ লেখা; নাম বদলালে Rust-এর নামও বদলাতে হবে) ----
    @JvmStatic external fun nativeVersion(): String
    @JvmStatic external fun nativePeaks(samples: FloatArray, bins: Int): FloatArray
    @JvmStatic external fun nativeSilence(samples: FloatArray, sampleRate: Int, thresholdDb: Float, minMs: Int): FloatArray
    @JvmStatic external fun nativeLoudness(samples: FloatArray, channels: Int, sampleRate: Int): Float

    // ---- নিরাপদ র‍্যাপার ----
    fun version(): String? = if (!available) null else runCatching { nativeVersion() }.getOrNull()

    /** ওয়েভফর্মের জন্য: bins সংখ্যক peak (0..1) */
    fun peaks(samples: FloatArray, bins: Int): FloatArray? =
        if (!available) null else runCatching { nativePeaks(samples, bins) }.getOrNull()

    /** নীরব অংশ (সেকেন্ডে): মনো নমুনা, threshold dB (যেমন -40), ন্যূনতম দৈর্ঘ্য ms */
    fun silenceRanges(samples: FloatArray, sampleRate: Int, thresholdDb: Float = -40f, minMs: Int = 400): List<Pair<Float, Float>>? {
        if (!available) return null
        val flat = runCatching { nativeSilence(samples, sampleRate, thresholdDb, minMs) }.getOrNull() ?: return null
        return List(flat.size / 2) { flat[it * 2] to flat[it * 2 + 1] }
    }

    /** Integrated loudness (LUFS); samples = interleaved (L,R,L,R...) */
    fun loudness(samples: FloatArray, channels: Int, sampleRate: Int): Float? =
        if (!available) null else runCatching { nativeLoudness(samples, channels, sampleRate) }.getOrNull()

    /** চালু-করার-সময় যাচাই: Rust লোড হয়েছে কি না এবং হিসাব ঠিক আসছে কি না */
    fun selfTest(): String {
        if (!available) return "Rust engine: not loaded (app works normally)"
        val v = version() ?: return "Rust engine: loaded, but call failed"
        // ২ চ্যানেল, 997Hz, -23 dBFS → EBU রেফারেন্স অনুযায়ী ঠিক -23.0 LUFS হওয়ার কথা
        val sr = 48000
        val amp = Math.pow(10.0, -23.0 / 20.0)
        val data = FloatArray(sr * 2 * 2)
        for (i in 0 until sr * 2) {
            val s = (amp * sin(2.0 * PI * 997.0 * i / sr)).toFloat()
            data[i * 2] = s
            data[i * 2 + 1] = s
        }
        val l = loudness(data, 2, sr) ?: return "Rust engine v$v: loudness call failed"
        return String.format(Locale.US, "Rust engine v%s OK  (test: %.1f LUFS, expected -23.0)", v, l)
    }
}
