package com.alexaplease.models;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Represents NFC tag data in NDEF format with JSON payload
 */
public class NFCTagData {
    private static final Pattern ALEXA_COMMAND_PATTERN = Pattern.compile("^(?i)alexa[,\\s].*");

    private final String version;
    private final String appId;
    private final String nickname;
    private final String command;
    private final String createdDate;

    public NFCTagData(String version, String appId, String nickname,
                      String command, String createdDate) {
        // Validation
        if (version == null || version.trim().isEmpty()) {
            throw new IllegalArgumentException("version cannot be empty");
        }
        if (appId == null || appId.trim().isEmpty()) {
            throw new IllegalArgumentException("appId cannot be empty");
        }
        if (nickname == null || nickname.trim().isEmpty()) {
            throw new IllegalArgumentException("nickname cannot be empty");
        }
        if (command == null || command.trim().isEmpty()) {
            throw new IllegalArgumentException("command cannot be empty");
        }
        if (!ALEXA_COMMAND_PATTERN.matcher(command).matches()) {
            throw new IllegalArgumentException("Command must start with 'Alexa'");
        }

        this.version = version;
        this.appId = appId;
        this.nickname = nickname;
        this.command = command;
        this.createdDate = createdDate;
    }

    // Getters
    public String getVersion() { return version; }
    public String getAppId() { return appId; }
    public String getNickname() { return nickname; }
    public String getCommand() { return command; }
    public String getCreatedDate() { return createdDate; }

    /**
     * Serialize to JSON string for NFC tag writing
     */
    public String toJsonString() {
        Gson gson = new Gson();
        return gson.toJson(this);
    }

    /**
     * Deserialize from JSON string when reading NFC tag
     */
    public static NFCTagData fromJsonString(String json) {
        if (json == null || json.trim().isEmpty()) {
            throw new IllegalArgumentException("JSON string cannot be empty");
        }

        try {
            Gson gson = new Gson();
            NFCTagData data = gson.fromJson(json, NFCTagData.class);
            
            // Validate required fields
            if (data.version == null || data.appId == null || 
                data.nickname == null || data.command == null) {
                throw new IllegalArgumentException("Missing required fields in JSON");
            }
            
            return data;
        } catch (com.google.gson.JsonSyntaxException e) {
            throw new IllegalArgumentException("Invalid JSON format: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        NFCTagData that = (NFCTagData) o;
        return Objects.equals(nickname, that.nickname) &&
                Objects.equals(command, that.command) &&
                Objects.equals(appId, that.appId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nickname, command, appId);
    }

    @Override
    public String toString() {
        return "NFCTagData{" +
                "nickname='" + nickname + '\'' +
                ", command='" + command + '\'' +
                '}';
    }
}
