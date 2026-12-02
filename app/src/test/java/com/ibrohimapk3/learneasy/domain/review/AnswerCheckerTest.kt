package com.ibrohimapk3.learneasy.domain.review

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AnswerCheckerTest {

    @Test
    fun `ignores case and extra spaces`() {
        assertTrue(AnswerChecker.isCorrect("  Дом  ", "дом"))
    }

    @Test
    fun `accepts one part of a synonym list`() {
        assertTrue(AnswerChecker.isCorrect("здание", "дом, здание"))
        assertTrue(AnswerChecker.isCorrect("дом", "дом, здание"))
    }

    @Test
    fun `rejects a wrong word`() {
        assertFalse(AnswerChecker.isCorrect("кот", "дом"))
    }

    @Test
    fun `rejects empty input`() {
        assertFalse(AnswerChecker.isCorrect("   ", "дом"))
    }

    @Test
    fun `allows one typo in long words`() {
        assertTrue(AnswerChecker.isCorrect("hoose", "house"))
    }

    @Test
    fun `does not allow typos in short words`() {
        assertFalse(AnswerChecker.isCorrect("ct", "cat"))
    }

    @Test
    fun `treats yo as ye`() {
        assertTrue(AnswerChecker.isCorrect("ёж", "еж"))
    }

    @Test
    fun `ignores trailing punctuation`() {
        assertTrue(AnswerChecker.isCorrect("дом.", "дом"))
    }

    @Test
    fun `edit distance is computed correctly`() {
        assertEquals(1, AnswerChecker.editDistance("kitten", "sitten"))
        assertEquals(3, AnswerChecker.editDistance("kitten", "sitting"))
        assertEquals(0, AnswerChecker.editDistance("same", "same"))
    }
}
