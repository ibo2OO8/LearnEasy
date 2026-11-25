package com.ibrohimapk3.learneasy.domain.repository

interface NameRepository {
    fun getName(): String?

    fun saveName(name: String)
}
