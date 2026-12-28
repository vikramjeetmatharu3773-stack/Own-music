# Luma Music — Master Prompts for Gemini

Use these prompts in **Gemini CLI**, **Android Studio (Gemini Agent Mode)**, or **Google AI Studio** after placing all files from this kit in your project root folder.

---

## Option A: One-Shot Kickoff Prompt (For Gemini CLI / Android Studio Agent)

```text
You are building "Luma", a classic, clean, professional, 100% offline Android local music player in Kotlin and Jetpack Compose with a refined Matte Liquid Glass UI, flagship opening/closing animations, and 6 customizable Music Bar scrubber designs.

Read GEMINI.md, 02_COMPLETE_FEATURE_SPEC.md, 03_DESIGN_SYSTEM_AND_TOKENS.json, 04_ANDROID_ARCHITECTURE_AND_PROJECT_STRUCTURE.md, 05_MATTE_LIQUID_GLASS_AND_MOTION.kt, 06_AUDIO_ENGINE_AND_DSP_SPEC.kt, and 07_THEME_PRESETS_DEFAULT.json in this workspace, plus the attached redesigned UI mockup image (00_LUMA_UI_MOCKUP.png).

Follow the classic understated visual style strictly: matte frosted glass surfaces, clean classic corners (NOT shiny water bubbles), and minimal monochrome/restrained-accent sliders and Equalizer bars (NOT loud rainbow neon lines). Execute Phases 1 to 8 from 01_MASTER_PROMPT_FOR_GEMINI.md without skipping any feature, and verify `./gradlew :app:assembleDebug` after every phase.
```

---

## Option B: Phased Build Prompts (Recommended)

### Phase 1 — Project Scaffold, Matte Liquid Glass & Motion System
```text
Execute Phase 1 of Luma Music:
1. Set up the Android project (`com.luma.music`, Min SDK 26, Target SDK 35) with Kotlin 2.0+, Jetpack Compose, Material 3, Hilt, Room, DataStore, Media3 ExoPlayer, Coil 3, and AndroidX Palette per `04_ANDROID_ARCHITECTURE_AND_PROJECT_STRUCTURE.md`.
2. Load design tokens from `03_DESIGN_SYSTEM_AND_TOKENS.json` and bundle `07_THEME_PRESETS_DEFAULT.json` in `app/src/main/assets/theme_presets.json`.
3. Implement the Matte Liquid Glass surface, refined button press/expand mechanics, flagship opening/closing screen transitions (with Predictive Back), and all 6 selectable Music Bar designs from `05_MATTE_LIQUID_GLASS_AND_MOTION.kt`.
4. Verify `./gradlew :app:assembleDebug` passes.
```

### Phase 2 — Local Library Scanner, Room Database & Folder Engine
```text
Execute Phase 2 of Luma Music:
1. Implement `MediaStore` + custom folder scanner supporting FLAC, ALAC, WAV, DSD/DSF, OPUS, OGG, M4A, MP3, WMA, APE, plus metadata extraction (sample rate, bit depth, bitrate, codec, embedded lyrics, ReplayGain).
2. Build Room entities & DAOs for Tracks, Albums, Artists, Folders, Playlists, PlayHistory, Waveforms, and FolderRules.
3. Implement folder whitelist/blacklist, subfolder toggle, ignore-short-clips filter (<30s default, customizable), `.nomedia` override, and duplicate track detector.
4. Implement runtime permissions (`READ_MEDIA_AUDIO`, `POST_NOTIFICATIONS`) with a clean matte-glass onboarding card.
5. Verify `./gradlew :app:assembleDebug` passes.
```

### Phase 3 — Media3 Playback Service, Audio Engine & Classic Pro DSP Studio
```text
Execute Phase 3 of Luma Music:
1. Implement `LumaPlaybackService` (`MediaLibraryService`) and `AudioEffectsController` based on `06_AUDIO_ENGINE_AND_DSP_SPEC.kt`.
2. Support gapless playback, smooth crossfade (0–12s), ReplayGain (Track/Album + preamp), playback speed (0.25x–3.0x), pitch shift, silence skipping, L/R channel balance, and Bluetooth auto-pause/resume.
3. Implement Pro DSP Studio: switchable 5-band & 10-band Graphic EQ, Parametric EQ mode, Bass Boost, 3D Surround, Loudness Enhancer, Reverb, AutoEQ import, custom preset save/import/export, and per-output device EQ auto-switching.
4. Implement Smart Sleep Timer (minutes, end-of-track, shake-to-extend, smooth 10s volume fade-out).
5. Verify `./gradlew :app:assembleDebug` passes.
```

