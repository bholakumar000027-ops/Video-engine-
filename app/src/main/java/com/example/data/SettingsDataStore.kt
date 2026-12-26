package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "video_engine_settings")

data class StudioPreferences(
    val onboardingComplete: Boolean = false,
    val offlineModeOnly: Boolean = true,
    val autosaveEnabled: Boolean = true,
    val hardwareDecoding: Boolean = true,
    val proxyPreviewQuality: String = "Balanced (720p)",
    val defaultAspectPreset: String = "REELS_9_16",
    val defaultFps: Int = 30,
    val thermalGuardEnabled: Boolean = true,
    val hapticFeedbackEnabled: Boolean = true,
)

class SettingsRepository(private val context: Context) {
    private object Keys {
        val ONBOARDING_COMPLETE = booleanPreferencesKey("onboarding_complete")
        val OFFLINE_MODE = booleanPreferencesKey("offline_mode")
        val AUTOSAVE = booleanPreferencesKey("autosave")
        val HW_DECODE = booleanPreferencesKey("hw_decode")
        val PROXY_QUALITY = stringPreferencesKey("proxy_quality")
        val DEFAULT_ASPECT = stringPreferencesKey("default_aspect")
        val DEFAULT_FPS = intPreferencesKey("default_fps")
        val THERMAL_GUARD = booleanPreferencesKey("thermal_guard")
        val HAPTICS = booleanPreferencesKey("haptics")
    }

    val preferences: Flow<StudioPreferences> = context.settingsDataStore.data.map { prefs ->
        StudioPreferences(
            onboardingComplete = prefs[Keys.ONBOARDING_COMPLETE] ?: false,
            offlineModeOnly = prefs[Keys.OFFLINE_MODE] ?: true,
            autosaveEnabled = prefs[Keys.AUTOSAVE] ?: true,
            hardwareDecoding = prefs[Keys.HW_DECODE] ?: true,
            proxyPreviewQuality = prefs[Keys.PROXY_QUALITY] ?: "Balanced (720p)",
            defaultAspectPreset = prefs[Keys.DEFAULT_ASPECT] ?: "REELS_9_16",
            defaultFps = prefs[Keys.DEFAULT_FPS] ?: 30,
            thermalGuardEnabled = prefs[Keys.THERMAL_GUARD] ?: true,
            hapticFeedbackEnabled = prefs[Keys.HAPTICS] ?: true,
        )
    }

    suspend fun setOnboardingComplete(done: Boolean) {
        context.settingsDataStore.edit { it[Keys.ONBOARDING_COMPLETE] = done }
    }

    suspend fun setOfflineMode(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.OFFLINE_MODE] = enabled }
    }

    suspend fun setAutosave(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.AUTOSAVE] = enabled }
    }

    suspend fun setHardwareDecoding(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.HW_DECODE] = enabled }
    }

    suspend fun setProxyQuality(quality: String) {
        context.settingsDataStore.edit { it[Keys.PROXY_QUALITY] = quality }
    }

    suspend fun setDefaultAspect(presetName: String) {
        context.settingsDataStore.edit { it[Keys.DEFAULT_ASPECT] = presetName }
    }

    suspend fun setDefaultFps(fps: Int) {
        context.settingsDataStore.edit { it[Keys.DEFAULT_FPS] = fps }
    }

    suspend fun setThermalGuard(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.THERMAL_GUARD] = enabled }
    }

    suspend fun setHaptics(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.HAPTICS] = enabled }
    }
}
