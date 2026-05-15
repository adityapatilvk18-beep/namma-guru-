package com.nimmaguru.app.utils

import android.content.Context
import android.content.SharedPreferences
import java.util.UUID

class PrefsManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("nimmaguru_prefs", Context.MODE_PRIVATE)

    fun isOnboardingDone() = prefs.getBoolean("onboarding_done", false)
    fun setOnboardingDone() = prefs.edit().putBoolean("onboarding_done", true).apply()

    fun isLoggedIn() = prefs.getBoolean("is_logged_in", false)
    fun setLoggedIn(loggedIn: Boolean) = prefs.edit().putBoolean("is_logged_in", loggedIn).apply()

    fun getUserId(): String {
        var uid = prefs.getString("user_id", null)
        if (uid == null) {
            uid = UUID.randomUUID().toString()
            prefs.edit().putString("user_id", uid).apply()
        }
        return uid
    }

    fun getUserType() = prefs.getString("user_type", "student") ?: "student"
    fun setUserType(type: String) = prefs.edit().putString("user_type", type).apply()

    fun getUserName() = prefs.getString("user_name", "") ?: ""
    fun setUserName(name: String) = prefs.edit().putString("user_name", name).apply()

    fun getLanguage() = prefs.getString("language", "en") ?: "en"
    fun setLanguage(lang: String) = prefs.edit().putString("language", lang).apply()

    fun getTextSize() = prefs.getFloat("text_size", 14f)
    fun setTextSize(size: Float) = prefs.edit().putFloat("text_size", size).apply()

    fun areNotificationsEnabled() = prefs.getBoolean("notifications", true)
    fun setNotificationsEnabled(enabled: Boolean) = prefs.edit().putBoolean("notifications", enabled).apply()
    
    fun clear() = prefs.edit().clear().apply()
}
