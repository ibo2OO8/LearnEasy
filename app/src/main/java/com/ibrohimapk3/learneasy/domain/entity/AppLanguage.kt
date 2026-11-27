package com.ibrohimapk3.learneasy.domain.entity

enum class AppLanguage(val code: String) {
    RUSSIAN("ru"),
    TAJIK("tg");

    companion object {
        fun fromCode(code: String?): AppLanguage? = entries.firstOrNull { it.code == code }
    }
}
