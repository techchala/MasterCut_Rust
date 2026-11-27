package com.dwp.mastercut

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import androidx.core.net.toUri
import java.nio.ByteOrder

data class AudioSamples(
    val floats: FloatArray,
    val sampleRate: Int,
    val channels: Int,
    val actualStartMs: Long = 0L
)

object AudioDecoder {
    fun decodeToFloatArray(
        context: Context,
        uriString: String,
        startMs: Long = 0L,
        maxDurationMs: Long = 60_000L,
        shouldContinue: () -> Boolean = { true }
    ): AudioSamples? {
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        try {
            extractor.setDataSource(context, uriString.toUri(), null)
            var audioTrackIndex = -1
            var format: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val f = extractor.getTrackFormat(i)
                val mime = f.getString(MediaFormat.KEY_MIME).orEmpty()
                if (mime.startsWith("audio/")) {
                    audioTrackIndex = i
                    format = f
                    break
                }
            }
            if (audioTrackIndex < 0 || format == null) return null
            extractor.selectTrack(audioTrackIndex)

            var actualStartMs = 0L
            if (startMs > 0) {
                extractor.seekTo(startMs * 1000L, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)
                val st = extractor.sampleTime
                if (st > 0) actualStartMs = st / 1000L
            }

            val mime = format.getString(MediaFormat.KEY_MIME) ?: return null
            val dec = MediaCodec.createDecoderByType(mime)
            codec = dec
            dec.configure(format, null, null, 0)
            dec.start()

            var sampleRate = if (format.containsKey(MediaFormat.KEY_SAMPLE_RATE))
                format.getInteger(MediaFormat.KEY_SAMPLE_RATE) else 44100
            var channels = if (format.containsKey(MediaFormat.KEY_CHANNEL_COUNT))
                format.getInteger(MediaFormat.KEY_CHANNEL_COUNT) else 2
            var isFloat = false

            val out = ArrayList<Float>(sampleRate * channels)
            var written = 0
            var maxSamples = Int.MAX_VALUE

            val info = MediaCodec.BufferInfo()
            var inputDone = false
            var outputDone = false

            while (!outputDone && shouldContinue()) {
                if (!inputDone) {
                    val inIdx = dec.dequeueInputBuffer(10_000)
                    if (inIdx >= 0) {
                        val buf = dec.getInputBuffer(inIdx)
                        val size = if (buf != null) extractor.readSampleData(buf, 0) else -1
                        if (size < 0) {
                            dec.queueInputBuffer(inIdx, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        } else {
                            dec.queueInputBuffer(inIdx, 0, size, extractor.sampleTime, 0)
                            extractor.advance()
                        }
                    }
                }

                val outIdx = dec.dequeueOutputBuffer(info, 10_000)
                if (outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    val of = dec.outputFormat
                    if (of.containsKey(MediaFormat.KEY_SAMPLE_RATE))
                        sampleRate = of.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                    if (of.containsKey(MediaFormat.KEY_CHANNEL_COUNT))
                        channels = of.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                    isFloat = of.containsKey(MediaFormat.KEY_PCM_ENCODING) &&
                            of.getInteger(MediaFormat.KEY_PCM_ENCODING) == android.media.AudioFormat.ENCODING_PCM_FLOAT
                    maxSamples = ((maxDurationMs * sampleRate / 1000L) * channels)
                        .coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                } else if (outIdx >= 0) {
                    val buffer = dec.getOutputBuffer(outIdx)
                    if (buffer != null && info.size > 0) {
                        buffer.position(info.offset)
                        buffer.limit(info.offset + info.size)
                        buffer.order(ByteOrder.nativeOrder())
                        val ch = channels.coerceAtLeast(1)
                        if (isFloat) {
                            val fb = buffer.asFloatBuffer()
                            while (fb.remaining() >= ch && written < maxSamples) {
                                repeat(ch) { out.add(fb.get().coerceIn(-1f, 1f)) }
                                written += ch
                            }
                        } else {
                            val sb = buffer.asShortBuffer()
                            while (sb.remaining() >= ch && written < maxSamples) {
                                repeat(ch) { out.add(sb.get() / 32768f) }
                                written += ch
                            }
                        }
                    }
                    if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) outputDone = true
                    dec.releaseOutputBuffer(outIdx, false)
                }

                if (written >= maxSamples) break
            }

            if (out.isEmpty()) return null
            val arr = FloatArray(out.size) { out[it] }
            return AudioSamples(arr, sampleRate, channels, actualStartMs)
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        } finally {
            try { codec?.stop() } catch (_: Exception) {}
            try { codec?.release() } catch (_: Exception) {}
            try { extractor.release() } catch (_: Exception) {}
        }
    }
}