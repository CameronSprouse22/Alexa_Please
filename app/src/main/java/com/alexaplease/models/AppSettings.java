package com.alexaplease.models;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * Represents application settings (singleton preferences)
 */
public class AppSettings {
    private static final String DEFAULT_NEVER = "Never";
    private static final String DEFAULT_SET_ID = "set_default";

    private String lastExportDate;
    private String lastImportDate;
    private String currentSetId;
    private boolean nfcEnabled;
    private boolean soundEnabled;

    public AppSettings() {
        // Initialize with defaults
        this.lastExportDate = DEFAULT_NEVER;
        this.lastImportDate = DEFAULT_NEVER;
        this.currentSetId = DEFAULT_SET_ID;
        this.nfcEnabled = true;
        this.soundEnabled = true;
    }

    // Getters
    public String getLastExportDate() { return lastExportDate; }
    public String getLastImportDate() { return lastImportDate; }
    public String getCurrentSetId() { return currentSetId; }
    public boolean isNfcEnabled() { return nfcEnabled; }
    public boolean isSoundEnabled() { return soundEnabled; }

    // Setters
    public void setLastExportDate(String lastExportDate) {
        this.lastExportDate = lastExportDate;
    }

    public void setLastImportDate(String lastImportDate) {
        this.lastImportDate = lastImportDate;
    }

    public void setCurrentSetId(String currentSetId) {
        if (currentSetId == null || currentSetId.trim().isEmpty()) {
            throw new IllegalArgumentException("setId cannot be null or empty");
        }
        this.currentSetId = currentSetId;
    }

    public void setNfcEnabled(boolean nfcEnabled) {
        this.nfcEnabled = nfcEnabled;
    }

    public void setSoundEnabled(boolean soundEnabled) {
        this.soundEnabled = soundEnabled;
    }

    /**
     * Reset all settings to defaults
     */
    public void reset() {
        this.lastExportDate = DEFAULT_NEVER;
        this.lastImportDate = DEFAULT_NEVER;
        this.currentSetId = DEFAULT_SET_ID;
        this.nfcEnabled = true;
        this.soundEnabled = true;
    }

    /**
     * Serialize to JSON string
     */
    public String toJsonString() {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        return gson.toJson(this);
    }

    /**
     * Deserialize from JSON string
     */
    public static AppSettings fromJsonString(String json) {
        if (json == null || json.trim().isEmpty()) {
            throw new IllegalArgumentException("JSON string cannot be empty");
        }

        try {
            Gson gson = new Gson();
            AppSettings settings = gson.fromJson(json, AppSettings.class);
            
            // Apply defaults for missing fields
            if (settings.lastExportDate == null) {
                settings.lastExportDate = DEFAULT_NEVER;
            }
            if (settings.lastImportDate == null) {
                settings.lastImportDate = DEFAULT_NEVER;
            }
            if (settings.currentSetId == null || settings.currentSetId.trim().isEmpty()) {
                settings.currentSetId = DEFAULT_SET_ID;
            }
            // Gson bypasses the constructor, so primitive boolean fields default
            // to false instead of true. Re-apply defaults if the JSON didn't
            // explicitly contain these fields by checking the raw JSON.
            try {
                com.google.gson.JsonObject raw = com.google.gson.JsonParser.parseString(json).getAsJsonObject();
                if (!raw.has("nfcEnabled")) {
                    settings.nfcEnabled = true;
                }
                if (!raw.has("soundEnabled")) {
                    settings.soundEnabled = true;
                }
            } catch (Exception ignored) {
                // If raw parse fails the outer Gson parse already succeeded,
                // so just keep whatever values Gson produced.
            }
            
            return settings;
        } catch (com.google.gson.JsonSyntaxException e) {
            throw new IllegalArgumentException("Invalid JSON format: " + e.getMessage(), e);
        }
    }

    @Override
    public String toString() {
        return "AppSettings{" +
                "currentSetId='" + currentSetId + '\'' +
                ", nfcEnabled=" + nfcEnabled +
                ", soundEnabled=" + soundEnabled +
                '}';
    }
}
