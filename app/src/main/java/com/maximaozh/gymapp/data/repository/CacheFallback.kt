package com.maximaozh.gymapp.data.repository

import com.maximaozh.gymapp.data.remote.ApiException

/**
 * Сеть с откатом на кэш при сетевой ошибке.
 *
 * Ответы сервера (401/403/404/409/423/5xx) — это не офлайн-режим: они пробрасываются как есть,
 * чтобы UI мог обработать их отдельно (например, 401 → разлогин).
 * Если кэша нет — пробрасывается исходная сетевая ошибка.
 */
internal suspend fun <T> networkOrCache(
    network: suspend () -> T,
    cache: suspend () -> DataWithSource<T>?,
): DataWithSource<T> =
    try {
        DataWithSource(network())
    } catch (e: ApiException) {
        if (!e.isNetwork) throw e
        cache() ?: throw e
    }
