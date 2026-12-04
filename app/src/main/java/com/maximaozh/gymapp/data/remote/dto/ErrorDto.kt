package com.maximaozh.gymapp.data.remote.dto

data class ApiErrorResponse(
    val error: String? = null,
)

data class ValidationProblemDetails(
    val title: String? = null,
    val status: Int? = null,
    val detail: String? = null,
    val errors: Map<String, List<String>>? = null,
)
