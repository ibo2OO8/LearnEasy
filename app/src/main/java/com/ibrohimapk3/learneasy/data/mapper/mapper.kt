package com.ibrohimapk3.learneasy.data.mapper

import com.ibrohimapk3.learneasy.data.entity.GrammarJsonModel
import com.ibrohimapk3.learneasy.data.entity.GrammarQuizQuestionJsonModel
import com.ibrohimapk3.learneasy.domain.entity.GrammarQuizQuestion
import com.ibrohimapk3.learneasy.data.entity.LevelQuizJsonModel
import com.ibrohimapk3.learneasy.data.entity.StoryJsonModel
import com.ibrohimapk3.learneasy.data.entity.VocabularyJsonModel
import com.ibrohimapk3.learneasy.domain.entity.GrammarModel
import com.ibrohimapk3.learneasy.domain.entity.LevelQuizModel
import com.ibrohimapk3.learneasy.domain.entity.StoryModel
import com.ibrohimapk3.learneasy.domain.entity.VocabularyModel
import com.ibrohimapk3.learneasy.domain.entity.AppLanguage

fun VocabularyJsonModel.toDomain(languageCode: String?) = VocabularyModel(
    id = id,
    english = english,
    // Для таджикского берём tajik, а если перевода нет — русский как запасной вариант
    translation = if (languageCode == AppLanguage.TAJIK.code) {
        tajik?.takeIf { it.isNotBlank() } ?: russian
    } else {
        russian
    },
    level = level,
    example = example,
    category = category,
    exampleTranslation = if (languageCode == AppLanguage.TAJIK.code) {
        tajikExample?.takeIf { it.isNotBlank() } ?: ""
    } else {
        ""
    },
)

fun GrammarJsonModel.toDomain() = GrammarModel(
    id = id,
    title = title,
    level = level,
    explanation = explanation,
    formula = formula,
    examples = examples,
    quiz = quiz.map { it.toDomain() },
)

fun GrammarQuizQuestionJsonModel.toDomain() = GrammarQuizQuestion(
    question = question,
    options = options,
    answer = answer,
)

fun LevelQuizJsonModel.toDomain() = LevelQuizModel(
    id = id, level = level, question = question, options = options, answer = answer
)

fun StoryJsonModel.toDomain() = StoryModel(
    id = id, title = title, level = level, text = text
)
