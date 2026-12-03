package com.tzerone.tznotes.util

import androidx.compose.runtime.Immutable

@Immutable
data class WordSuggestion(
    val word: String,
    val key: String,
    val count: Int
)

object SearchHelper {
    private val WORD_REGEX = Regex("[\\p{L}\\p{N}_']+")

    fun buildSuggestions(text: String, query: String, caseSensitive: Boolean): List<WordSuggestion> {
        val qTrim = query.trim()
        if (qTrim.isEmpty() || text.isEmpty()) return emptyList()
        val qKey = if (caseSensitive) qTrim else qTrim.lowercase()

        val freq = LinkedHashMap<String, Pair<String, Int>>()
        WORD_REGEX.findAll(text).forEach { match ->
            val w = match.value
            val key = if (caseSensitive) w else w.lowercase()
            val prev = freq[key]
            if (prev == null) {
                freq[key] = w to 1
            } else {
                freq[key] = prev.first to (prev.second + 1)
            }
        }

        return freq.entries
            .filter { it.key.startsWith(qKey) }
            .map { WordSuggestion(word = it.value.first, key = it.key, count = it.value.second) }
            .sortedBy { it.word.lowercase() }
    }

    fun compileSearchRegex(query: String, caseSensitive: Boolean, useRegex: Boolean): Result<Regex?> {
        if (query.isEmpty()) return Result.success(null)
        val options = if (caseSensitive) emptySet() else setOf(RegexOption.IGNORE_CASE)
        return try {
            val pattern = if (useRegex) query else Regex.escape(query)
            Result.success(Regex(pattern, options))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun findNextMatch(text: String, regex: Regex, fromIndex: Int, wrapAround: Boolean): IntRange? {
        val safeFrom = fromIndex.coerceIn(0, text.length)
        val direct = regex.find(text, safeFrom)
        if (direct != null) return direct.range
        if (wrapAround) {
            val wrapped = regex.find(text, 0)
            if (wrapped != null) return wrapped.range
        }
        return null
    }
}
