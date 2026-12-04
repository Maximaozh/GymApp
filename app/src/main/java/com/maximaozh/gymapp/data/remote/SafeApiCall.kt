package com.maximaozh.gymapp.data.remote

import retrofit2.HttpException
import java.io.IOException

/**
 * Выполняет вызов API и приводит ошибки к [ApiException]:
 */
suspend fun <T> safeApiCall(
    errorParser: ErrorParser,
    block: suspend () -> T,
): T =
    try {
        block()
    } catch (e: HttpException) {
        val body = runCatching { e.response()?.errorBody()?.string() }.getOrNull()
        throw errorParser.parse(e.code(), body)
    } catch (e: IOException) {
        throw errorParser.networkError(e)
    }
