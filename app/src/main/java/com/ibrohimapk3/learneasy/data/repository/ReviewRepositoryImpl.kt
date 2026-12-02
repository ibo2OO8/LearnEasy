package com.ibrohimapk3.learneasy.data.repository

import com.ibrohimapk3.learneasy.data.database.ReviewCardDao
import com.ibrohimapk3.learneasy.data.database.toEntity
import com.ibrohimapk3.learneasy.domain.entity.ReviewCard
import com.ibrohimapk3.learneasy.domain.repository.ReviewRepository

class ReviewRepositoryImpl(private val dao: ReviewCardDao) : ReviewRepository {

    override suspend fun getQueue(
        favoriteKeys: Set<String>,
        today: Long,
        sessionSize: Int,
    ): List<ReviewCard> {
        val stored = dao.getAll()
            .filter { it.wordKey in favoriteKeys }
            .associateBy { it.wordKey }

        // Сначала просроченные, от самых старых, затем новые. Всего не больше sessionSize
        val due = stored.values
            .filter { it.dueDay <= today }
            .sortedBy { it.dueDay }
            .take(sessionSize)
            .map { it.toDomain() }

        // Ключи вида "A2:17": сортируем по уровню, затем по номеру слова
        val newCards = favoriteKeys
            .asSequence()
            .filter { it !in stored }
            .sortedWith(compareBy({ it.substringBefore(':') }, { it.substringAfter(':').toIntOrNull() ?: 0 }))
            .take((sessionSize - due.size).coerceAtLeast(0))
            .map { ReviewCard(wordKey = it) }
            .toList()

        return due + newCards
    }

    override suspend fun getAll(favoriteKeys: Set<String>): List<ReviewCard> {
        val stored = dao.getAll()
            .filter { it.wordKey in favoriteKeys }
            .associateBy { it.wordKey }
        return favoriteKeys.map { key -> stored[key]?.toDomain() ?: ReviewCard(wordKey = key) }
    }

    override suspend fun save(card: ReviewCard) {
        dao.upsert(card.toEntity())
    }
}
