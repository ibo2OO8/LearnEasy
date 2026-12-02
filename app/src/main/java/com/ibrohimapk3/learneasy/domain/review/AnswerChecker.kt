package com.ibrohimapk3.learneasy.domain.review

/** Проверка ответа, который пользователь напечатал сам. */
object AnswerChecker {

    /**
     * Засчитывает ответ, если он совпадает с одним из допустимых вариантов.
     * Для слов длиной от 5 букв допускается одна опечатка.
     */
    fun isCorrect(input: String, correctAnswer: String): Boolean {
        val typed = normalize(input)
        if (typed.isEmpty()) return false
        return acceptedAnswers(correctAnswer).any { accepted ->
            typed == accepted || (accepted.length >= 5 && editDistance(typed, accepted) <= 1)
        }
    }

    /** Допустимые варианты: полный ответ и его части через запятую, точку с запятой или слэш. */
    fun acceptedAnswers(correctAnswer: String): List<String> {
        val parts = correctAnswer
            .split(',', ';', '/')
            .map { normalize(it) }
            .filter { it.isNotEmpty() }
        return (parts + normalize(correctAnswer)).distinct()
    }

    /** Нижний регистр, «ё» как «е», единичные пробелы, без знаков в конце. */
    fun normalize(text: String): String =
        text.lowercase()
            .replace('ё', 'е')
            .trim()
            .replace(Regex("\\s+"), " ")
            .trimEnd('.', '!', '?', ';', ',')
            .trim()

    /** Расстояние Левенштейна: сколько правок нужно, чтобы превратить [a] в [b]. */
    fun editDistance(a: String, b: String): Int {
        var previous = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            val current = IntArray(b.length + 1)
            current[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                current[j] = minOf(previous[j] + 1, current[j - 1] + 1, previous[j - 1] + cost)
            }
            previous = current
        }
        return previous[b.length]
    }
}
