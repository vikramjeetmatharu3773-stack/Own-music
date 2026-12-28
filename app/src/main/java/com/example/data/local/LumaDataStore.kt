package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.designsystem.GlassLabConfig
import com.example.core.designsystem.GlassThemePreset
import com.example.core.designsystem.LumaFontPairing
import com.example.core.designsystem.MusicBarStyle
import com.example.core.designsystem.NowPlayingLayout
import com.example.data.model.DspSettings
import com.example.data.model.PlaybackSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.lumaDataStore by preferencesDataStore(name = "luma_preferences")

class LumaDataStore(private val context: Context) {

    private object Keys {
        val MUSIC_BAR_STYLE = stringPreferencesKey("music_bar_style")
        val NOW_PLAYING_LAYOUT = stringPreferencesKey("now_playing_layout")
        val FONT_PAIRING = stringPreferencesKey("font_pairing")
        val BLUR_PERCENT = floatPreferencesKey("blur_percent")
        val FROST_PERCENT = floatPreferencesKey("frost_percent")
        val TINT_PERCENT = floatPreferencesKey("tint_percent")
        val CORNER_RADIUS = floatPreferencesKey("corner_radius")
        val AMBIENT_GLOW = floatPreferencesKey("ambient_glow")
        val ANIM_SPEED = floatPreferencesKey("anim_speed")
        val AMOLED = booleanPreferencesKey("amoled_true_black")
        val SHOW_CODEC = booleanPreferencesKey("show_codec_badges")
        val FLOATING_DOCK = booleanPreferencesKey("floating_bottom_dock")
        val ACCENT_HEX = stringPreferencesKey("accent_hex")
        val PRESET_ID = stringPreferencesKey("active_preset_id")
        val CUSTOM_PRESETS_JSON = stringPreferencesKey("custom_presets_json")

        val DSP_ENABLED = booleanPreferencesKey("dsp_enabled")
        val DSP_PRESET = stringPreferencesKey("dsp_preset")
        val DSP_TEN_BAND = booleanPreferencesKey("dsp_ten_band")
        val DSP_BANDS_5 = stringPreferencesKey("dsp_bands_5")
        val DSP_BANDS_10 = stringPreferencesKey("dsp_bands_10")
        val DSP_BASS = intPreferencesKey("dsp_bass")
        val DSP_SURROUND = intPreferencesKey("dsp_surround")
        val DSP_LOUDNESS = intPreferencesKey("dsp_loudness")
        val DSP_BALANCE = floatPreferencesKey("dsp_balance")
        val DSP_MONO = booleanPreferencesKey("dsp_mono")
        val DSP_OUTPUT_PROFILE = stringPreferencesKey("dsp_output_profile")

        val GAPLESS = booleanPreferencesKey("gapless")
        val CROSSFADE_SEC = intPreferencesKey("crossfade_sec")
        val REPLAY_GAIN = stringPreferencesKey("replay_gain")
        val SKIP_SILENCE = booleanPreferencesKey("skip_silence")
        val SPEED = floatPreferencesKey("playback_speed")
        val PITCH = floatPreferencesKey("pitch_shift")
        val IGNORE_SHORT_SEC = intPreferencesKey("ignore_short_sec")
        val SUBFOLDERS = booleanPreferencesKey("include_subfolders")
        val AUTO_PAUSE_DC = booleanPreferencesKey("auto_pause_dc")
    }

    val glassConfigFlow: Flow<GlassLabConfig> = context.lumaDataStore.data.map { prefs ->
        GlassLabConfig(
            musicBarStyle = runCatching {
                MusicBarStyle.valueOf(prefs[Keys.MUSIC_BAR_STYLE] ?: MusicBarStyle.WAVEFORM.name)
            }.getOrDefault(MusicBarStyle.WAVEFORM),
            nowPlayingLayout = runCatching {
                NowPlayingLayout.valueOf(prefs[Keys.NOW_PLAYING_LAYOUT] ?: NowPlayingLayout.CLASSIC_CLEAN.name)
            }.getOrDefault(NowPlayingLayout.CLASSIC_CLEAN),
            fontPairing = runCatching {
                LumaFontPairing.valueOf(prefs[Keys.FONT_PAIRING] ?: LumaFontPairing.PLUS_JAKARTA.name)
            }.getOrDefault(LumaFontPairing.PLUS_JAKARTA),
            blurPercent = prefs[Keys.BLUR_PERCENT] ?: 0.55f,
            frostPercent = prefs[Keys.FROST_PERCENT] ?: 0.40f,
            tintPercent = prefs[Keys.TINT_PERCENT] ?: 0.22f,
            cornerRadiusPercent = prefs[Keys.CORNER_RADIUS] ?: 0.65f,
            ambientGlowPercent = prefs[Keys.AMBIENT_GLOW] ?: 0.35f,
            animationSpeed = prefs[Keys.ANIM_SPEED] ?: 1.0f,
            amoledTrueBlack = prefs[Keys.AMOLED] ?: false,
            showCodecBadges = prefs[Keys.SHOW_CODEC] ?: true,
            floatingBottomDock = prefs[Keys.FLOATING_DOCK] ?: true,
            activeAccentHex = prefs[Keys.ACCENT_HEX] ?: "#F4F6FA",
            activePresetId = prefs[Keys.PRESET_ID] ?: "classic_matte_slate"
        )
    }

