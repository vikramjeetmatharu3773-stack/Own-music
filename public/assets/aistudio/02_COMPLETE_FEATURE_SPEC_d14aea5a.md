# Luma Music — Complete Feature & Customization Specification

**App Name:** Luma  
**Tagline:** *Matte Liquid Glass Local Music Player*  
**Design Philosophy:** Clean, classic, professional mobile UI with understated **matte frosted liquid glass**, silky flagship opening/closing animations, 6 selectable music scrubber bar designs, and audiophile-grade offline playback.

---

## 1. Matte Liquid Glass UI & Classic Pro Aesthetics
- **Matte Frosted Glass (`MatteGlassSurface`)**:
  - Soft diffused backdrop blur (Android 13+ `RenderEffect` / AGSL soft frost; clean adaptive translucent fallback on Android 8–12) with a subtle `0.8.dp–1.dp` matte-white hairline border and zero shiny water-bubble gloss.
  - Classic, familiar corner radii (`14.dp–20.dp` cards, `12.dp–16.dp` buttons, clean pills for compact tabs/chips) — never bloated or cartoonish.
- **Restrained Professional Color Palette**:
  - Calm deep slate/charcoal base (`#0B0D12`) or AMOLED True Black (`#000000`) with a subtle, low-saturation ambient tint from the active album art.
  - Clean monochrome white/silver active sliders, Equalizer bands, and icons—with an optional single understated accent color—never loud rainbow or neon gradients.
- **Responsive Expandable Controls**:
  - Subtle tactile press compression (`scale = 0.97f`) + crisp haptic feedback.
  - Inline expandable matte panels (Now Playing action bar, Folder toolbar, Queue controls) expand smoothly with refined, critically damped spring physics (`DampingRatio = 0.80f`).

---

## 2. Flagship Opening, Closing & Navigation Animations
- **App Launch Transition**: Smooth icon-to-content reveal with subtle `0.97f -> 1.0f` settle and staggered fade of Home sections (under 320ms, zero stutter).
- **Mini-Player ↔ Now Playing Shared-Element Morph**:
  - Tapping or swiping up on the Mini-Player seamlessly morphs the album art, track title, and play/pause button into the full Now Playing screen using Compose `SharedTransitionLayout`.
  - Dragging down anywhere on Now Playing interactively tracks the finger with dynamic background blur fade-out and closes smoothly back into the Mini-Player with velocity-aware spring physics.
- **Screen Open / Close & Predictive Back**:
  - Opening Album, Folder, Equalizer, Lyrics, or Settings screens uses a depth-layered fade + subtle scale (`0.96f -> 1.0f` enter, `1.0f -> 0.96f` exit) with full Android 14/15/16 **Predictive Back** swipe preview.
- **Modal Sheets & Dialogs**:
  - Frosted matte scrim fade + smooth vertical spring rise/dismissal (`300ms` enter, `240ms` exit).
- **Animation Speed & Reduced Motion Control**:
  - Adjustable animation pacing (`0.5x`, `1.0x`, `1.5x`, or `Reduced Motion`) inside Glass Lab.

---

## 3. Customizable Music Bar (Playback Scrubber) Designs
Switchable anytime from **Glass Lab → Music Bar Style** or by **long-pressing the progress bar** on Now Playing:
1. **Classic Clean Line (`CLASSIC_LINE`)**: Sleek `3.dp` minimal linear track with a crisp matte circular thumb (expands gently while scrubbing).
2. **Waveform Bars (`WAVEFORM`)**: Clean audio-amplitude vertical bars computed from the local track, rendered in crisp white (played) and muted frosted gray (unplayed).
3. **Squiggly Wave (`SQUIGGLY`)**: Smooth animated sine-wave progress line (Android 13–16 Media3 style) that gently ripples while playing and flattens smoothly into a straight line when paused.
4. **Frosted Capsule (`CAPSULE`)**: Minimalist `10.dp` rounded matte glass bar with smooth fill and no protruding thumb.
5. **Studio Ticks (`STUDIO_TICKS`)**: Precision evenly spaced vertical tick marks with a clean thin playhead indicator.
6. **Slim Glow (`SLIM_GLOW`)**: Ultra-thin `2.dp` classic line with a subtle soft-lit accent tip.

---

