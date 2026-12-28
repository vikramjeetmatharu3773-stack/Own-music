package com.example.core.ai

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.ImageConfig
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.ImageSize
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.File
import java.io.FileOutputStream

private const val TAG = "LumaAiRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val IMAGE_TIMEOUT_MS = 60_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

enum class LumaAiModelTier(
    val modelId: String,
    val label: String,
    val subtitle: String,
    val thinkingLevel: ThinkingLevel
) {
    FAST_LITE(
        modelId = "gemini-3.5-flash-lite",
        label = "Flash-Lite",
        subtitle = "Instant low-latency",
        thinkingLevel = ThinkingLevel.MINIMAL
    ),
    GENERAL_HELIUM(
        modelId = "gemini-helium",
        label = "Helium",
        subtitle = "Balanced everyday",
        thinkingLevel = ThinkingLevel.LOW
    ),
    COMPLEX_NEON(
        modelId = "gemini-4-neon",
        label = "Neon",
        subtitle = "Complex interactive",
        thinkingLevel = ThinkingLevel.LOW
    ),
    DEEP_CARBON(
        modelId = "gemini-4-carbon",
        label = "Carbon",
        subtitle = "Deep reasoning",
        thinkingLevel = ThinkingLevel.LOW
    )
}

enum class LumaAiRole(
    val label: String,
    val systemPrompt: String
) {
    SOUND_ENGINEER(
        label = "Sound Engineer",
        systemPrompt = "You are Luma's expert mastering and acoustics engineer. Give concise, practical EQ frequency recommendations, DSP tuning tips, and headphone guidance suited to local lossless audio playback."
    ),
    CURATOR(
        label = "Playlist Curator",
        systemPrompt = "You are Luma's thoughtful music curator. Suggest cohesive listening arcs, track pairings, and mood-based playlists across electronic, ambient, acoustic, indie, Punjabi, and Hindi genres."
    ),
    LYRIC_SCHOLAR(
        label = "Lyric Guide",
        systemPrompt = "You are Luma's lyric analyst and translator. Explain themes, poetic imagery, and cultural nuance clearly, including Punjabi (Gurmukhi) and Hindi (Devanagari) passages."
    ),
    QUICK_HELPER(
        label = "Quick Helper",
        systemPrompt = "You are Luma's ultra-fast music companion. Respond crisply in 2 to 4 concise sentences with zero filler."
    )
}

enum class CoverImageSize(val label: String, val sdkSize: ImageSize) {
    SIZE_1K("1K", ImageSize.SIZE_1K),
    SIZE_2K("2K", ImageSize.SIZE_2K),
    SIZE_4K("4K", ImageSize.SIZE_4K)
}

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val modelLabel: String = "",
    val isStreaming: Boolean = false
)

class LumaAiRepository(private val context: Context) {

    private fun buildTextModel(tier: LumaAiModelTier, role: LumaAiRole): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = tier.modelId,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = tier.thinkingLevel
                }
            },
            systemInstruction = content { text(role.systemPrompt) }
        )

    private val fastFallbackModels: MutableMap<LumaAiRole, GenerativeModel> = mutableMapOf()

    private fun getFallbackModel(role: LumaAiRole): GenerativeModel =
        fastFallbackModels.getOrPut(role) {
            buildTextModel(LumaAiModelTier.FAST_LITE, role)
        }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    suspend fun streamChatReply(
        history: List<Content>,
        userMessage: String,
        tier: LumaAiModelTier,
        role: LumaAiRole,
        onDelta: (accumulated: String, activeLabel: String) -> Unit
    ): String {
        val primary = buildTextModel(tier, role)
        val fallback = getFallbackModel(role)

        suspend fun execute(model: GenerativeModel, label: String): String {
            val chat = model.startChat(history = history)
            val buffer = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onDelta(buffer.toString(), label)
                }
            }
            return buffer.toString()
        }

        if (tier == LumaAiModelTier.FAST_LITE) {
            return withTimeout(FALLBACK_TIMEOUT_MS) {
                execute(fallback, tier.label)
            }
        }

        return try {
            withTimeout(PRIMARY_TIMEOUT_MS) {
                execute(primary, tier.label)
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model ${tier.modelId} timed out; falling back to flash-lite", e)
            withTimeout(FALLBACK_TIMEOUT_MS) {
                execute(fallback, "${LumaAiModelTier.FAST_LITE.label} (fallback)")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model ${tier.modelId} hit transient error; falling back to flash-lite", e)
            withTimeout(FALLBACK_TIMEOUT_MS) {
                execute(fallback, "${LumaAiModelTier.FAST_LITE.label} (fallback)")
            }
        }
    }

    suspend fun generateQuickInsight(prompt: String): String {
        val model = getFallbackModel(LumaAiRole.QUICK_HELPER)
        val buffer = StringBuilder()
        withTimeout(FALLBACK_TIMEOUT_MS) {
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
        }
        return buffer.toString()
    }

    suspend fun generateCoverArt(
        prompt: String,
        imageSize: CoverImageSize
    ): Pair<Bitmap, String> {
        val config = generationConfig {
            responseModalities = listOf(ResponseModality.IMAGE)
            imageConfig = ImageConfig.builder()
                .setImageSize(imageSize.sdkSize)
                .build()
        }
        val imageModel = Firebase.ai.generativeModel(
            modelName = "gemini-nano-banana-3",
            generationConfig = config
        )
        val bitmap = withTimeout(IMAGE_TIMEOUT_MS) {
            val response = imageModel.generateContent(prompt)
            response.candidates.firstOrNull()
                ?.content?.parts?.filterIsInstance<ImagePart>()
                ?.firstOrNull()?.image
                ?: error("No image was returned by gemini-nano-banana-3.")
        }
        val savedPath = withContext(Dispatchers.IO) {
            val dir = File(context.filesDir, "generated_covers").apply { mkdirs() }
            val file = File(dir, "cover_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            file.toURI().toString()
        }
        return bitmap to savedPath
    }
}
