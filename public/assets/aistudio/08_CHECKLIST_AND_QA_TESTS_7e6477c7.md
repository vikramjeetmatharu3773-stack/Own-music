# Luma Music — QA & Acceptance Verification Checklist

Run through every check before marking the build complete:

## 1. Visual & Matte Liquid Glass Checks
- [ ] All 8 core screens (Home, Now Playing, Synced Lyrics, Album Detail, Library, Folders, Equalizer, Glass Lab) render cleanly edge-to-edge with zero overlap.
- [ ] UI uses refined **matte frosted liquid glass** with classic corners—zero shiny 3D water-bubble buttons and zero loud rainbow/neon lines on Equalizer or Settings sliders.
- [ ] All 6 Music Bar designs (`Line`, `Wave`, `Squiggly`, `Capsule`, `Ticks`, `Slim Glow`) switch instantaneously in Glass Lab and via long-press on Now Playing; `Squiggly` animates smoothly while playing and flattens when paused.
- [ ] Opening & closing animations (App Launch, Mini-Player ↔ Now Playing shared-element morph, interactive swipe-down dismiss, Predictive Back) run at 120Hz with zero stutter.
- [ ] AMOLED True Black mode renders `#000000` background with `>= 4.5:1` text contrast.
- [ ] Gurmukhi (Punjabi) and Devanagari (Hindi) song titles, folders, and `.lrc` lyrics render cleanly.

## 2. Audio & DSP Engine Checks
- [ ] FLAC (16/24-bit), MP3, M4A, WAV, OPUS, and OGG play gaplessly without stutters.
- [ ] Hi-Res telemetry pill accurately shows codec + sample rate (e.g., `FLAC • 44.1 kHz`).
- [ ] Equalizer Master Toggle, 5/10-band sliders, Bass Boost, Surround, and Loudness modify live audio cleanly without clicks or pops.
- [ ] Per-device EQ auto-switches on Bluetooth / wired headset changes, and playback auto-pauses on disconnect.
- [ ] Sleep Timer fades out volume smoothly over the final 10 seconds before pausing.

## 3. Library, Folders, Lyrics & Reliability Checks
- [ ] Folder Browser respects `Subfolders on/off`, `Play folder`, and folder whitelist/blacklist rules.
- [ ] Synced `.lrc` lyrics auto-scroll smoothly, tap-to-seek works, and per-song timing offset persists.
- [ ] Tag Editor updates local metadata and reflects immediately in the library.
- [ ] Backup & Restore exports a valid local `.zip`/`.json` and restores playlists, EQ presets, and Glass Lab themes cleanly.
- [ ] Background playback survives screen-off and app swipe-away on OxygenOS / ColorOS.
- [ ] `./gradlew :app:assembleDebug` and `./gradlew testDebugUnitTest` pass with zero errors.