    val customPresetsFlow: Flow<List<GlassThemePreset>> = context.lumaDataStore.data.map { prefs ->
        val raw = prefs[Keys.CUSTOM_PRESETS_JSON] ?: return@map emptyList()
        runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val id = obj.getString("id")
                    add(
                        GlassThemePreset(
                            id = id,
                            name = obj.getString("name"),
                            description = "Saved custom preset",
                            isCustom = true,
                            config = GlassLabConfig(
                                musicBarStyle = runCatching {
                                    MusicBarStyle.valueOf(obj.optString("musicBarStyle", "WAVEFORM"))
                                }.getOrDefault(MusicBarStyle.WAVEFORM),
                                nowPlayingLayout = runCatching {
                                    NowPlayingLayout.valueOf(obj.optString("nowPlayingLayout", "CLASSIC_CLEAN"))
                                }.getOrDefault(NowPlayingLayout.CLASSIC_CLEAN),
                                fontPairing = runCatching {
                                    LumaFontPairing.valueOf(obj.optString("fontPairing", "PLUS_JAKARTA"))
                                }.getOrDefault(LumaFontPairing.PLUS_JAKARTA),
                                blurPercent = obj.optDouble("blurPercent", 0.55).toFloat(),
                                frostPercent = obj.optDouble("frostPercent", 0.40).toFloat(),
                                tintPercent = obj.optDouble("tintPercent", 0.22).toFloat(),
                                cornerRadiusPercent = obj.optDouble("cornerRadiusPercent", 0.65).toFloat(),
                                ambientGlowPercent = obj.optDouble("ambientGlowPercent", 0.35).toFloat(),
                                animationSpeed = obj.optDouble("animationSpeed", 1.0).toFloat(),
                                amoledTrueBlack = obj.optBoolean("amoledTrueBlack", false),
                                activeAccentHex = obj.optString("accentHex", "#F4F6FA"),
                                activePresetId = id
                            )
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    val dspSettingsFlow: Flow<DspSettings> = context.lumaDataStore.data.map { prefs ->
        val b5 = prefs[Keys.DSP_BANDS_5]?.split(",")?.mapNotNull { it.toFloatOrNull() }
            ?.takeIf { it.size == 5 } ?: listOf(0.45f, 0.25f, -0.08f, 0.12f, 0.36f)
        val b10 = prefs[Keys.DSP_BANDS_10]?.split(",")?.mapNotNull { it.toFloatOrNull() }
            ?.takeIf { it.size == 10 } ?: listOf(0.50f, 0.42f, 0.28f, 0.10f, -0.06f, 0.0f, 0.12f, 0.22f, 0.34f, 0.38f)
        DspSettings(
            enabled = prefs[Keys.DSP_ENABLED] ?: true,
            activePreset = prefs[Keys.DSP_PRESET] ?: "Custom",
            isTenBandMode = prefs[Keys.DSP_TEN_BAND] ?: false,
            bands5 = b5,
            bands10 = b10,
            bassBoostPercent = prefs[Keys.DSP_BASS] ?: 40,
            surroundPercent = prefs[Keys.DSP_SURROUND] ?: 25,
            loudnessPercent = prefs[Keys.DSP_LOUDNESS] ?: 15,
            stereoBalance = prefs[Keys.DSP_BALANCE] ?: 0f,
            monoDownmix = prefs[Keys.DSP_MONO] ?: false,
            outputProfile = prefs[Keys.DSP_OUTPUT_PROFILE] ?: "Speaker"
        )
    }

    val playbackSettingsFlow: Flow<PlaybackSettings> = context.lumaDataStore.data.map { prefs ->
        PlaybackSettings(
            gaplessPlayback = prefs[Keys.GAPLESS] ?: true,
            crossfadeSeconds = prefs[Keys.CROSSFADE_SEC] ?: 4,
            replayGainMode = prefs[Keys.REPLAY_GAIN] ?: "Track",
            skipSilence = prefs[Keys.SKIP_SILENCE] ?: false,
            playbackSpeed = prefs[Keys.SPEED] ?: 1.0f,
            pitchShift = prefs[Keys.PITCH] ?: 1.0f,
            ignoreShortClipsSeconds = prefs[Keys.IGNORE_SHORT_SEC] ?: 30,
            includeSubfolders = prefs[Keys.SUBFOLDERS] ?: true,
            autoPauseDisconnect = prefs[Keys.AUTO_PAUSE_DC] ?: true
        )
    }

    suspend fun saveGlassConfig(config: GlassLabConfig) {
        context.lumaDataStore.edit { prefs ->
            prefs[Keys.MUSIC_BAR_STYLE] = config.musicBarStyle.name
            prefs[Keys.NOW_PLAYING_LAYOUT] = config.nowPlayingLayout.name
            prefs[Keys.FONT_PAIRING] = config.fontPairing.name
            prefs[Keys.BLUR_PERCENT] = config.blurPercent
            prefs[Keys.FROST_PERCENT] = config.frostPercent
            prefs[Keys.TINT_PERCENT] = config.tintPercent
            prefs[Keys.CORNER_RADIUS] = config.cornerRadiusPercent
            prefs[Keys.AMBIENT_GLOW] = config.ambientGlowPercent
            prefs[Keys.ANIM_SPEED] = config.animationSpeed
            prefs[Keys.AMOLED] = config.amoledTrueBlack
            prefs[Keys.SHOW_CODEC] = config.showCodecBadges
            prefs[Keys.FLOATING_DOCK] = config.floatingBottomDock
            prefs[Keys.ACCENT_HEX] = config.activeAccentHex
            prefs[Keys.PRESET_ID] = config.activePresetId
        }
    }

    suspend fun saveCustomPresets(presets: List<GlassThemePreset>) {
        val arr = JSONArray()
        presets.filter { it.isCustom }.forEach { p ->
            val obj = JSONObject()
            obj.put("id", p.id)
            obj.put("name", p.name)
            obj.put("musicBarStyle", p.config.musicBarStyle.name)
            obj.put("nowPlayingLayout", p.config.nowPlayingLayout.name)
            obj.put("fontPairing", p.config.fontPairing.name)
            obj.put("blurPercent", p.config.blurPercent.toDouble())
            obj.put("frostPercent", p.config.frostPercent.toDouble())
            obj.put("tintPercent", p.config.tintPercent.toDouble())
            obj.put("cornerRadiusPercent", p.config.cornerRadiusPercent.toDouble())
            obj.put("ambientGlowPercent", p.config.ambientGlowPercent.toDouble())
            obj.put("animationSpeed", p.config.animationSpeed.toDouble())
            obj.put("amoledTrueBlack", p.config.amoledTrueBlack)
            obj.put("accentHex", p.config.activeAccentHex)
            arr.put(obj)
        }
        context.lumaDataStore.edit { it[Keys.CUSTOM_PRESETS_JSON] = arr.toString() }
    }

    suspend fun saveDspSettings(settings: DspSettings) {
        context.lumaDataStore.edit { prefs ->
            prefs[Keys.DSP_ENABLED] = settings.enabled
            prefs[Keys.DSP_PRESET] = settings.activePreset
            prefs[Keys.DSP_TEN_BAND] = settings.isTenBandMode
            prefs[Keys.DSP_BANDS_5] = settings.bands5.joinToString(",")
            prefs[Keys.DSP_BANDS_10] = settings.bands10.joinToString(",")
            prefs[Keys.DSP_BASS] = settings.bassBoostPercent
            prefs[Keys.DSP_SURROUND] = settings.surroundPercent
            prefs[Keys.DSP_LOUDNESS] = settings.loudnessPercent
            prefs[Keys.DSP_BALANCE] = settings.stereoBalance
            prefs[Keys.DSP_MONO] = settings.monoDownmix
            prefs[Keys.DSP_OUTPUT_PROFILE] = settings.outputProfile
        }
    }

    suspend fun savePlaybackSettings(settings: PlaybackSettings) {
        context.lumaDataStore.edit { prefs ->
            prefs[Keys.GAPLESS] = settings.gaplessPlayback
            prefs[Keys.CROSSFADE_SEC] = settings.crossfadeSeconds
            prefs[Keys.REPLAY_GAIN] = settings.replayGainMode
            prefs[Keys.SKIP_SILENCE] = settings.skipSilence
            prefs[Keys.SPEED] = settings.playbackSpeed
            prefs[Keys.PITCH] = settings.pitchShift
            prefs[Keys.IGNORE_SHORT_SEC] = settings.ignoreShortClipsSeconds
            prefs[Keys.SUBFOLDERS] = settings.includeSubfolders
            prefs[Keys.AUTO_PAUSE_DC] = settings.autoPauseDisconnect
        }
    }
}
