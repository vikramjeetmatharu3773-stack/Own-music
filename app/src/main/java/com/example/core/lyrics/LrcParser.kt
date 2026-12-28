package com.example.core.lyrics

import com.example.data.model.LyricLine

object LrcParser {
    private val lineTimestampRegex = Regex("""\[(\d{1,2}):(\d{2})(?:\.(\d{1,3}))?]""")
    private val wordTimestampRegex = Regex("""<(\d{1,2}):(\d{2})(?:\.(\d{1,3}))?>\s*([^<]+)""")

    fun parse(rawLrc: String): List<LyricLine> {
        if (rawLrc.isBlank()) return emptyList()
        val parsed = mutableListOf<LyricLine>()

        rawLrc.lineSequence().forEach { line ->
            val trimmed = line.trim()
            if (trimmed.isEmpty()) return@forEach

            val matches = lineTimestampRegex.findAll(trimmed).toList()
            if (matches.isEmpty()) return@forEach

            val textWithoutTags = trimmed.replace(lineTimestampRegex, "").trim()
            if (textWithoutTags.isEmpty()) return@forEach

            val wordMatches = wordTimestampRegex.findAll(textWithoutTags).toList()
            val cleanText: String
            val words: List<Pair<Long, String>>
            if (wordMatches.isNotEmpty()) {
                words = wordMatches.map { m ->
                    toMillis(m.groupValues[1], m.groupValues[2], m.groupValues[3]) to m.groupValues[4].trim()
                }
                cleanText = words.joinToString(" ") { it.second }
            } else {
                words = emptyList()
                cleanText = textWithoutTags
            }

            matches.forEach { m ->
                val ts = toMillis(m.groupValues[1], m.groupValues[2], m.groupValues[3])
                parsed.add(LyricLine(timestampMs = ts, text = cleanText, wordTimestamps = words))
            }
        }

        return parsed.sortedBy { it.timestampMs }
    }

    fun activeLineIndex(lines: List<LyricLine>, positionMs: Long, offsetMs: Long): Int {
        if (lines.isEmpty()) return -1
        val adjusted = (positionMs + offsetMs).coerceAtLeast(0L)
        var active = 0
        for (i in lines.indices) {
            if (lines[i].timestampMs <= adjusted) {
                active = i
            } else {
                break
            }
        }
        return active
    }

    private fun toMillis(minStr: String, secStr: String, fracStr: String): Long {
        val mins = minStr.toLongOrNull() ?: 0L
        val secs = secStr.toLongOrNull() ?: 0L
        val millis = when (fracStr.length) {
            0 -> 0L
            1 -> (fracStr.toLongOrNull() ?: 0L) * 100L
            2 -> (fracStr.toLongOrNull() ?: 0L) * 10L
            else -> fracStr.take(3).toLongOrNull() ?: 0L
        }
        return mins * 60_000L + secs * 1000L + millis
    }
}
