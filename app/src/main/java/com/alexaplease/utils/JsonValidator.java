package com.alexaplease.utils;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;

import java.util.regex.Pattern;

/**
 * Utility class for JSON validation against schema rules
 */
public class JsonValidator {
    private static final Pattern COMMAND_ID_PATTERN = Pattern.compile("^cmd_[0-9a-zA-Z_]+$");
    private static final Pattern SET_ID_PATTERN = Pattern.compile("^set_[a-z0-9_]+$");
    private static final Pattern ISO8601_PATTERN = Pattern.compile(
        "^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}(\\.\\d+)?Z$"
    );
    private static final Pattern ALEXA_COMMAND_PATTERN = Pattern.compile("^(?i)alexa[,\\s].*");
    
    private static final int MAX_NICKNAME_LENGTH = 50;
    private static final int MIN_COMMAND_LENGTH = 10;
    private static final int MAX_COMMAND_LENGTH = 500;

    private String lastValidationErrors = "";

    /**
     * Validate a CommandSet JSON string
     */
    public boolean isValidCommandSetJson(String json) {
        lastValidationErrors = "";
        
        if (json == null || json.trim().isEmpty()) {
            lastValidationErrors = "JSON string is empty";
            return false;
        }

        try {
            JsonElement element = JsonParser.parseString(json);
            if (!element.isJsonObject()) {
                lastValidationErrors = "JSON must be an object";
                return false;
            }

            JsonObject obj = element.getAsJsonObject();

            // Check required fields
            if (!obj.has("setId")) {
                lastValidationErrors = "Missing required field: setId";
                return false;
            }
            if (!obj.has("setName")) {
                lastValidationErrors = "Missing required field: setName";
                return false;
            }
            if (!obj.has("createdDate")) {
                lastValidationErrors = "Missing required field: createdDate";
                return false;
            }
            if (!obj.has("modifiedDate")) {
                lastValidationErrors = "Missing required field: modifiedDate";
                return false;
            }

            // Validate setId pattern
            String setId = obj.get("setId").getAsString();
            if (!isValidSetId(setId)) {
                lastValidationErrors = "Invalid setId pattern: " + setId;
                return false;
            }

            // Validate dates
            String createdDate = obj.get("createdDate").getAsString();
            String modifiedDate = obj.get("modifiedDate").getAsString();
            if (!isValidIso8601Date(createdDate) || !isValidIso8601Date(modifiedDate)) {
                lastValidationErrors = "Invalid date format";
                return false;
            }

            return true;
        } catch (JsonSyntaxException e) {
            lastValidationErrors = "Invalid JSON syntax: " + e.getMessage();
            return false;
        } catch (Exception e) {
            lastValidationErrors = "Validation error: " + e.getMessage();
            return false;
        }
    }

    /**
     * Validate a Command JSON string
     */
    public boolean isValidCommandJson(String json) {
        lastValidationErrors = "";
        
        if (json == null || json.trim().isEmpty()) {
            lastValidationErrors = "JSON string is empty";
            return false;
        }

        try {
            JsonElement element = JsonParser.parseString(json);
            if (!element.isJsonObject()) {
                lastValidationErrors = "JSON must be an object";
                return false;
            }

            JsonObject obj = element.getAsJsonObject();

            // Check required fields
            if (!obj.has("id") || !obj.has("nickname") || !obj.has("alexaCommandText") ||
                !obj.has("commandSetId") || !obj.has("createdDate") || !obj.has("modifiedDate")) {
                lastValidationErrors = "Missing required fields";
                return false;
            }

            // Validate fields
            String nickname = obj.get("nickname").getAsString();
            String commandText = obj.get("alexaCommandText").getAsString();
            
            if (!isValidNickname(nickname)) {
                lastValidationErrors = "Invalid nickname";
                return false;
            }
            
            if (!isValidCommandText(commandText)) {
                lastValidationErrors = "Invalid command text";
                return false;
            }

            return true;
        } catch (JsonSyntaxException e) {
            lastValidationErrors = "Invalid JSON syntax: " + e.getMessage();
            return false;
        } catch (Exception e) {
            lastValidationErrors = "Validation error: " + e.getMessage();
            return false;
        }
    }

    /**
     * Validate nickname
     */
    public boolean isValidNickname(String nickname) {
        if (nickname == null || nickname.trim().isEmpty()) {
            return false;
        }
        return nickname.length() <= MAX_NICKNAME_LENGTH;
    }

    /**
     * Validate Alexa command text
     */
    public boolean isValidCommandText(String commandText) {
        if (commandText == null || commandText.trim().isEmpty()) {
            return false;
        }
        if (!ALEXA_COMMAND_PATTERN.matcher(commandText).matches()) {
            return false;
        }
        return commandText.length() >= MIN_COMMAND_LENGTH && 
               commandText.length() <= MAX_COMMAND_LENGTH;
    }

    /**
     * Validate command ID pattern
     */
    public boolean isValidCommandId(String id) {
        if (id == null || id.trim().isEmpty()) {
            return false;
        }
        return COMMAND_ID_PATTERN.matcher(id).matches();
    }

    /**
     * Validate set ID pattern
     */
    public boolean isValidSetId(String setId) {
        if (setId == null || setId.trim().isEmpty()) {
            return false;
        }
        return SET_ID_PATTERN.matcher(setId).matches();
    }

    /**
     * Validate ISO 8601 date format
     */
    public boolean isValidIso8601Date(String date) {
        if (date == null || date.trim().isEmpty()) {
            return false;
        }
        return ISO8601_PATTERN.matcher(date).matches();
    }

    /**
     * Get last validation errors
     */
    public String getLastValidationErrors() {
        return lastValidationErrors;
    }
}
