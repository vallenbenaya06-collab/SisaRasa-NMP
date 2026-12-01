package com.ubaya.sisarasa.utils

import android.content.Context

object ApiConfig {
    private const val PREF_NAME = "sisarasa_config"
    private const val KEY_BASE_URL = "base_url"
    const val DEFAULT_BASE_URL = "http://10.0.2.2/sisarasa_api/"

    fun getBaseUrl(context: Context): String {
        val pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        var url = pref.getString(KEY_BASE_URL, DEFAULT_BASE_URL) ?: DEFAULT_BASE_URL
        if (!url.endsWith("/")) {
            url += "/"
        }
        return url
    }

    fun setBaseUrl(context: Context, newUrl: String) {
        var clean = newUrl.trim()
        if (clean.isEmpty()) clean = DEFAULT_BASE_URL
        if (!clean.startsWith("http://") && !clean.startsWith("https://")) {
            clean = "http://$clean"
        }
        if (!clean.endsWith("/")) {
            clean += "/"
        }
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_BASE_URL, clean)
            .apply()
    }

    fun endpoint(context: Context, path: String): String {
        return getBaseUrl(context) + path
    }
}
