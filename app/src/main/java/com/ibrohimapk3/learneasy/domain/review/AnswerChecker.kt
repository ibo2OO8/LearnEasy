package com.ibrohimapk3.learneasy.domain.review

/** Проверка ответа, который пользователь напечатал сам. */
object AnswerChecker {

    /**
     * Засчитывает ответ, только если он совпадает с одним из допустимых вариантов
     * с точностью до регистра, лишних пробелов, знаков в конце и «ё»/«е».
     */
    fun isCorrect(input: String, correctAnswer: String): Boolean {
        val typed = normalize(input)
        if (typed.isEmpty()) return false
        return acceptedAnswers(correctAnswer).any { it == typed }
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
}