## 4. Glass Lab (Live Appearance & Layout Customizer)
- **Live Preview Card**: Subtle matte preview reflecting changes in real time.
- **Music Bar Style Picker**: Interactive horizontal selector for all 6 scrubber designs.
- **Matte Glass Optics Sliders** (clean classic white sliders):
  - `Blur` (0–100%), `Frost` (0–100% matte diffusion), `Tint` (0–100% dark glass opacity), `Corner Radius` (Sharp `8.dp` to Classic Soft `24.dp`), `Ambient Glow` (0–100% background album tint intensity), `Animation Speed`.
- **Theme & Layout Controls**:
  - Adaptive Dark Matte, AMOLED True Black (`#000000`), Frosted Light, Material You, or Single Custom Accent.
  - **5 Now Playing Layouts**: Classic Clean (default), Full-Bleed Blur, Spinning Vinyl, Minimalist Card, Compact Studio.
  - **Bottom Nav Editor**: Show/hide/reorder tabs (`Home`, `Songs`, `Folders`, `Library`, `Playlists`, `Search`), floating matte dock vs. classic docked bar.
  - **Grid & Typography**: 2/3/4 columns, compact/comfortable rows, codec badge toggle, font family switcher (Plus Jakarta Sans, Inter, Outfit) with full Gurmukhi (Punjabi) & Devanagari (Hindi) support.
  - **Presets**: 5 built-in classic matte presets + unlimited custom saves + `.luma-theme.json` import/export.

---

## 5. Audiophile Local Playback Engine (Media3 ExoPlayer)
- **Universal Local Formats**: FLAC, ALAC, WAV, AIFF, DSD/DSF, OPUS, OGG, AAC/M4A, MP3, WMA, APE, MKA.
- **Hi-Res Audio Info Pill**: Displays live codec, sample rate, bit depth, and bitrate (e.g., `FLAC • 44.1 kHz • 16-bit`).
- **Gapless Playback & Smart Crossfade**: True gapless transitions + configurable 0–12s equal-power crossfade (auto-disables for consecutive album tracks).
- **ReplayGain, Tempo & Study Controls**: Track/Album ReplayGain + preamp, speed (`0.25x–3.0x`), independent pitch shift, A-B Loop, Skip Silence, and auto-resume position for long lectures/mixes (>15 min).
- **Hardware & Bluetooth**: Auto-pause on headset/BT disconnect, optional auto-play on connect, full AVRCP metadata, optional volume-key long-press track skip.

---

## 6. Classic Pro Sound Studio & Equalizer
- **Clean Studio Layout**: Crisp white/single-accent vertical sliders with numeric dB readouts (`-15 dB` to `+15 dB`), zero loud rainbow clutter.
- **Switchable Modes**: 5-Band Quick EQ, 10-Band Precision Graphic EQ, Parametric EQ, and AutoEQ headphone profile import.
- **DSP Enhancers**: Bass Boost, 3D Surround/Virtualizer, Loudness Enhancer, L/R Stereo Balance, Mono Downmix, Reverb presets.
- **Presets & Per-Device Auto-Switch**: Built-in (`Custom`, `Bass`, `Vocal`, `Flat`, `Punjabi Beats`, `Late Night`, `Acoustic`, `Lecture Clarity`), custom save/import/export, and automatic profile switching per output device (Speaker / Wired / Bluetooth).

---

## 7. Synced Lyrics, Smart Library, Folders & Utilities
- **Synced Lyrics**: Embedded & external `.lrc` (line-by-line & karaoke word-by-word), smooth spring auto-scroll, crisp highlighted active line, tap-to-seek, per-song timing offset (`-5.0s` to `+5.0s`), and built-in Lyrics Editor.
- **Folder Browser**: Breadcrumb path (`Internal storage > Music`), `Play folder`, `Subfolders on/off`, `Add folder`, whitelist/blacklist, `.nomedia` override, ignore short clips (<30s customizable), and duplicate finder.
- **Library & Tag Editor**: Albums, Artists, Playlists, Genres, Smart Playlists, M3U/M3U8/PLS import/export, multi-select batch actions, and full ID3/FLAC/MP4 **Tag & Cover Art Editor**.
- **Utilities & System Integration**: Smart Sleep Timer (with 10s smooth fade-out & shake-to-extend), persistent drag-to-reorder Queue, Driving Mode, 4 Jetpack Glance Home Screen Widgets, Quick Settings Tile, Android Auto, 100% offline Listening Stats, and local ZIP/JSON Backup & Restore.
