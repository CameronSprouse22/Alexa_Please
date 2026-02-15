package com.alexaplease.repository;

import android.content.Context;
import android.content.SharedPreferences;

import com.alexaplease.models.AppSettings;

/**
 * Repository for managing AppSettings using SharedPreferences
 */
public class SettingsRepository {
    private static final String PREFS_NAME = "alexa_please_settings";
    private static final String KEY_SETTINGS = "app_settings";

    private final SharedPreferences preferences;

    public SettingsRepository(Context context) {
        this.preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Load app settings from SharedPreferences
     */
    public AppSettings getSettings() {
        String json = preferences.getString(KEY_SETTINGS, null);
        
        if (json == null || json.trim().isEmpty()) {
            // Return default settings
            return new AppSettings();
        }

        try {
            return AppSettings.fromJsonString(json);
        } catch (Exception e) {
            e.printStackTrace();
            // Return default settings on error
            return new AppSettings();
        }
    }

    /**
     * Save app settings to SharedPreferences
     */
    public boolean saveSettings(AppSettings settings) {
        if (settings == null) {
            return false;
        }

        try {
            String json = settings.toJsonString();
            preferences.edit()
                    .putString(KEY_SETTINGS, json)
                    .apply();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Reset settings to defaults
     */
    public boolean resetSettings() {
        AppSettings defaultSettings = new AppSettings();
        return saveSettings(defaultSettings);
    }

    /**
     * Update last export date
     */
    public boolean updateLastExportDate(String date) {
        AppSettings settings = getSettings();
        settings.setLastExportDate(date);
        return saveSettings(settings);
    }

    /**
     * Update last import date
     */
    public boolean updateLastImportDate(String date) {
        AppSettings settings = getSettings();
        settings.setLastImportDate(date);
        return saveSettings(settings);
    }

    /**
     * Update current set ID
     */
    public boolean updateCurrentSetId(String setId) {
        AppSettings settings = getSettings();
        settings.setCurrentSetId(setId);
        return saveSettings(settings);
    }

    /**
     * Update NFC enabled setting
     */
    public boolean updateNfcEnabled(boolean enabled) {
        AppSettings settings = getSettings();
        settings.setNfcEnabled(enabled);
        return saveSettings(settings);
    }

    /**
     * Update sound enabled setting
     */
    public boolean updateSoundEnabled(boolean enabled) {
        AppSettings settings = getSettings();
        settings.setSoundEnabled(enabled);
        return saveSettings(settings);
    }
}
