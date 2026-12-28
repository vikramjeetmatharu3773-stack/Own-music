package com.example.feature.glasslab

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.designsystem.AmbientTintBackground
import com.example.core.designsystem.GlassLabConfig
import com.example.core.designsystem.GlassThemePreset
import com.example.core.designsystem.LocalGlassLabConfig
import com.example.core.designsystem.LumaFontPairing
import com.example.core.designsystem.LumaMusicBar
import com.example.core.designsystem.MatteGlassSurface
import com.example.core.designsystem.MatteReactiveButton
import com.example.core.designsystem.MatteSlider
import com.example.core.designsystem.MusicBarStyle
import com.example.core.designsystem.NowPlayingLayout
import com.example.core.designsystem.colorToHex
import com.example.ui.theme.LumaAccentPalette
import com.example.ui.theme.LumaTextMuted
import com.example.ui.theme.LumaTextPrimary
import com.example.ui.theme.LumaTextSecondary

@Composable
fun GlassLabScreen(
    config: GlassLabConfig,
    bundledPresets: List<GlassThemePreset>,
    customPresets: List<GlassThemePreset>,
    onDismiss: () -> Unit,
    onUpdateConfig: ((GlassLabConfig) -> GlassLabConfig) -> Unit,
    onApplyPreset: (GlassThemePreset) -> Unit,
    onSaveCustomPreset: (String) -> Unit,
    onReset: () -> Unit
) {
    var showSaveDialog by remember { mutableStateOf(false) }
    var presetName by remember { mutableStateOf("") }
    var showExportDialog by remember { mutableStateOf(false) }

    BackHandler(onBack = onDismiss)

    AmbientTintBackground(
        tintColor = Color(0xFF3E4656),
        secondaryTint = Color(0xFF1A1E26)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "gl_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.KeyboardArrowDown, stringResource(R.string.cd_close), tint = LumaTextPrimary)
                    }
                    Text(
                        text = "Appearance",
                        style = MaterialTheme.typography.titleSmall,
                        color = LumaTextSecondary,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                    TextButton(onClick = { showExportDialog = true }) {
                        Text("JSON", color = LumaTextSecondary, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            item(key = "gl_title") {
                Text(
                    text = "Glass Lab",
                    style = MaterialTheme.typography.displaySmall,
                    color = LumaTextPrimary
                )
            }

            // Live Preview Matte Card matching mockup
            item(key = "gl_live_preview") {
                val previewShape = RoundedCornerShape(config.resolveCornerDp(16.dp, 26.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .clip(previewShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF3A4152),
                                    Color(0xFF565E70),
                                    Color(0xFF282E3A)
                                )
                            )
                        )
                        .border(0.9.dp, Color.White.copy(alpha = 0.14f), previewShape),
                    contentAlignment = Alignment.Center
                ) {
                    MatteGlassSurface(
                        modifier = Modifier
                            .fillMaxWidth(0.80f)
                            .padding(vertical = 10.dp),
                        shape = RoundedCornerShape(config.resolveCornerDp(12.dp, 22.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Live preview",
                                style = MaterialTheme.typography.titleMedium,
                                color = LumaTextPrimary
                            )
                            LumaMusicBar(
                                progress = 0.56f,
                                isPlaying = true,
                                onSeek = {},
                                style = config.musicBarStyle,
                                interactive = false,
                                modifier = Modifier.height(26.dp)
                            )
                        }
                    }
                }
            }

            // Music Bar Style picker (all 6!)
            item(key = "gl_music_bar_picker") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Music bar style",
                        style = MaterialTheme.typography.titleMedium,
                        color = LumaTextPrimary
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MusicBarStyle.entries.forEach { style ->
                            val selected = style == config.musicBarStyle
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.clickable {
                                    onUpdateConfig { it.copy(musicBarStyle = style) }
                                }
                            ) {
                                MatteGlassSurface(
                                    modifier = Modifier
                                        .width(84.dp)
                                        .height(62.dp)
                                        .testTag("gl_bar_${style.name.lowercase()}"),
                                    isActive = selected,
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    LumaMusicBar(
                                        progress = 0.62f,
                                        isPlaying = true,
                                        onSeek = {},
                                        style = style,
                                        interactive = false,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp)
                                            .height(24.dp)
                                    )
                                }
                                Text(
                                    text = style.displayName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) config.activeAccent else LumaTextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // Glass sliders matching mockup
            item(key = "gl_sliders") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    GlassLabSliderRow(
                        label = "Blur",
                        valueText = "${(config.blurPercent * 100).toInt()}",
                        value = config.blurPercent,
                        onChange = { v -> onUpdateConfig { it.copy(blurPercent = v) } }
                    )
                    GlassLabSliderRow(
                        label = "Frost",
                        valueText = "${(config.frostPercent * 100).toInt()}",
                        value = config.frostPercent,
                        onChange = { v -> onUpdateConfig { it.copy(frostPercent = v) } }
                    )
                    GlassLabSliderRow(
                        label = "Tint",
                        valueText = "${(config.tintPercent * 100).toInt()}",
                        value = config.tintPercent,
                        onChange = { v -> onUpdateConfig { it.copy(tintPercent = v) } }
                    )
                    GlassLabSliderRow(
                        label = "Corner radius",
                        valueText = "${(config.cornerRadiusPercent * 100).toInt()}",
                        value = config.cornerRadiusPercent,
                        onChange = { v -> onUpdateConfig { it.copy(cornerRadiusPercent = v) } }
                    )
                    GlassLabSliderRow(
                        label = "Ambient glow",
                        valueText = "${(config.ambientGlowPercent * 100).toInt()}",
                        value = config.ambientGlowPercent,
                        onChange = { v -> onUpdateConfig { it.copy(ambientGlowPercent = v) } }
                    )
                    GlassLabSliderRow(
                        label = "Animation speed",
                        valueText = String.format("%.2fx", config.animationSpeed),
                        value = ((config.animationSpeed - 0.5f) / 1.0f).coerceIn(0f, 1f),
                        onChange = { v -> onUpdateConfig { it.copy(animationSpeed = 0.5f + v) } }
                    )
                }
            }

            // Accent color picker & switches
            item(key = "gl_accent_and_toggles") {
                MatteGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(config.resolveCornerDp())
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text("Accent tone", style = MaterialTheme.typography.titleSmall, color = LumaTextSecondary)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            LumaAccentPalette.forEach { (name, color) ->
                                val hex = colorToHex(color)
                                val selected = config.activeAccentHex.equals(hex, ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                        .then(
                                            if (selected) Modifier.border(2.5.dp, Color(0xFF0B0D12), CircleShape) else Modifier
                                        )
                                        .clickable { onUpdateConfig { it.copy(activeAccentHex = hex) } }
                                )
                            }
                        }

                        // Now Playing layout selector
                        Text("Now Playing layout", style = MaterialTheme.typography.titleSmall, color = LumaTextSecondary)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NowPlayingLayout.entries.forEach { layout ->
                                val active = layout == config.nowPlayingLayout
                                Text(
                                    text = layout.displayName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) Color(0xFF0B0D12) else LumaTextPrimary,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (active) config.activeAccent else Color.White.copy(alpha = 0.08f))
                                        .clickable { onUpdateConfig { it.copy(nowPlayingLayout = layout) } }
                                        .padding(horizontal = 14.dp, vertical = 7.dp)
                                )
                            }
                        }

                        // Font pairing selector
                        Text("Font pairing", style = MaterialTheme.typography.titleSmall, color = LumaTextSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LumaFontPairing.entries.forEach { font ->
                                val active = font == config.fontPairing
                                Text(
                                    text = font.displayName,
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = font.family),
                                    color = if (active) Color(0xFF0B0D12) else LumaTextPrimary,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (active) config.activeAccent else Color.White.copy(alpha = 0.08f))
                                        .clickable { onUpdateConfig { it.copy(fontPairing = font) } }
                                        .padding(horizontal = 14.dp, vertical = 7.dp)
                                )
                            }
                        }

                        GlassToggleRow(
                            label = "AMOLED True Black",
                            checked = config.amoledTrueBlack,
                            onCheckedChange = { v -> onUpdateConfig { it.copy(amoledTrueBlack = v) } }
                        )
                        GlassToggleRow(
                            label = "Floating matte bottom bar",
                            checked = config.floatingBottomDock,
                            onCheckedChange = { v -> onUpdateConfig { it.copy(floatingBottomDock = v) } }
                        )
                        GlassToggleRow(
                            label = "Show codec badges",
                            checked = config.showCodecBadges,
                            onCheckedChange = { v -> onUpdateConfig { it.copy(showCodecBadges = v) } }
                        )
                    }
                }
            }

            // Presets row
            item(key = "gl_presets") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Presets", style = MaterialTheme.typography.titleMedium, color = LumaTextPrimary)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        (bundledPresets + customPresets).forEach { preset ->
                            val selected = preset.id == config.activePresetId
                            MatteReactiveButton(
                                onClick = { onApplyPreset(preset) },
                                isActive = selected,
                                shape = CircleShape,
                                horizontalPadding = 16.dp,
                                verticalPadding = 9.dp
                            ) {
                                Text(
                                    text = preset.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) config.activeAccent else LumaTextPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Reset & Save Preset buttons matching mockup bottom bar
            item(key = "gl_actions") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MatteReactiveButton(
                        onClick = onReset,
                        shape = CircleShape,
                        modifier = Modifier.weight(1f).testTag("gl_reset_button")
                    ) {
                        Text(
                            text = "Reset",
                            style = MaterialTheme.typography.labelLarge,
                            color = LumaTextPrimary,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(config.activeAccent)
                            .testTag("gl_save_preset_button")
                            .clickable { showSaveDialog = true }
                            .padding(vertical = 13.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Save preset",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF0B0D12)
                        )
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            containerColor = Color(0xFF151922),
            title = { Text("Save Glass Lab preset", color = LumaTextPrimary) },
            text = {
                OutlinedTextField(
                    value = presetName,
                    onValueChange = { presetName = it },
                    singleLine = true,
                    placeholder = { Text("Evening Slate", color = LumaTextMuted) }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSaveCustomPreset(presetName)
                        presetName = ""
                        showSaveDialog = false
                    }
                ) {
                    Text("Save", color = config.activeAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Cancel", color = LumaTextSecondary)
                }
            }
        )
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            containerColor = Color(0xFF151922),
            title = { Text(".luma-theme.json", color = LumaTextPrimary) },
            text = {
                Text(
                    text = config.toJsonString("Exported Theme"),
                    style = MaterialTheme.typography.bodySmall,
                    color = LumaTextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text("Done", color = config.activeAccent)
                }
            }
        )
    }
}

@Composable
private fun GlassLabSliderRow(
    label: String,
    valueText: String,
    value: Float,
    onChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = LumaTextPrimary, modifier = Modifier.weight(1f))
            Text(valueText, style = MaterialTheme.typography.labelLarge, color = LumaTextSecondary)
        }
        MatteSlider(value = value, onValueChange = onChange)
    }
}

@Composable
private fun GlassToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val config = LocalGlassLabConfig.current
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = LumaTextPrimary, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF0B0D12),
                checkedTrackColor = config.activeAccent
            )
        )
    }
}
