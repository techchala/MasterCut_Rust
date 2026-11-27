package com.dwp.mastercut

import android.content.Context
import android.graphics.BitmapShader
import android.graphics.Shader
import android.opengl.GLES20
import android.opengl.GLUtils
import android.os.Build
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.media3.common.VideoFrameProcessingException
import androidx.media3.common.util.GlProgram
import androidx.media3.common.util.GlUtil
import androidx.media3.common.util.Size as MediaSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.BaseGlShaderProgram
import androidx.media3.effect.GlEffect
import androidx.media3.effect.GlShaderProgram

// ───────────────────────── Look (LUT) shader: প্রিভিউ + এক্সপোর্ট ─────────────────────────
// দুই শেডারে একই গণিত: LUT ছবির পিক্সেল (x = b*N + r, y = g); R,G এ bilinear, B তে দুই স্লাইসের মিশ্রণ।
// প্রতিটি নমুনা পিক্সেলের ঠিক কেন্দ্রে (+0.5) নেওয়া হয়, তাই GPU-র ফিল্টার নীতি যাই হোক ফল একই।

// প্রিভিউ: Android 13+ (AGSL)
internal const val LUT_AGSL = """
uniform shader inputShader;
uniform shader lutTex;
uniform float lutN;
uniform float lutMix;

float3 lutTap(float b, float2 rg) {
    return float3(lutTex.eval(float2(b * lutN + rg.x + 0.5, rg.y + 0.5)).rgb);
}

float3 lutPlane(float b, float2 i0, float2 i1, float2 f) {
    float3 c00 = lutTap(b, float2(i0.x, i0.y));
    float3 c10 = lutTap(b, float2(i1.x, i0.y));
    float3 c01 = lutTap(b, float2(i0.x, i1.y));
    float3 c11 = lutTap(b, float2(i1.x, i1.y));
    return mix(mix(c00, c10, f.x), mix(c01, c11, f.x), f.y);
}

half4 main(float2 coord) {
    half4 c = inputShader.eval(coord);
    float3 rgb = clamp(float3(c.rgb), 0.0, 1.0);
    float m = lutN - 1.0;
    float bp = rgb.b * m;
    float b0 = floor(bp);
    float b1 = min(b0 + 1.0, m);
    float bf = bp - b0;
    float2 p = rgb.rg * m;
    float2 i0 = floor(p);
    float2 f = p - i0;
    float2 i1 = min(i0 + 1.0, float2(m, m));
    float3 o = mix(lutPlane(b0, i0, i1, f), lutPlane(b1, i0, i1, f), bf);
    o = mix(rgb, o, lutMix);
    return half4(half3(o), c.a);
}
"""

// এক্সপোর্ট: সব ফোনে (GLSL ES 2.0)
internal const val LUT_GLSL_FRAGMENT = """
precision highp float;
uniform sampler2D uTexSampler;
uniform sampler2D uLut;
uniform float uN;
uniform float uMix;
varying vec2 vTexSamplingCoord;

vec3 lutTap(float b, vec2 rg) {
  float w = uN * uN;
  return texture2D(uLut, vec2((b * uN + rg.x + 0.5) / w, (rg.y + 0.5) / uN)).rgb;
}

vec3 lutPlane(float b, vec2 i0, vec2 i1, vec2 f) {
  vec3 c00 = lutTap(b, vec2(i0.x, i0.y));
  vec3 c10 = lutTap(b, vec2(i1.x, i0.y));
  vec3 c01 = lutTap(b, vec2(i0.x, i1.y));
  vec3 c11 = lutTap(b, vec2(i1.x, i1.y));
  return mix(mix(c00, c10, f.x), mix(c01, c11, f.x), f.y);
}

void main() {
  vec4 c = texture2D(uTexSampler, vTexSamplingCoord);
  vec3 rgb = clamp(c.rgb, 0.0, 1.0);
  float m = uN - 1.0;
  float bp = rgb.b * m;
  float b0 = floor(bp);
  float b1 = min(b0 + 1.0, m);
  float bf = bp - b0;
  vec2 p = rgb.rg * m;
  vec2 i0 = floor(p);
  vec2 f = p - i0;
  vec2 i1 = min(i0 + 1.0, vec2(m, m));
  vec3 o = mix(lutPlane(b0, i0, i1, f), lutPlane(b1, i0, i1, f), bf);
  o = mix(rgb, o, uMix);
  gl_FragColor = vec4(o, c.a);
}
"""

