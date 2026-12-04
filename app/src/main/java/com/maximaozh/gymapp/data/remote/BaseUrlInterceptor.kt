package com.maximaozh.gymapp.data.remote

import com.maximaozh.gymapp.core.ServerConfig
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.Response

class BaseUrlInterceptor(private val serverConfig: ServerConfig) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val baseUrl = serverConfig.serverUrl.toHttpUrlOrNull() ?: return chain.proceed(request)

        val url = request.url
        if (url.scheme == baseUrl.scheme && url.host == baseUrl.host && url.port == baseUrl.port) {
            return chain.proceed(request)
        }

        val newUrl = url.newBuilder()
            .scheme(baseUrl.scheme)
            .host(baseUrl.host)
            .port(baseUrl.port)
            .build()

        return chain.proceed(request.newBuilder().url(newUrl).build())
    }
}
