package com.example.data.sample

import com.example.data.model.Track

/**
 * Curated offline showcase catalog mirroring the Luma UI design language
 * (including Punjabi Gurmukhi & Hindi Devanagari tracks and synced LRC lyrics)
 * so playback, lyrics, waveforms, EQ, and folder browsing work immediately out of the box.
 */
object LumaLibrarySeed {
    private const val NEON_MONSOON_LRC = """
[00:00.00]City lights are breathing slow
[00:06.00]Rain is tapping on the glass
[00:12.00]Every road I used to know
[00:18.50]Turns to silver as I pass
[00:25.00]Stay until the morning comes
[00:31.50]Play it one more time
[00:38.00]Soft static hums across the room
[00:45.00]Chasing midnight through the blue
"""

    private const val BLUE_HOUR_LRC = """
[00:00.00]First light spills across the harbour
[00:08.00]Paper boats drift out of view
[00:16.00]Every echo softens deeper
[00:24.00]In the quiet shade of blue
[00:32.00]Hold the stillness for a second
[00:40.00]Let the slow tide carry through
"""

    private const val PUNJABI_LRC = """
[00:00.00]ਚੰਨ ਦੀ ਚਾਨਣੀ ਰਾਤ ਵਿੱਚ
[00:07.50]ਹਵਾ ਸੁਣਾਵੇ ਤੇਰਾ ਨਾਮ
[00:15.00]ਦਿਲ ਦੇ ਅੰਬਰ ਉੱਤੇ ਤਾਰੇ
[00:22.50]ਲਿਖਦੇ ਜਾਂਦੇ ਪਿਆਰ ਦਾ ਪੈਗਾਮ
[00:30.00]ਠੰਡੀ ਪੌਣ ਦੇ ਹਰ ਝੌਂਕੇ ਨਾਲ
[00:38.00]ਮਿਲਦਾ ਮਨ ਨੂੰ ਮਿੱਠਾ ਆਰਾਮ
"""

    private const val HINDI_LRC = """
[00:00.00]शाम की हल्की धूप ढले
[00:07.00]ख़ामोशी में साज़ बजे
[00:14.00]यादों की इस धीमी धुन पर
[00:21.00]फिर से पुराने ख़्वाब सजे
[00:28.00]रुक जा थोड़ी देर यहीं
[00:35.00]रात अभी है बाकी यहीं
"""

