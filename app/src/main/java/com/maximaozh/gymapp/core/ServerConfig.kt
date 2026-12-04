package com.maximaozh.gymapp.core

import android.content.Context
import com.maximaozh.gymapp.BuildConfig
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

class ServerConfig(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var serverUrl: String
        get() = prefs.getString(KEY_SERVER_URL, null) ?: defaultUrl
        set(value) {
            val normalized = normalize(value)
            val editor = prefs.edit()
            if (normalized == null) editor.remove(KEY_SERVER_URL)
            else editor.putString(KEY_SERVER_URL, normalized)
            editor.apply()
        }

    val isCustom: Boolean
        get() = prefs.getString(KEY_SERVER_URL, null) != null

    fun reset() {
        prefs.edit().remove(KEY_SERVER_URL).apply()
    }

    companion object {
        private const val PREFS_NAME = "gym_server"
        private const val KEY_SERVER_URL = "server_url"

        val defaultUrl: String =
            normalize(BuildConfig.DEFAULT_SERVER_URL) ?: "http://localhost:5175/"

        fun normalize(raw: String?): String? {
            val value = raw?.trim().orEmpty()
            if (value.isEmpty()) return null
            val withScheme =
                if (value.startsWith("http://", ignoreCase = true) ||
                    value.startsWith("https://", ignoreCase = true)
                ) value
                else "http://$value"

            val url = withScheme.toHttpUrlOrNull() ?: return null
            return url.newBuilder()
                .encodedPath("/")
                .query(null)
                .fragment(null)
                .build()
                .toString()
        }
    }
}
