package com.example.core.designsystem

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LumaAccentWhite
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaSansFamily
import org.json.JSONObject

enum class MusicBarStyle(val displayName: String) {
    CLASSIC_LINE("Line"),
    WAVEFORM("Wave"),
    SQUIGGLY("Squiggly"),
    CAPSULE("Capsule"),
    STUDIO_TICKS("Ticks"),
    SLIM_GLOW("Slim Glow")
}

enum class NowPlayingLayout(val displayName: String) {
    CLASSIC_CLEAN("Classic"),
    FULL_BLEED("Full Bleed"),
    SPINNING_VINYL("Vinyl"),
    MINIMALIST_CARD("Minimal"),
    COMPACT_STUDIO("Studio")
}

enum class LumaFontPairing(val displayName: String, val family: FontFamily) {
    PLUS_JAKARTA("Jakarta", PlusJakartaSansFamily),
    INTER("Inter", InterFontFamily),
    OUTFIT("Outfit", OutfitFontFamily)
}

@Immutable
data class GlassLabConfig(
    val musicBarStyle: MusicBarStyle = MusicBarStyle.WAVEFORM,
    val nowPlayingLayout: NowPlayingLayout = NowPlayingLayout.CLASSIC_CLEAN,
    val fontPairing: LumaFontPairing = LumaFontPairing.PLUS_JAKARTA,
    val blurPercent: Float = 0.55f,
    val frostPercent: Float = 0.40f,
    val tintPercent: Float = 0.22f,
    val cornerRadiusPercent: Float = 0.65f,
    val ambientGlowPercent: Float = 0.35f,
    val animationSpeed: Float = 1.0f,
    val amoledTrueBlack: Boolean = false,
    val showCodecBadges: Boolean = true,
    val floatingBottomDock: Boolean = true,
    val activeAccentHex: String = "#F4F6FA",
    val activePresetId: String = "classic_matte_slate"
) {
    val activeAccent: Color
        get() = parseHexColor(activeAccentHex) ?: LumaAccentWhite

    fun resolveCornerDp(minDp: Dp = 8.dp, maxDp: Dp = 22.dp): Dp =
        minDp + (maxDp - minDp) * cornerRadiusPercent.coerceIn(0f, 1f)

    fun toJsonString(presetName: String = "Custom"): String {
        val obj = JSONObject()
        obj.put("schemaVersion", 2)
        obj.put("name", presetName)
        obj.put("musicBarStyle", musicBarStyle.name)
        obj.put("nowPlayingLayout", nowPlayingLayout.name)
        obj.put("fontPairing", fontPairing.name)
        obj.put("blurPercent", (blurPercent * 100).toInt())
        obj.put("frostPercent", (frostPercent * 100).toInt())
        obj.put("tintPercent", (tintPercent * 100).toInt())
        obj.put("cornerRadiusPercent", (cornerRadiusPercent * 100).toInt())
        obj.put("ambientGlowPercent", (ambientGlowPercent * 100).toInt())
        obj.put("animationSpeed", animationSpeed.toDouble())
        obj.put("amoledTrueBlack", amoledTrueBlack)
        obj.put("showCodecBadges", showCodecBadges)
        obj.put("floatingBottomDock", floatingBottomDock)
        obj.put("accentHex", activeAccentHex)
        return obj.toString(2)
    }
}

@Immutable
data class GlassThemePreset(
    val id: String,
    val name: String,
    val description: String,
    val config: GlassLabConfig,
    val isCustom: Boolean = false
)

val LocalGlassLabConfig = compositionLocalOf { GlassLabConfig() }

fun parseHexColor(hex: String): Color? = runCatching {
    Color(android.graphics.Color.parseColor(hex))
}.getOrNull()

fun colorToHex(color: Color): String {
    val r = (color.red * 255).toInt().coerceIn(0, 255)
    val g = (color.green * 255).toInt().coerceIn(0, 255)
    val b = (color.blue * 255).toInt().coerceIn(0, 255)
    return String.format("#%02X%02X%02X", r, g, b)
}

fun loadBundledPresets(context: Context): List<GlassThemePreset> = runCatching {
    val json = context.assets.open("theme_presets.json").bufferedReader().use { it.readText() }
    val root = JSONObject(json)
    val arr = root.getJSONArray("presets")
    buildList {
        for (i in 0 until arr.length()) {
            val item = arr.getJSONObject(i)
            val id = item.getString("id")
            val barStyle = runCatching {
                MusicBarStyle.valueOf(item.optString("musicBarStyle", "WAVEFORM"))
            }.getOrDefault(MusicBarStyle.WAVEFORM)
            add(
                GlassThemePreset(
                    id = id,
                    name = item.getString("name"),
                    description = item.optString("description", ""),
                    config = GlassLabConfig(
                        musicBarStyle = barStyle,
                        blurPercent = (item.optInt("blurPercent", 55) / 100f).coerceIn(0f, 1f),
                        frostPercent = (item.optInt("frostPercent", 45) / 100f).coerceIn(0f, 1f),
                        tintPercent = (item.optInt("tintPercent", 22) / 100f).coerceIn(0f, 1f),
                        cornerRadiusPercent = (item.optInt("cornerRadiusPercent", 55) / 100f).coerceIn(0f, 1f),
                        ambientGlowPercent = (item.optInt("ambientGlowPercent", 35) / 100f).coerceIn(0f, 1f),
                        animationSpeed = item.optDouble("animationSpeed", 1.0).toFloat().coerceIn(0.5f, 1.5f),
                        amoledTrueBlack = item.optBoolean("amoledTrueBlack", false),
                        activeAccentHex = item.optString("accentHex", "#F4F6FA"),
                        activePresetId = id
                    )
                )
            )
        }
    }
}.getOrElse {
    listOf(
        GlassThemePreset(
            id = "classic_matte_slate",
            name = "Classic Matte Slate",
            description = "Balanced dark frosted liquid glass with clean white controls.",
            config = GlassLabConfig()
        )
    )
}
