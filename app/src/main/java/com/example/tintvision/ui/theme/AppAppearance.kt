package com.example.tintvision.ui.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.tintvision.ui.preferences.AppPreferences

object AppAppearance {
    var isVioletNeon by mutableStateOf(true)
        private set

    fun load(context: Context) {
        isVioletNeon = context.getSharedPreferences(
            AppPreferences.FILE_NAME,
            Context.MODE_PRIVATE
        ).getBoolean(AppPreferences.VIOLET_NEON_THEME, true)
    }

    fun set(context: Context, violetNeon: Boolean) {
        isVioletNeon = violetNeon
        context.getSharedPreferences(
            AppPreferences.FILE_NAME,
            Context.MODE_PRIVATE
        ).edit().putBoolean(AppPreferences.VIOLET_NEON_THEME, violetNeon).apply()
    }
}
