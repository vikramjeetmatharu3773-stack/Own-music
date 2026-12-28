package com.example.feature.equalizer

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.rounded.BluetoothAudio
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.audio.EqPresets
import com.example.core.designsystem.AmbientTintBackground
import com.example.core.designsystem.LocalGlassLabConfig
import com.example.core.designsystem.MatteGlassSurface
import com.example.core.designsystem.MatteSlider
import com.example.core.designsystem.MatteVerticalEqSlider
import com.example.data.model.DspSettings
import com.example.ui.theme.LumaTextMuted
import com.example.ui.theme.LumaTextPrimary
import com.example.ui.theme.LumaTextSecondary

@Composable
fun EqualizerScreen(
    dsp: DspSettings,
    onDismiss: () -> Unit,
    onToggleEnabled: () -> Unit,
    onSelectPreset: (String) -> Unit,
    onToggleTenBand: () -> Unit,
    onBandChange: (Int, Float) -> Unit,
    onBassChange: (Int) -> Unit,
    onSurroundChange: (Int) -> Unit,
    onLoudnessChange: (Int) -> Unit,
    onBalanceChange: (Float) -> Unit,
    onToggleMono: () -> Unit,
    onSelectOutputProfile: (String) -> Unit
) {
    val config = LocalGlassLabConfig.current
    val bands = if (dsp.isTenBandMode) dsp.bands10 else dsp.bands5
    val labels = if (dsp.isTenBandMode) EqPresets.bands10Labels else EqPresets.bands5Labels
    val presets = EqPresets.presets5.keys.toList()

    BackHandler(onBack = onDismiss)

    AmbientTintBackground(
        tintColor = Color(0xFF4A3D2E),
        secondaryTint = Color(0xFF1F1C18)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "eq_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = LumaTextPrimary
                        )
                    }
                    Text(
                        text = "Sound",
                        style = MaterialTheme.typography.titleSmall,
                        color = LumaTextSecondary,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                    // Clean white On/Off pill matching mockup
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (dsp.enabled) config.activeAccent else Color.White.copy(alpha = 0.14f))
                            .testTag("eq_master_toggle")
                            .clickable(onClick = onToggleEnabled)
                            .padding(horizontal = 16.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = if (dsp.enabled) "On" else "Off",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (dsp.enabled) Color(0xFF0B0D12) else LumaTextPrimary
                        )
                    }
                }
            }

            item(key = "eq_title_presets") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Equalizer",
                            style = MaterialTheme.typography.displaySmall,
                            color = LumaTextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.10f))
                                .testTag("eq_band_mode_toggle")
                                .clickable(onClick = onToggleTenBand)
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = if (dsp.isTenBandMode) "10-band" else "5-band",
                                style = MaterialTheme.typography.labelLarge,
                                color = LumaTextPrimary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        presets.forEach { preset ->
                            val selected = preset == dsp.activePreset
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (selected) config.activeAccent else Color.White.copy(alpha = 0.08f))
                                    .testTag("eq_preset_${preset.lowercase().replace(" ", "_")}")
                                    .clickable { onSelectPreset(preset) }
                                    .padding(horizontal = 16.dp, vertical = 9.dp)
                            ) {
                                Text(
                                    text = preset,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color(0xFF0B0D12) else LumaTextPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Vertical monochrome EQ sliders panel matching mockup
            item(key = "eq_sliders_panel") {
                MatteGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(config.resolveCornerDp(16.dp, 24.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (dsp.isTenBandMode) Modifier.horizontalScroll(rememberScrollState()) else Modifier
                            )
                            .padding(horizontal = 12.dp, vertical = 20.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        bands.forEachIndexed { index, value ->
                            val dbText = String.format("%+.0f", value * 15f)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = if (dsp.isTenBandMode) Modifier.width(52.dp) else Modifier.weight(1f)
                            ) {
                                Text(
                                    text = dbText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LumaTextMuted
                                )
                                MatteVerticalEqSlider(
                                    value = value,
                                    onValueChange = { onBandChange(index, it) },
                                    enabled = dsp.enabled
                                )
                                Text(
                                    text = labels.getOrElse(index) { "" },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = LumaTextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // Bass boost, Surround, Loudness, Balance matte cards
            item(key = "dsp_bass") {
                DspSliderCard(
                    label = "Bass boost",
                    valueText = "${dsp.bassBoostPercent}%",
                    value = dsp.bassBoostPercent / 100f,
                    onValueChange = { onBassChange((it * 100).toInt()) }
                )
            }
            item(key = "dsp_surround") {
                DspSliderCard(
                    label = "Surround",
                    valueText = "${dsp.surroundPercent}%",
                    value = dsp.surroundPercent / 100f,
                    onValueChange = { onSurroundChange((it * 100).toInt()) }
                )
            }
            item(key = "dsp_loudness") {
                DspSliderCard(
                    label = "Loudness",
                    valueText = "${dsp.loudnessPercent}%",
                    value = dsp.loudnessPercent / 100f,
                    onValueChange = { onLoudnessChange((it * 100).toInt()) }
                )
            }
            item(key = "dsp_balance") {
                DspSliderCard(
                    label = "L/R Balance",
                    valueText = when {
                        dsp.stereoBalance < -0.08f -> "L ${(-dsp.stereoBalance * 100).toInt()}%"
                        dsp.stereoBalance > 0.08f -> "R ${(dsp.stereoBalance * 100).toInt()}%"
                        else -> "Center"
                    },
                    value = (dsp.stereoBalance + 1f) / 2f,
                    onValueChange = { onBalanceChange(it * 2f - 1f) }
                )
            }

            // Per-device EQ profile selector + mono toggle
            item(key = "dsp_output_profiles") {
                MatteGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(config.resolveCornerDp())
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Output profile", style = MaterialTheme.typography.titleSmall, color = LumaTextSecondary)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "Speaker" to Icons.Rounded.Speaker,
                                "Wired" to Icons.Rounded.Headphones,
                                "Bluetooth" to Icons.Rounded.BluetoothAudio
                            ).forEach { (profile, icon) ->
                                val selected = profile == dsp.outputProfile
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (selected) config.activeAccent else Color.White.copy(alpha = 0.08f))
                                        .clickable { onSelectOutputProfile(profile) }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            icon,
                                            null,
                                            tint = if (selected) Color(0xFF0B0D12) else LumaTextPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            profile,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) Color(0xFF0B0D12) else LumaTextPrimary
                                        )
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Mono downmix",
                                style = MaterialTheme.typography.bodyMedium,
                                color = LumaTextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = dsp.monoDownmix,
                                onCheckedChange = { onToggleMono() },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color(0xFF0B0D12),
                                    checkedTrackColor = config.activeAccent
                                )
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun DspSliderCard(
    label: String,
    valueText: String,
    value: Float,
    onValueChange: (Float) -> Unit
) {
    val config = LocalGlassLabConfig.current
    MatteGlassSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(config.resolveCornerDp(14.dp, 20.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = LumaTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelLarge,
                    color = LumaTextSecondary
                )
            }
            MatteSlider(value = value, onValueChange = onValueChange)
        }
    }
}
