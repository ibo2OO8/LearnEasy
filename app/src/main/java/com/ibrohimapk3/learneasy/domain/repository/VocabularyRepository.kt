package com.ibrohimapk3.learneasy.domain.repository

import com.ibrohimapk3.learneasy.domain.entity.VocabularyModel

interface VocabularyRepository {



    suspend fun getAllItem(level: String): List<VocabularyModel>

    fun getVocabularyExample(id: String): String
}