### Phase 4 — Home, Library, Folders & Album Screens + Fluid Transitions
```text
Execute Phase 4 of Luma Music matching `00_LUMA_UI_MOCKUP.png`:
1. Home Screen: Subtle "Luma" wordmark, time-of-day greeting, clean matte search button, classic filter chips (For you, Chill, Punjabi, Focus), featured mix card, "Jump back in" carousel, and "Recently added" list.
2. Library Screen: Song count header, clean matte segment tabs (Albums, Artists, Playlists, Genres, Smart Lists), 2/3/4-column grid toggle, sort/filter, and multi-select batch actions.
3. Folders Screen: Breadcrumb path (`Internal storage > Music`), clean action buttons (`Play folder`, `Subfolders on/off`, `Add folder`), and folder rows with track count & total duration.
4. Album / Artist / Playlist Detail Screens: Restrained ambient header, classic Play & Shuffle buttons, tracklist with codec badges, swipe-to-queue, and drag-to-reorder.
5. Floating Matte Glass Bottom Nav + Morphing Mini-Player with seamless `SharedTransitionLayout` open/close morph into Now Playing.
6. Verify `./gradlew :app:assembleDebug` passes.
```

### Phase 5 — Flagship Now Playing, 6 Music Bar Designs & Synced Lyrics
```text
Execute Phase 5 of Luma Music:
1. Now Playing Screen: Calm dark ambient tint, 5 switchable layout styles (Classic Clean, Full-Bleed Blur, Spinning Vinyl, Minimalist Card, Compact Studio), clean matte Play/Pause & transport controls, Hi-Res codec pill (`FLAC • 44.1 kHz`), and interactive swipe-down-to-close animation.
2. Integrate all 6 customizable Music Bar scrubber designs (`Classic Line`, `Waveform`, `Squiggly Wave`, `Frosted Capsule`, `Studio Ticks`, `Slim Glow`) with instant switching via long-press on the scrubber or in Glass Lab.
3. Clean matte bottom quick-action bar (`Lyrics`, `Queue`, `Sleep`, `Sound`, `Speed/AB-Loop`) with smooth inline expansion for quick controls.
4. Synced Lyrics Screen: Embedded & external `.lrc` (line & karaoke word-by-word), smooth spring auto-scroll, crisp highlighted active line, tap-to-seek, timing offset (`-5.0s` to `+5.0s`), and built-in Lyrics Editor.
5. Verify `./gradlew :app:assembleDebug` passes.
```

### Phase 6 — Glass Lab (Matte Customizer + Music Bar Picker) & Classic Equalizer
```text
Execute Phase 6 of Luma Music:
1. Glass Lab Screen: Clean matte live preview card, interactive **Music Bar Style** selector (all 6 scrubber designs with live animation preview), matte sliders for `Blur`, `Frost`, `Tint`, `Corner Radius`, `Ambient Glow`, and `Animation Speed`, plus AMOLED True Black toggle, Accent Color picker, Font Pairing selector, and Bottom Nav Tab editor.
2. Preset manager: Load the 5 classic matte presets from `theme_presets.json`, save custom presets, reset to defaults, and export/import `.luma-theme.json`.
3. Equalizer Screen: Classic professional layout with clean white/restrained-accent vertical sliders (5-band / 10-band toggle), master On/Off switch, preset pills, Bass Boost, Surround, Loudness, Balance, and Per-Device Profile binding.
4. Verify `./gradlew :app:assembleDebug` passes.
```

### Phase 7 — Tag Editor, Widgets, Driving Mode, Stats & Backup/Restore
```text
Execute Phase 7 of Luma Music:
1. Built-in Tag & Cover Art Editor, M3U/M3U8/PLS playlist import/export, and local JSON/ZIP Backup & Restore.
2. Glance Home Screen Widgets (Compact Matte, Waveform, Synced Lyrics, Vinyl), Quick Settings Tile, Driving Mode, Android Auto browse tree, and 100% offline Listening Stats.
3. Verify `./gradlew :app:assembleDebug` passes.
```

### Phase 8 — Polish, 120Hz Optimization & QA Verification
```text
Execute Phase 8 of Luma Music:
Run every check in `08_CHECKLIST_AND_QA_TESTS.md`, verify all opening/closing animations at 120Hz, confirm zero visual clutter or neon artifacts, and run `./gradlew :app:assembleDebug` and `./gradlew testDebugUnitTest`.
```
