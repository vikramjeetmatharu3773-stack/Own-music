package com.example.feature.ai

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.ai.ChatMessage
import com.example.core.ai.CoverImageSize
import com.example.core.ai.LumaAiModelTier
import com.example.core.ai.LumaAiRole
import com.example.core.designsystem.AmbientTintBackground
import com.example.core.designsystem.LocalGlassLabConfig
import com.example.core.designsystem.MatteGlassSurface
import com.example.core.designsystem.MatteReactiveButton
import com.example.data.model.Track
import com.example.ui.ImageGenUiState
import com.example.ui.theme.LumaError
import com.example.ui.theme.LumaTextMuted
import com.example.ui.theme.LumaTextPrimary
import com.example.ui.theme.LumaTextSecondary

@Composable
fun AiStudioScreen(
    initialTab: Int,
    currentTrack: Track?,
    selectedModel: LumaAiModelTier,
    selectedRole: LumaAiRole,
    messages: List<ChatMessage>,
    isChatBusy: Boolean,
    chatError: String?,
    selectedImageSize: CoverImageSize,
    imageGenState: ImageGenUiState,
    onDismiss: () -> Unit,
    onSelectModel: (LumaAiModelTier) -> Unit,
    onSelectRole: (LumaAiRole) -> Unit,
    onSendMessage: (String) -> Unit,
    onClearChat: () -> Unit,
    onSelectImageSize: (CoverImageSize) -> Unit,
    onGenerateCoverArt: (String) -> Unit,
    onApplyCoverToCurrentTrack: (Bitmap, String) -> Unit
) {
    val config = LocalGlassLabConfig.current
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab) }

    BackHandler(onBack = onDismiss)

    AmbientTintBackground(
        tintColor = Color(0xFF333D52),
        secondaryTint = Color(0xFF1A1E26)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .imePadding()
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.KeyboardArrowDown, stringResource(R.string.cd_close), tint = LumaTextPrimary)
                }
                Text(
                    text = "Luma Studio AI",
                    style = MaterialTheme.typography.titleMedium,
                    color = LumaTextPrimary,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                if (activeTab == 0 && messages.isNotEmpty()) {
                    IconButton(onClick = onClearChat) {
                        Icon(Icons.Rounded.DeleteOutline, "Clear chat", tint = LumaTextSecondary, modifier = Modifier.size(20.dp))
                    }
                } else {
                    Spacer(Modifier.width(48.dp))
                }
            }

            // Segmented Tabs: Assistant vs Cover Art
            MatteGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = CircleShape
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Assistant" to Icons.Rounded.AutoAwesome, "Cover Art" to Icons.Rounded.Image)
                        .forEachIndexed { idx, (label, icon) ->
                            val selected = activeTab == idx
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(CircleShape)
                                    .background(if (selected) config.activeAccent else Color.Transparent)
                                    .testTag("ai_tab_$idx")
                                    .clickable { activeTab = idx }
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    icon,
                                    null,
                                    tint = if (selected) Color(0xFF0B0D12) else LumaTextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color(0xFF0B0D12) else LumaTextPrimary
                                )
                            }
                        }
                }
            }

            Spacer(Modifier.height(12.dp))

            if (activeTab == 0) {
                AssistantChatTab(
                    selectedModel = selectedModel,
                    selectedRole = selectedRole,
                    messages = messages,
                    isBusy = isChatBusy,
                    errorText = chatError,
                    onSelectModel = onSelectModel,
                    onSelectRole = onSelectRole,
                    onSendMessage = onSendMessage,
                    modifier = Modifier.weight(1f)
                )
            } else {
                CoverArtTab(
                    currentTrack = currentTrack,
                    selectedImageSize = selectedImageSize,
                    imageGenState = imageGenState,
                    onSelectSize = onSelectImageSize,
                    onGenerate = onGenerateCoverArt,
                    onApplyToTrack = onApplyCoverToCurrentTrack,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun AssistantChatTab(
    selectedModel: LumaAiModelTier,
    selectedRole: LumaAiRole,
    messages: List<ChatMessage>,
    isBusy: Boolean,
    errorText: String?,
    onSelectModel: (LumaAiModelTier) -> Unit,
    onSelectRole: (LumaAiRole) -> Unit,
    onSendMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val config = LocalGlassLabConfig.current
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        // Model tier selector (Flash-Lite / Helium / Neon / Carbon)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LumaAiModelTier.entries.forEach { tier ->
                val selected = tier == selectedModel
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (selected) config.activeAccent else Color.White.copy(alpha = 0.08f))
                        .testTag("ai_model_${tier.name.lowercase()}")
                        .clickable { onSelectModel(tier) }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = tier.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) Color(0xFF0B0D12) else LumaTextPrimary
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "${selectedModel.label} · ${selectedModel.subtitle}  •  Role: ${selectedRole.label}",
            style = MaterialTheme.typography.labelSmall,
            color = LumaTextMuted
        )

        Spacer(Modifier.height(8.dp))

        // Role selector pills (System instruction personas)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LumaAiRole.entries.forEach { role ->
                val selected = role == selectedRole
                MatteReactiveButton(
                    onClick = { onSelectRole(role) },
                    isActive = selected,
                    shape = RoundedCornerShape(12.dp),
                    horizontalPadding = 12.dp,
                    verticalPadding = 6.dp
                ) {
                    Text(
                        text = role.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) config.activeAccent else LumaTextSecondary
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Chat message thread
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty()) {
                item(key = "chat_empty") {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Ask about EQ tuning, playlists, or lyrics",
                            style = MaterialTheme.typography.titleMedium,
                            color = LumaTextPrimary
                        )
                        listOf(
                            "Tune a 5-band EQ for late-night Punjabi vocals",
                            "Build a 4-track ambient sequence after Neon Monsoon",
                            "Explain the mood of ਚੰਨ ਦੀ ਰਾਤ in English"
                        ).forEach { prompt ->
                            MatteGlassSurface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSendMessage(prompt) },
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    text = prompt,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = LumaTextSecondary,
                                    modifier = Modifier.fillMaxWidth().padding(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (msg.isUser) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    MatteGlassSurface(
                        modifier = Modifier.fillMaxWidth(0.88f),
                        isActive = msg.isUser,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (!msg.isUser && msg.modelLabel.isNotBlank()) {
                                Text(
                                    text = msg.modelLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LumaTextMuted
                                )
                            }
                            Text(
                                text = if (msg.text.isBlank() && msg.isStreaming) "Thinking..." else msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = LumaTextPrimary
                            )
                        }
                    }
                }
            }
        }

        if (!errorText.isNullOrBlank()) {
            MatteGlassSurface(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = errorText,
                    style = MaterialTheme.typography.bodySmall,
                    color = LumaError,
                    modifier = Modifier.fillMaxWidth().padding(12.dp)
                )
            }
        }

        // Composer row
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Ask ${selectedModel.label}...", color = LumaTextMuted) },
                singleLine = false,
                maxLines = 3,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = config.activeAccent.copy(alpha = 0.6f),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
                    focusedTextColor = LumaTextPrimary,
                    unfocusedTextColor = LumaTextPrimary
                ),
                modifier = Modifier.weight(1f).testTag("ai_chat_input")
            )
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (inputText.isNotBlank() && !isBusy) config.activeAccent else Color.White.copy(alpha = 0.14f))
                    .testTag("ai_chat_send")
                    .clickable(enabled = inputText.isNotBlank() && !isBusy) {
                        val toSend = inputText
                        inputText = ""
                        onSendMessage(toSend)
                    },
                contentAlignment = Alignment.Center
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = LumaTextPrimary
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = stringResource(R.string.cd_send_message),
                        tint = if (inputText.isNotBlank()) Color(0xFF0B0D12) else LumaTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CoverArtTab(
    currentTrack: Track?,
    selectedImageSize: CoverImageSize,
    imageGenState: ImageGenUiState,
    onSelectSize: (CoverImageSize) -> Unit,
    onGenerate: (String) -> Unit,
    onApplyToTrack: (Bitmap, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val config = LocalGlassLabConfig.current
    var prompt by remember {
        mutableStateOf(
            "Minimalist matte frosted glass waves over a midnight indigo and warm amber glow, atmospheric album cover, no text"
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Model: gemini-nano-banana-3",
            style = MaterialTheme.typography.labelMedium,
            color = LumaTextMuted
        )

        // Image Resolution Selector: 1K / 2K / 4K
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Resolution", style = MaterialTheme.typography.bodySmall, color = LumaTextSecondary, modifier = Modifier.weight(1f))
            CoverImageSize.entries.forEach { sizeOption ->
                val selected = sizeOption == selectedImageSize
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (selected) config.activeAccent else Color.White.copy(alpha = 0.08f))
                        .testTag("ai_size_${sizeOption.label.lowercase()}")
                        .clickable { onSelectSize(sizeOption) }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = sizeOption.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) Color(0xFF0B0D12) else LumaTextPrimary
                    )
                }
            }
        }

        OutlinedTextField(
            value = prompt,
            onValueChange = { prompt = it },
            minLines = 3,
            maxLines = 5,
            shape = RoundedCornerShape(16.dp),
            label = { Text("Artwork prompt", color = LumaTextSecondary) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = config.activeAccent.copy(alpha = 0.6f),
                unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
                focusedTextColor = LumaTextPrimary,
                unfocusedTextColor = LumaTextPrimary
            ),
            modifier = Modifier.fillMaxWidth().testTag("ai_cover_prompt_input")
        )

        // Generate button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(if (imageGenState !is ImageGenUiState.Loading) config.activeAccent else Color.White.copy(alpha = 0.2f))
                .testTag("ai_cover_generate_button")
                .clickable(enabled = imageGenState !is ImageGenUiState.Loading) { onGenerate(prompt) }
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (imageGenState is ImageGenUiState.Loading) "Synthesizing ${selectedImageSize.label} cover..." else "Generate ${selectedImageSize.label} Cover Art",
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFF0B0D12)
            )
        }

        // Preview Box
        MatteGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            shape = RoundedCornerShape(config.resolveCornerDp(16.dp, 24.dp))
        ) {
            when (val state = imageGenState) {
                is ImageGenUiState.Idle -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(Icons.Rounded.Image, null, tint = LumaTextMuted, modifier = Modifier.size(38.dp))
                        Text(
                            text = "Generate custom matte album artwork in 1K, 2K, or 4K",
                            style = MaterialTheme.typography.bodySmall,
                            color = LumaTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                is ImageGenUiState.Loading -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = config.activeAccent)
                        Text(
                            text = "Generating ${selectedImageSize.label} artwork (may take 30–60s)...",
                            style = MaterialTheme.typography.bodySmall,
                            color = LumaTextSecondary
                        )
                    }
                }
                is ImageGenUiState.Success -> {
                    Image(
                        bitmap = state.bitmap.asImageBitmap(),
                        contentDescription = stringResource(R.string.cd_generate_art),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                is ImageGenUiState.Error -> {
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = LumaError,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        }

        if (imageGenState is ImageGenUiState.Success && currentTrack != null) {
            MatteReactiveButton(
                onClick = { onApplyToTrack(imageGenState.bitmap, imageGenState.uriString) },
                isActive = true,
                shape = CircleShape,
                modifier = Modifier.fillMaxWidth().testTag("ai_cover_apply_button")
            ) {
                Icon(Icons.Rounded.Check, null, tint = config.activeAccent, modifier = Modifier.size(18.dp))
                Text(
                    text = "Apply to \"${currentTrack.title}\"",
                    style = MaterialTheme.typography.labelLarge,
                    color = LumaTextPrimary
                )
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
