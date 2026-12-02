package com.ibrohimapk3.learneasy.domain.review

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
    fun `rejects a word with one wrong letter`() {
        assertFalse(AnswerChecker.isCorrect("hoose", "house"))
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
}
