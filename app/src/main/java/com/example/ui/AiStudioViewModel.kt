package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.ai.ChatMessage
import com.example.core.ai.CoverImageSize
import com.example.core.ai.LumaAiModelTier
import com.example.core.ai.LumaAiRepository
import com.example.core.ai.LumaAiRole
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TAG = "AiStudioViewModel"

sealed interface ImageGenUiState {
    data object Idle : ImageGenUiState
    data object Loading : ImageGenUiState
    data class Success(val bitmap: Bitmap, val uriString: String, val sizeLabel: String, val prompt: String) : ImageGenUiState
    data class Error(val message: String) : ImageGenUiState
}

class AiStudioViewModel(application: Application) : AndroidViewModel(application) {
    private val aiRepository = LumaAiRepository(application.applicationContext)
    private val conversationHistory = mutableListOf<Content>()

    private val _selectedModel = MutableStateFlow(LumaAiModelTier.GENERAL_HELIUM)
    val selectedModel: StateFlow<LumaAiModelTier> = _selectedModel.asStateFlow()

    private val _selectedRole = MutableStateFlow(LumaAiRole.SOUND_ENGINEER)
    val selectedRole: StateFlow<LumaAiRole> = _selectedRole.asStateFlow()

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isChatBusy = MutableStateFlow(false)
    val isChatBusy: StateFlow<Boolean> = _isChatBusy.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    private val _selectedImageSize = MutableStateFlow(CoverImageSize.SIZE_1K)
    val selectedImageSize: StateFlow<CoverImageSize> = _selectedImageSize.asStateFlow()

    private val _imageGenState = MutableStateFlow<ImageGenUiState>(ImageGenUiState.Idle)
    val imageGenState: StateFlow<ImageGenUiState> = _imageGenState.asStateFlow()

    private val _quickInsightState = MutableStateFlow<String?>(null)
    val quickInsightState: StateFlow<String?> = _quickInsightState.asStateFlow()

    fun selectModel(tier: LumaAiModelTier) {
        _selectedModel.value = tier
    }

    fun selectRole(role: LumaAiRole) {
        _selectedRole.value = role
    }

    fun selectImageSize(size: CoverImageSize) {
        _selectedImageSize.value = size
    }

    fun clearChat() {
        conversationHistory.clear()
        _messages.value = emptyList()
        _chatError.value = null
    }

    fun sendMessage(rawText: String, activeTrackContext: String? = null) {
        val text = rawText.trim()
        if (text.isEmpty() || _isChatBusy.value) return

        val tier = _selectedModel.value
        val role = _selectedRole.value
        val userMsgId = "u_${System.currentTimeMillis()}"
        val modelMsgId = "m_${System.currentTimeMillis() + 1}"

        val contextualPrompt = if (!activeTrackContext.isNullOrBlank()) {
            "$text\n(Now playing context: $activeTrackContext)"
        } else {
            text
        }

        _chatError.value = null
        _isChatBusy.value = true
        _messages.value = _messages.value +
            ChatMessage(id = userMsgId, isUser = true, text = text) +
            ChatMessage(id = modelMsgId, isUser = false, text = "", modelLabel = tier.label, isStreaming = true)

        viewModelScope.launch {
            try {
                val reply = aiRepository.streamChatReply(
                    history = conversationHistory.toList(),
                    userMessage = contextualPrompt,
                    tier = tier,
                    role = role,
                    onDelta = { accumulated, activeLabel ->
                        _messages.value = _messages.value.map { msg ->
                            if (msg.id == modelMsgId) {
                                msg.copy(text = accumulated, modelLabel = activeLabel, isStreaming = true)
                            } else {
                                msg
                            }
                        }
                    }
                )
                if (reply.isNotBlank()) {
                    conversationHistory.add(content("user") { text(contextualPrompt) })
                    conversationHistory.add(content("model") { text(reply) })
                    _messages.value = _messages.value.map { msg ->
                        if (msg.id == modelMsgId) msg.copy(text = reply, isStreaming = false) else msg
                    }
                } else {
                    _messages.value = _messages.value.filterNot { it.id == modelMsgId }
                    _chatError.value = "The model returned an empty response."
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chat timed out", e)
                _messages.value = _messages.value.filterNot { it.id == modelMsgId }
                _chatError.value = "Request timed out. Try Flash-Lite for faster replies."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chat request failed", e)
                _messages.value = _messages.value.filterNot { it.id == modelMsgId }
                _chatError.value = e.localizedMessage ?: "Gemini request failed. Check Firebase setup."
            } finally {
                _isChatBusy.value = false
            }
        }
    }

    fun requestQuickTrackMood(title: String, artist: String, genre: String) {
        viewModelScope.launch {
            _quickInsightState.value = "Thinking..."
            try {
                val result = aiRepository.generateQuickInsight(
                    "Give a 1-sentence atmospheric listening note and suggested EQ vibe for \"$title\" by $artist ($genre)."
                )
                _quickInsightState.value = result.ifBlank { "No quick insight returned." }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Quick insight failed", e)
                _quickInsightState.value = "Unavailable: ${e.localizedMessage ?: "Check Firebase setup"}"
            }
        }
    }

    fun clearQuickInsight() {
        _quickInsightState.value = null
    }

    fun generateCoverArt(prompt: String) {
        val cleaned = prompt.trim()
        if (cleaned.isEmpty()) return
        val size = _selectedImageSize.value
        _imageGenState.value = ImageGenUiState.Loading

        viewModelScope.launch {
            try {
                val (bitmap, savedUri) = aiRepository.generateCoverArt(
                    prompt = cleaned,
                    imageSize = size
                )
                _imageGenState.value = ImageGenUiState.Success(
                    bitmap = bitmap,
                    uriString = savedUri,
                    sizeLabel = size.label,
                    prompt = cleaned
                )
            } catch (e: TimeoutCancellationException) {
                _imageGenState.value = ImageGenUiState.Error("Image generation timed out after 60 seconds.")
            } catch (e: QuotaExceededException) {
                _imageGenState.value = ImageGenUiState.Error("Rate limit exceeded. Please try again later.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Cover art generation failed", e)
                _imageGenState.value = ImageGenUiState.Error(
                    e.localizedMessage ?: "Image generation failed. Ensure Firebase setup is accepted."
                )
            }
        }
    }
}
