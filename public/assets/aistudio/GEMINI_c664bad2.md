# GEMINI.md — Luma Local Music Player (Android / Jetpack Compose)

> **Purpose:** Master architectural rules, design constraints, and execution instructions for Gemini (Gemini CLI, Android Studio with Gemini, or AI Studio) when building **Luma**, a clean, professional, 100% offline local music player for Android with a refined **Matte Liquid Glass** UI, flagship opening/closing animations, and customizable Music Bar designs.

---

## 1. Project Identity
- **App Name:** Luma (Package: `com.luma.music`)
- **Platform:** Android (Min SDK 26 / Android 8.0, Target & Compile SDK 35 / Android 15+)
- **Primary Language & UI:** Kotlin 2.0+, Jetpack Compose (Material 3 + Custom Matte Liquid Glass & Fluid Motion Engine)
- **Audio Engine:** AndroidX Media3 (`media3-exoplayer`, `media3-session`, `media3-ui`) + Native Android `AudioEffect` DSP (`Equalizer`, `BassBoost`, `LoudnessEnhancer`, `Virtualizer`, `PresetReverb`) + Custom ReplayGain & Crossfade processor
- **Local Persistence:** Room Database (tracks, playlists, play counts, listening stats, folder rules) + Jetpack DataStore (Glass Lab matte settings, Music Bar styles, DSP presets, playback settings)
- **Dependency Injection:** Hilt (`dagger-hilt-android`)
- **Image Loading & Color Extraction:** Coil 3 + AndroidX Palette

---

## 2. Non-Negotiable Engineering & Design Rules
1. **Classic, Clean, Professional UI (No Flashy Neon or Water-Bubble Look):**
   - Use **matte frosted liquid glass** (`MatteGlassSurface`): subtle translucent frosted blur, soft diffused neutral tint, and delicate `0.8.dp–1.dp` matte-white hairline border (`alpha 0.12f–0.18f`).
   - **No** shiny 3D water-bubble domes, **no** loud rainbow/neon gradient lines on Equalizer bars or sliders, and **no** bloated ultra-round corners. Use classic, balanced radii (`14.dp–20.dp` for cards, `12.dp–16.dp` for buttons, subtle pills only for compact filter chips).
   - Keep Equalizer sliders, Glass Lab sliders, and Settings clean and understated (crisp white or restrained single-accent active track on a muted translucent rail).
2. **Flagship Opening, Closing & Navigation Animations:**
   - **App Launch:** Smooth splash-to-home reveal with gentle scale (`0.97f -> 1f`) and staggered fade-in.
   - **Mini-Player ↔ Now Playing:** Seamless `SharedTransitionLayout` shared-element morph of album artwork, title, and controls, paired with silky interactive swipe-down-to-dismiss with velocity-aware spring settle.
   - **Screen Open / Close Transitions:** Depth-layered fade-through + subtle scale (`0.96f <-> 1.0f`) and full Android 14/15/16 **Predictive Back** gesture support.
   - **Expandable Matte Controls:** Subtle, controlled spring expansion (`Spring.DampingRatioNoBouncy` to `0.78f`) when expanding inline action bars or sheets—responsive and fluid, never cartoonishly bouncy.
3. **Customizable Music Bar (Playback Scrubber) Designs:**
   - Users MUST be able to switch the Now Playing scrubber bar between **6 distinct designs** in real time (from Glass Lab or by long-pressing the progress bar):
     1. `CLASSIC_LINE` — Minimal sleek straight line with clean circular thumb.
     2. `WAVEFORM` — Clean monochrome/tinted audio waveform bars.
     3. `SQUIGGLY` — Smooth animated sine-wave line while playing (flattens gently when paused).
     4. `CAPSULE` — Thick minimalist frosted glass progress bar.
     5. `STUDIO_TICKS` — Precision evenly spaced vertical tick marks.
     6. `SLIM_GLOW` — Ultra-thin classic line with a subtle soft-lit active tip.
4. **100% Offline & Local-First:** Zero analytics, zero telemetry, zero mandatory internet permissions.
5. **Zero Placeholders or Stubs:** Every button, slider, tab, and setting must wire to real state and logic.
6. **120Hz Smoothness & Full Indic Script Support:**
   - All `LazyColumn` / `LazyVerticalGrid` items use stable keys and `@Immutable` models; all disk/MediaStore/palette work runs off the Main thread.
   - Full clean rendering for Punjabi (Gurmukhi), Hindi (Devanagari), Urdu, and English in titles, folders, and synced `.lrc` lyrics.
7. **Android 14/15/16 Foreground Service Compliance:** Declare `FOREGROUND_SERVICE_MEDIA_PLAYBACK` and request `READ_MEDIA_AUDIO` / `POST_NOTIFICATIONS` cleanly.

---

## 3. Repository & Reference File Map
Read these files in order before writing code:
1. `01_MASTER_PROMPT_FOR_GEMINI.md` — Phased execution plan (Phases 1–8).
2. `02_COMPLETE_FEATURE_SPEC.md` — Complete specification of all features, animations, music bar styles, and customizations.
3. `03_DESIGN_SYSTEM_AND_TOKENS.json` — Exact matte glass tokens, restrained color palette, typography, radii, and motion curves.
4. `04_ANDROID_ARCHITECTURE_AND_PROJECT_STRUCTURE.md` — Gradle setup, Clean Architecture package tree, and Room schemas.
5. `05_MATTE_LIQUID_GLASS_AND_MOTION.kt` — Core Jetpack Compose Matte Liquid Glass surface, opening/closing transition specs, and all 6 customizable Music Bar scrubber designs.
6. `06_AUDIO_ENGINE_AND_DSP_SPEC.kt` — Media3 `MediaSessionService`, 5/10-band EQ, Bass/Surround/Loudness, Crossfade, and Sleep Timer blueprint.
7. `07_THEME_PRESETS_DEFAULT.json` — 5 classic matte glass theme presets for `app/src/main/assets/theme_presets.json`.
8. `08_CHECKLIST_AND_QA_TESTS.md` — Acceptance criteria and QA verification suite.

---

## 4. Build Verification Protocol
After each phase, run `./gradlew :app:assembleDebug` and verify zero errors before proceeding.