/** প্রিভিউর জন্য Look-এর RenderEffect (Android 13 এর নিচে বা Look না থাকলে null) */
internal fun buildLutRenderEffect(look: Look?, mix: Float = 1f): androidx.compose.ui.graphics.RenderEffect? {
    if (look == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null
    return try {
        val sh = android.graphics.RuntimeShader(LUT_AGSL)
        sh.setInputShader(
            "lutTex",
            BitmapShader(LookLut.bitmap(look), Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        )
        sh.setFloatUniform("lutN", LookLut.N.toFloat())
        sh.setFloatUniform("lutMix", mix.coerceIn(0f, 1f))
        android.graphics.RenderEffect.createRuntimeShaderEffect(sh, "inputShader").asComposeRenderEffect()
    } catch (e: Throwable) {
        null
    }
}

@OptIn(UnstableApi::class)
internal fun createLutProgram(): GlProgram {
    try {
        val p = GlProgram(FX_VERTEX_SHADER, LUT_GLSL_FRAGMENT)
        p.setBufferAttribute(
            "aFramePosition",
            GlUtil.getNormalizedCoordinateBounds(),
            GlUtil.HOMOGENEOUS_COORDINATE_VECTOR_SIZE
        )
        return p
    } catch (e: Exception) {
        throw VideoFrameProcessingException(e)
    }
}

@OptIn(UnstableApi::class)
internal class LutFxShaderProgram(
    private val look: Look,
    private val mix: Float,
    useHdr: Boolean
) : BaseGlShaderProgram(useHdr, 1) {
    private val program: GlProgram = createLutProgram()
    private var lutTex = 0

    override fun configure(inputWidth: Int, inputHeight: Int): MediaSize =
        MediaSize(inputWidth, inputHeight)

    private fun ensureLutTexture() {
        if (lutTex != 0) return
        val ids = IntArray(1)
        GLES20.glGenTextures(1, ids, 0)
        lutTex = ids[0]
        GLES20.glActiveTexture(GLES20.GL_TEXTURE1)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, lutTex)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_NEAREST)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_NEAREST)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, LookLut.bitmap(look), 0)
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
    }

    override fun drawFrame(inputTexId: Int, presentationTimeUs: Long) {
        try {
            ensureLutTexture()
            program.use()
            program.setSamplerTexIdUniform("uTexSampler", inputTexId, 0)
            program.setSamplerTexIdUniform("uLut", lutTex, 1)
            program.setFloatUniform("uN", LookLut.N.toFloat())
            program.setFloatUniform("uMix", mix.coerceIn(0f, 1f))
            program.bindAttributesAndUniforms()
            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
        } catch (e: Exception) {
            throw VideoFrameProcessingException(e)
        }
    }

    override fun release() {
        super.release()
        try {
            program.delete()
            if (lutTex != 0) {
                GLES20.glDeleteTextures(1, intArrayOf(lutTex), 0)
                lutTex = 0
            }
        } catch (e: Exception) {
            throw VideoFrameProcessingException(e)
        }
    }
}

@OptIn(UnstableApi::class)
internal class LutFxEffect(private val look: Look, private val mix: Float = 1f) : GlEffect {
    override fun toGlShaderProgram(context: Context, useHdr: Boolean): GlShaderProgram =
        LutFxShaderProgram(look, mix, useHdr)
}
