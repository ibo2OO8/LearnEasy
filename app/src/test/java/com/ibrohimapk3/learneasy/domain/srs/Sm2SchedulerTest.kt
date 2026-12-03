package com.ibrohimapk3.learneasy.domain.srs

import com.ibrohimapk3.learneasy.domain.entity.Grade
import com.ibrohimapk3.learneasy.domain.entity.ReviewCard
import org.junit.Assert.assertEquals
import org.junit.Test

class Sm2SchedulerTest {

    private val today = 20_000L
    private val newCard = ReviewCard(wordKey = "A1:1")

    @Test
    fun `new card with GOOD is due tomorrow`() {
        val result = Sm2Scheduler.review(newCard, Grade.GOOD, today)

        assertEquals(1, result.intervalDays)
        assertEquals(1, result.repetitions)
        assertEquals(today + 1, result.dueDay)
    }

    @Test
    fun `second GOOD gives 3 day interval`() {
        val afterFirst = Sm2Scheduler.review(newCard, Grade.GOOD, today)
        val result = Sm2Scheduler.review(afterFirst, Grade.GOOD, today + 1)

        assertEquals(3, result.intervalDays)
        assertEquals(2, result.repetitions)
    }

    @Test
    fun `third GOOD multiplies interval by ease`() {
        // 3 дня * 2.5 = 7.5 -> округляем до 8
        val card = ReviewCard(wordKey = "A1:1", intervalDays = 3, repetitions = 2)
        val result = Sm2Scheduler.review(card, Grade.GOOD, today)

        assertEquals(8, result.intervalDays)
        assertEquals(today + 8, result.dueDay)
    }

    @Test
    fun `AGAIN resets repetitions, sets 1 day and lowers ease`() {
        val card = ReviewCard(wordKey = "A1:1", easeFactor = 2.5, intervalDays = 20, repetitions = 5)
        val result = Sm2Scheduler.review(card, Grade.AGAIN, today)

        assertEquals(0, result.repetitions)
        assertEquals(1, result.intervalDays)
        assertEquals(today + 1, result.dueDay)
        assertEquals(2.3, result.easeFactor, 1e-9)
    }

    @Test
    fun `ease never drops below minimum`() {
        var card = newCard
        repeat(20) { card = Sm2Scheduler.review(card, Grade.AGAIN, today) }

        assertEquals(Sm2Scheduler.MIN_EASE, card.easeFactor, 1e-9)
    }

    @Test
    fun `HARD multiplies interval by 1_2 and lowers ease`() {
        val card = ReviewCard(wordKey = "A1:1", easeFactor = 2.5, intervalDays = 10, repetitions = 3)
        val result = Sm2Scheduler.review(card, Grade.HARD, today)

        assertEquals(12, result.intervalDays)
        assertEquals(2.35, result.easeFactor, 1e-9)
        assertEquals(4, result.repetitions)
    }

    @Test
    fun `HARD on a new card still gives at least 1 day`() {
        val result = Sm2Scheduler.review(newCard, Grade.HARD, today)

        assertEquals(1, result.intervalDays)
    }

    @Test
    fun `EASY raises ease and gives longer interval than GOOD`() {
        val card = ReviewCard(wordKey = "A1:1", easeFactor = 2.5, intervalDays = 10, repetitions = 3)
        val good = Sm2Scheduler.review(card, Grade.GOOD, today)
        val easy = Sm2Scheduler.review(card, Grade.EASY, today)

        assertEquals(2.65, easy.easeFactor, 1e-9)
        assertEquals(true, easy.intervalDays > good.intervalDays)
    }

    @Test
    fun `EASY on a new card is longer than GOOD`() {
        val good = Sm2Scheduler.review(newCard, Grade.GOOD, today)
        val easy = Sm2Scheduler.review(newCard, Grade.EASY, today)

        assertEquals(2, easy.intervalDays)
        assertEquals(true, easy.intervalDays > good.intervalDays)
    }

    @Test
    fun `preview matches the interval that review would set`() {
        val card = ReviewCard(wordKey = "A1:1", intervalDays = 6, repetitions = 2)
        Grade.values().forEach { grade ->
            assertEquals(
                Sm2Scheduler.review(card, grade, today).intervalDays,
                Sm2Scheduler.previewIntervalDays(card, grade),
            )
        }
    }
}
