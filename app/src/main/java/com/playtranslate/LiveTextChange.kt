package com.playtranslate

/** Require two matching reads before replacing a screen whose text mostly disappeared. */
internal class LiveTextChange(originalText: List<String>) {
    private val original = normalized(originalText)
    private val originalSize = original.sumOf { it.length }
    private var candidate: Set<String>? = null

    val awaitingConfirmation: Boolean get() = candidate != null

    fun observe(text: List<String>): Boolean {
        val current = normalized(text)
        val inReadingOrder = current.joinToString("")
        val removedSize = original.sumOf { old ->
            // Whitespace, OCR regrouping and typewriter growth can preserve the text.
            if (current.any { it.contains(old) } || inReadingOrder.contains(old)) 0 else old.length
        }
        // Ignore small changes such as an updating HUD counter.
        if (originalSize == 0 || removedSize.toLong() * 100 < originalSize.toLong() * 60) {
            candidate = null
            return false
        }
        val confirmed = candidate == current
        candidate = current
        return confirmed
    }

    private fun normalized(text: List<String>): Set<String> =
        text.map { line -> line.filterNot(Char::isWhitespace) }
            .filter(String::isNotEmpty)
            .toSet()
}
