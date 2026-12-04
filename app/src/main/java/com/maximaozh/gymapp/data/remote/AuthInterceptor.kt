package com.maximaozh.gymapp.data.remote

import com.maximaozh.gymapp.core.SessionStore
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val sessionStore: SessionStore) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val token = sessionStore.token
        if (token.isNullOrBlank() || request.header(HEADER) != null) {
            return chain.proceed(request)
        }
        return chain.proceed(
            request.newBuilder()
                .header(HEADER, "Bearer $token")
                .build()
        )
    }

    private companion object {
        const val HEADER = "Authorization"
    }
}
