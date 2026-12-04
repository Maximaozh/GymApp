package com.maximaozh.gymapp.data.remote

import com.maximaozh.gymapp.data.remote.dto.ApiErrorResponse
import com.maximaozh.gymapp.data.remote.dto.ValidationProblemDetails
import com.squareup.moshi.Moshi

class ApiException(
    val code: Int,
    override val message: String,
    val fieldErrors: Map<String, List<String>> = emptyMap(),
    cause: Throwable? = null,
) : Exception(message, cause) {

    val isNetwork: Boolean get() = code == CODE_NETWORK
    val isUnauthorized: Boolean get() = code == 401
    val isForbidden: Boolean get() = code == 403
    val isNotFound: Boolean get() = code == 404
    val isConflict: Boolean get() = code == 409
    val isLocked: Boolean get() = code == 423
    val isServerError: Boolean get() = code >= 500

    companion object {
        const val CODE_NETWORK = 0
    }
}

class ErrorParser(moshi: Moshi) {

    private val problemAdapter = moshi.adapter(ValidationProblemDetails::class.java)
    private val apiErrorAdapter = moshi.adapter(ApiErrorResponse::class.java)

    fun parse(code: Int, rawBody: String?): ApiException {
        val body = rawBody?.takeIf { it.isNotBlank() }

        val problem = body?.let { json -> runCatching { problemAdapter.fromJson(json) }.getOrNull() }
        val fieldErrors = problem?.errors.orEmpty()
        if (fieldErrors.isNotEmpty()) {
            val first = fieldErrors.values.firstOrNull()?.firstOrNull()
            return ApiException(code, first ?: defaultMessage(code), fieldErrors)
        }

        val apiError = body
            ?.let { json -> runCatching { apiErrorAdapter.fromJson(json) }.getOrNull() }
            ?.error
        if (!apiError.isNullOrBlank()) return ApiException(code, apiError)

        val title = problem?.title
        return ApiException(code, if (!title.isNullOrBlank()) title else defaultMessage(code))
    }

    fun networkError(cause: Throwable? = null): ApiException =
        ApiException(ApiException.CODE_NETWORK, defaultMessage(ApiException.CODE_NETWORK), cause = cause)

    private fun defaultMessage(code: Int): String = when (code) {
        ApiException.CODE_NETWORK -> "Нет соединения с сервером"
        400 -> "Некорректные данные запроса"
        401 -> "Неверный логин или пароль"
        403 -> "Недостаточно прав для этого действия"
        404 -> "Не найдено"
        409 -> "Действие невозможно в текущем состоянии"
        422 -> "Данные не приняты сервером"
        423 -> "Учётная запись временно заблокирована"
        in 500..599 -> "Ошибка сервера"
        else -> "Неизвестная ошибка ($code)"
    }
}