    fun initialTracks(): List<Track> {
        val now = System.currentTimeMillis()
        return listOf(
            Track(
                id = "seed_neon_monsoon",
                title = "Neon Monsoon",
                artist = "Aarav Sen",
                album = "Night Drive",
                albumYear = 2025,
                genre = "Electronic",
                folderName = "Downloads",
                folderPath = "Internal storage > Music > Downloads",
                durationMs = 54_000L,
                artworkKey = "monsoon",
                codec = "FLAC",
                sampleRateHz = 44100,
                bitDepth = 16,
                bitrateKbps = 924,
                isFavorite = true,
                playCount = 18,
                dateAddedMs = now - 10_000L,
                lrcContent = NEON_MONSOON_LRC,
                ambientHex = "#484562",
                secondaryAmbientHex = "#7A5942",
                moodTags = listOf("For you", "Chill", "Focus")
            ),
            Track(
                id = "seed_green_room",
                title = "Green Room",
                artist = "Mira Kaur",
                album = "Afterglow",
                albumYear = 2025,
                genre = "Lo-Fi",
                folderName = "Downloads",
                folderPath = "Internal storage > Music > Downloads",
                durationMs = 48_000L,
                artworkKey = "tidewater",
                codec = "FLAC",
                sampleRateHz = 48000,
                bitDepth = 24,
                bitrateKbps = 1520,
                isFavorite = false,
                playCount = 12,
                dateAddedMs = now - 20_000L,
                lrcContent = BLUE_HOUR_LRC,
                ambientHex = "#255754",
                secondaryAmbientHex = "#1B3438",
                moodTags = listOf("For you", "Chill")
            ),
            Track(
                id = "seed_first_light",
                title = "First Light",
                artist = "The Lanterns",
                album = "Blue Hour",
                albumYear = 2025,
                genre = "Ambient",
                folderName = "Albums",
                folderPath = "Internal storage > Music > Albums",
                durationMs = 52_000L,
                artworkKey = "bluehour",
                codec = "FLAC",
                sampleRateHz = 96000,
                bitDepth = 24,
                bitrateKbps = 2140,
                isFavorite = true,
                playCount = 14,
                dateAddedMs = now - 30_000L,
                lrcContent = BLUE_HOUR_LRC,
                ambientHex = "#2E4E7B",
                secondaryAmbientHex = "#1C2E4C",
                moodTags = listOf("For you", "Focus")
            ),
            Track(
                id = "seed_harbour",
                title = "Harbour",
                artist = "The Lanterns",
                album = "Blue Hour",
                albumYear = 2025,
                genre = "Ambient",
                folderName = "Albums",
                folderPath = "Internal storage > Music > Albums",
                durationMs = 46_000L,
                artworkKey = "bluehour",
                codec = "FLAC",
                sampleRateHz = 96000,
                bitDepth = 24,
                bitrateKbps = 2090,
                isFavorite = false,
                playCount = 9,
                dateAddedMs = now - 40_000L,
                lrcContent = BLUE_HOUR_LRC,
                ambientHex = "#2E4E7B",
                secondaryAmbientHex = "#1C2E4C",
                moodTags = listOf("Chill", "Focus")
            ),
            Track(
                id = "seed_paper_boats",
                title = "Paper Boats",
                artist = "The Lanterns",
                album = "Blue Hour",
                albumYear = 2025,
                genre = "Ambient",
                folderName = "Albums",
                folderPath = "Internal storage > Music > Albums",
                durationMs = 50_000L,
                artworkKey = "bluehour",
                codec = "ALAC",
                sampleRateHz = 48000,
                bitDepth = 24,
                bitrateKbps = 1480,
                isFavorite = false,
                playCount = 7,
                dateAddedMs = now - 50_000L,
                lrcContent = BLUE_HOUR_LRC,
                ambientHex = "#2E4E7B",
                secondaryAmbientHex = "#1C2E4C",
                moodTags = listOf("Focus")
            ),
            Track(
                id = "seed_slow_tide",
                title = "Slow Tide",
                artist = "The Lanterns",
                album = "Blue Hour",
                albumYear = 2025,
                genre = "Ambient",
                folderName = "Albums",
                folderPath = "Internal storage > Music > Albums",
                durationMs = 44_000L,
                artworkKey = "bluehour",
                codec = "FLAC",
                sampleRateHz = 44100,
                bitDepth = 16,
                bitrateKbps = 890,
                isFavorite = true,
                playCount = 11,
                dateAddedMs = now - 60_000L,
                lrcContent = BLUE_HOUR_LRC,
                ambientHex = "#2E4E7B",
                secondaryAmbientHex = "#1C2E4C",
                moodTags = listOf("Chill")
            ),
            Track(
                id = "seed_saffron_dusk",
                title = "Saffron Dusk",
                artist = "Noor",
                album = "Saffron",
                albumYear = 2024,
                genre = "Acoustic",
                folderName = "Punjabi",
                folderPath = "Internal storage > Music > Punjabi",
                durationMs = 50_000L,
                artworkKey = "saffron",
                codec = "FLAC",
                sampleRateHz = 48000,
                bitDepth = 24,
                bitrateKbps = 1610,
                isFavorite = true,
                playCount = 16,
                dateAddedMs = now - 70_000L,
                lrcContent = HINDI_LRC,
                ambientHex = "#6E4F2C",
                secondaryAmbientHex = "#2A221B",
                moodTags = listOf("For you", "Punjabi", "Chill")
            ),
            Track(
                id = "seed_chann_di_raat",
                title = "ਚੰਨ ਦੀ ਰਾਤ (Moonlit)",
                artist = "Harjot Gill",
                album = "Saffron",
                albumYear = 2025,
                genre = "Punjabi",
                folderName = "Punjabi",
                folderPath = "Internal storage > Music > Punjabi",
                durationMs = 48_000L,
                artworkKey = "saffron",
                codec = "WAV",
                sampleRateHz = 48000,
                bitDepth = 24,
                bitrateKbps = 2304,
                isFavorite = true,
                playCount = 21,
                dateAddedMs = now - 80_000L,
                lrcContent = PUNJABI_LRC,
                ambientHex = "#7A552A",
                secondaryAmbientHex = "#2C231D",
                moodTags = listOf("For you", "Punjabi")
            ),
            Track(
                id = "seed_tidewater_drift",
                title = "Tidewater Drift",
                artist = "Kai Moss",
                album = "Tidewater",
                albumYear = 2025,
                genre = "Ambient",
                folderName = "Lectures",
                folderPath = "Internal storage > Music > Lectures",
                durationMs = 46_000L,
                artworkKey = "tidewater",
                codec = "OPUS",
                sampleRateHz = 48000,
                bitDepth = 16,
                bitrateKbps = 192,
                isFavorite = false,
                playCount = 6,
                dateAddedMs = now - 90_000L,
                lrcContent = BLUE_HOUR_LRC,
                ambientHex = "#235453",
                secondaryAmbientHex = "#1A3236",
                moodTags = listOf("Focus", "Chill")
            ),
            Track(
                id = "seed_shaam_dhale",
                title = "शाम ढले (Evening)",
                artist = "Aarav Sen",
                album = "Afterglow",
                albumYear = 2025,
                genre = "Indie",
                folderName = "Downloads",
                folderPath = "Internal storage > Music > Downloads",
                durationMs = 48_000L,
                artworkKey = "monsoon",
                codec = "M4A",
                sampleRateHz = 44100,
                bitDepth = 16,
                bitrateKbps = 320,
                isFavorite = false,
                playCount = 8,
                dateAddedMs = now - 100_000L,
                lrcContent = HINDI_LRC,
                ambientHex = "#5A444F",
                secondaryAmbientHex = "#302D3E",
                moodTags = listOf("For you", "Chill")
            )
        )
    }
}
