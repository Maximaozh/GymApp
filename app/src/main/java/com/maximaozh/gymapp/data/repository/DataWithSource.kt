package com.maximaozh.gymapp.data.repository

/**
 * Результат репозитория вместе с источником данных: сеть или локальный кэш.
 *
 * @param cachedAt время сохранения в кэш (epoch millis); null, если данные пришли из сети.
 */
data class DataWithSource<T>(
    val data: T,
    val fromCache: Boolean = false,
    val cachedAt: Long? = null,
)
