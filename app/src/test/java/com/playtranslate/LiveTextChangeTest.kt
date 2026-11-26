package com.playtranslate

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveTextChangeTest {
    @Test
    fun unchangedTextAndGrowingDialogueDoNotReplaceTheCurrentRequest() {
        val change = LiveTextChange(listOf("編成", "星を集めよう"))
        repeat(3) {
            assertFalse(change.observe(listOf(" 編 成 ", "星を集めよう、出発だ")))
            assertFalse(change.awaitingConfirmation)
        }
    }

    @Test
    fun replacementMustPersistAcrossTwoReads() {
        val change = LiveTextChange(listOf("編成", "星を集めよう"))
        assertFalse(change.observe(emptyList()))
        assertTrue(change.awaitingConfirmation)
        assertFalse(change.observe(listOf("編成", "星を集めよう")))
        assertFalse(change.awaitingConfirmation)

        assertFalse(change.observe(listOf("所持品", "アイテム一覧")))
        assertTrue(change.observe(listOf("アイテム一覧", "所持品")))
    }

    @Test
    fun minorHudChangesDoNotInterruptADialogue() {
        val change = LiveTextChange(listOf("25", "この先に伝説の星が眠っている"))
        repeat(3) {
            assertFalse(change.observe(listOf("24", "この先に伝説の星が眠っている")))
            assertFalse(change.awaitingConfirmation)
        }
    }

    @Test
    fun ocrSplittingOneLineIntoTwoDoesNotReplaceTheCurrentRequest() {
        val change = LiveTextChange(listOf("この先に伝説の星が眠っている"))
        repeat(2) {
            assertFalse(change.observe(listOf("この先に", "伝説の星が眠っている")))
            assertFalse(change.awaitingConfirmation)
        }
    }

    @Test
    fun stableLoadingScreenReplacesTheOldText() {
        val change = LiveTextChange(listOf("所持品"))
        assertFalse(change.observe(emptyList()))
        assertTrue(change.observe(emptyList()))
    }
}
