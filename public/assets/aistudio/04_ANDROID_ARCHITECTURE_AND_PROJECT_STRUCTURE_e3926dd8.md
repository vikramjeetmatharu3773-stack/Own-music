# Luma Music — Android Architecture & Project Structure

## 1. Tech Stack & Gradle Versions (`gradle/libs.versions.toml`)
- **AGP:** 8.7+ | **Kotlin:** 2.0.21+ | **KSP:** 2.0.21-1.0.27+
- **Compile SDK:** 35 | **Target SDK:** 35 | **Min SDK:** 26
- **UI:** Jetpack Compose BOM (`2025.01.00`+), Material 3, Compose Animation (`SharedTransitionLayout`), Jetpack Glance (`glance-appwidget`)
- **Audio:** AndroidX Media3 (`1.5.0`+): `media3-exoplayer`, `media3-session`, `media3-ui`, `media3-common`
- **Data:** Room (`2.6.1`+ with KSP), DataStore Preferences (`1.1.1`+), Kotlinx Serialization JSON (`1.7.3`+)
- **DI & Async:** Hilt (`2.52`+), Kotlin Coroutines & Flow (`1.9.0`+)
- **Media & Tagging:** Coil 3 (`coil-compose`), AndroidX Palette (`palette-ktx`), JAudioTagger

---

## 2. Clean Architecture Package Structure (`com.luma.music`)

```text
app/src/main/java/com/luma/music/
├── LumaApplication.kt                  # @HiltAndroidApp + Notification channels
├── MainActivity.kt                     # Edge-to-edge Compose host + SharedTransitionLayout + Predictive Back
├── core/
│   ├── designsystem/
│   │   ├── theme/
│   │   │   ├── LumaTheme.kt            # Restrained matte dark/AMOLED theme + GlassLab state provider
│   │   │   ├── GlassLabConfig.kt       # Immutable matte glass, music bar style & motion config
│   │   │   └── AmbientTintBackground.kt# Calm, low-saturation ambient tint from album art
│   │   └── components/
│   │       ├── MatteGlassSurface.kt    # Matte frosted liquid-glass surface (API 33+ blur + fallback)
│   │       ├── MatteReactiveButton.kt  # Classic subtle press/expand matte glass button
│   │       ├── LumaTransitions.kt      # Flagship app launch, screen open/close, & morph transitions
│   │       ├── LumaMusicBar.kt         # 6 customizable Music Bar scrubber designs
│   │       ├── MatteSlider.kt          # Clean classic white/muted slider for EQ & Glass Lab
│   │       └── FloatingMatteDock.kt    # Classic floating bottom nav + morphing mini-player
│   ├── audio/
│   │   ├── LumaPlaybackService.kt      # Media3 MediaLibraryService (Notification + Android Auto)
│   │   ├── PlaybackController.kt       # Coroutine StateFlow bridge to MediaController
│   │   ├── AudioEffectsController.kt   # 5/10-band EQ, Bass, Surround, Loudness, Per-Device Auto-Switch
│   │   ├── CrossfadeEngine.kt          # Equal-power crossfade controller
│   │   ├── SleepTimerManager.kt        # Countdown + end-of-track + 10s smooth fade-out
│   │   └── WaveformExtractor.kt        # Background PCM amplitude extractor cached in Room
│   ├── lyrics/
│   │   ├── LrcParser.kt                # Standard & Enhanced word-by-word karaoke .lrc parser
│   │   └── LyricsRepository.kt         # Embedded tags + sidecar .lrc + user edits + offset
│   ├── scanner/
│   │   ├── LocalMediaScanner.kt        # MediaStore + folder whitelist/blacklist + duration filter
│   │   ├── AudioTagEditor.kt           # Read/write ID3/FLAC/MP4 metadata & cover art
│   │   └── PlaylistFileCodec.kt        # M3U / M3U8 / PLS import & export
│   └── backup/
│       └── LumaBackupManager.kt        # Local ZIP/JSON export & restore (playlists, themes, EQ, stats)
├── data/
│   ├── local/
│   │   ├── LumaDatabase.kt             # Room DB (Tracks, Playlists, FolderRules, PlayStats, Waveforms)
│   │   ├── dao/                        # TrackDao, PlaylistDao, StatsDao, FolderRuleDao
│   │   └── datastore/                  # GlassLabDataStore, AudioSettingsDataStore, EqPresetDataStore
│   └── repository/                     # MusicRepository, ThemeRepository, EqualizerRepository
├── feature/
│   ├── home/                           # HomeScreen, HomeViewModel (Luma header, Greeting, Chips, Mixes)
│   ├── nowplaying/                     # NowPlayingScreen, 5 Layouts, 6 Music Bar Styles, QueueSheet
│   ├── lyrics/                         # SyncedLyricsScreen, LyricsEditorDialog, TimingOffsetPill
│   ├── library/                        # LibraryScreen (Albums, Artists, Playlists, Genres, Smart Lists)
│   ├── detail/                         # AlbumDetailScreen, ArtistDetailScreen, PlaylistDetailScreen
│   ├── folders/                        # FoldersScreen (Breadcrumbs, Subfolders toggle, Play folder)
│   ├── equalizer/                      # EqualizerScreen (Classic clean 5/10-band, Parametric, AutoEQ)
│   ├── glasslab/                       # GlassLabScreen (Live Preview, Music Bar Picker, Matte Sliders)
│   ├── tageditor/                      # TagEditorScreen (Metadata + Artwork Picker)
│   ├── driving/                        # DrivingModeScreen (Large high-contrast classic matte controls)
│   ├── stats/                          # ListeningStatsScreen (Offline local insights)
│   └── settings/                       # SettingsScreen (Scanner, Audio, Backup/Restore, About)
└── widget/
    ├── LumaCompactWidget.kt            # Glance 4x1 compact matte glass widget
    ├── LumaWaveformWidget.kt           # Glance 4x2 waveform matte widget
    ├── LumaLyricsWidget.kt             # Glance 4x2 synced lyrics widget
    └── LumaQuickTileService.kt         # Android Quick Settings Tile
```

---

## 3. Required `AndroidManifest.xml` Permissions
- `android.permission.READ_MEDIA_AUDIO` (Android 13+ / API 33+)
- `android.permission.READ_EXTERNAL_STORAGE` (`maxSdkVersion="32"`)
- `android.permission.FOREGROUND_SERVICE`
- `android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK`
- `android.permission.POST_NOTIFICATIONS` (Android 13+)
- `android.permission.WAKE_LOCK`
- `android.permission.BLUETOOTH_CONNECT` (optional, for per-device Bluetooth EQ auto-switching)
