package com.alexaplease.services;

import android.content.Context;
import android.util.Log;

import com.alexaplease.models.Command;
import com.alexaplease.models.CommandSet;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Service for importing command sets from JSON files
 */
public class ImportService {

    private static final String TAG = "ImportService";
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB

    private final Context context;
    private String lastError;

    public ImportService(Context context) {
        this.context = context;
    }

    /**
     * Import a command set from a file
     * @param inputFile The file to import from
     * @return CommandSet or null if import failed
     */
    public CommandSet importFromFile(File inputFile) {
        lastError = null;

        if (!inputFile.exists()) {
            lastError = "File not found";
            return null;
        }

        if (!validateFileSize(inputFile)) {
            lastError = "File is too large (max 5MB)";
            return null;
        }

        try {
            // Read file contents
            StringBuilder jsonBuilder = new StringBuilder();
            BufferedReader reader = new BufferedReader(new FileReader(inputFile));
            String line;
            
            while ((line = reader.readLine()) != null) {
                jsonBuilder.append(line);
            }
            
            reader.close();

            String json = jsonBuilder.toString();
            return importFromJson(json);

        } catch (IOException e) {
            Log.e(TAG, "Failed to read file", e);
            lastError = "File read error: " + e.getMessage();
            return null;
        }
    }

    /**
     * Import a command set from JSON string
     * @param json The JSON string to parse
     * @return CommandSet or null if import failed
     */
    public CommandSet importFromJson(String json) {
        lastError = null;

        if (json == null || json.trim().isEmpty()) {
            lastError = "JSON string is empty";
            return null;
        }

        try {
            JSONObject jsonObject = new JSONObject(json);

            // Validate required fields
            if (!validateRequired(jsonObject)) {
                return null;
            }

            // Parse command set fields
            String setId = jsonObject.getString("setId");
            String setName = jsonObject.getString("setName");
            String description = jsonObject.optString("description", "");
            String createdDate = jsonObject.getString("createdDate");
            String modifiedDate = jsonObject.getString("modifiedDate");

            // Create command set
            CommandSet commandSet = new CommandSet(
                setId,
                setName,
                description,
                createdDate,
                modifiedDate
            );

            // Parse commands
            JSONArray commandsArray = jsonObject.getJSONArray("commands");
            
            for (int i = 0; i < commandsArray.length(); i++) {
                JSONObject commandJson = commandsArray.getJSONObject(i);
                
                Command command = new Command(
                    commandJson.getString("id"),
                    commandJson.getString("nickname"),
                    commandJson.getString("commandText"),
                    commandJson.getString("setId"),
                    commandJson.getString("createdDate"),
                    commandJson.getString("modifiedDate"),
                    commandJson.optBoolean("enabled", true)
                );
                
                commandSet.addCommand(command);
            }

            Log.d(TAG, "Successfully imported command set with " + 
                commandSet.getCommands().size() + " commands");
            
            return commandSet;

        } catch (JSONException e) {
            Log.e(TAG, "Failed to parse JSON", e);
            lastError = "Invalid JSON format: " + e.getMessage();
            return null;
        }
    }

    /**
     * Validate that all required fields are present
     * @param jsonObject The JSON object to validate
     * @return true if valid
     */
    private boolean validateRequired(JSONObject jsonObject) {
        String[] requiredFields = {"setId", "setName", "createdDate", "modifiedDate", "commands"};
        
        for (String field : requiredFields) {
            if (!jsonObject.has(field)) {
                lastError = "Missing required field: " + field;
                return false;
            }
        }
        
        return true;
    }

    /**
     * Validate that file size is within acceptable limits
     * @param file The file to validate
     * @return true if size is acceptable
     */
    public boolean validateFileSize(File file) {
        if (!file.exists()) {
            return false;
        }
        
        long size = file.length();
        return size > 0 && size <= MAX_FILE_SIZE;
    }

    /**
     * Detect duplicate nicknames between existing and imported command sets
     * @param existingSet The existing command set
     * @param importedSet The imported command set
     * @return List of duplicate nicknames (case-insensitive)
     */
    public List<String> detectDuplicateNicknames(CommandSet existingSet, CommandSet importedSet) {
        List<String> duplicates = new ArrayList<>();
        
        if (existingSet == null || importedSet == null) {
            return duplicates;
        }

        // Build set of existing nicknames (lowercase for case-insensitive comparison)
        Set<String> existingNicknames = new HashSet<>();
        for (Command cmd : existingSet.getCommands()) {
            existingNicknames.add(cmd.getNickname().toLowerCase());
        }

        // Check imported commands for duplicates
        for (Command cmd : importedSet.getCommands()) {
            String nickname = cmd.getNickname();
            if (existingNicknames.contains(nickname.toLowerCase())) {
                duplicates.add(nickname);
            }
        }

        return duplicates;
    }

    /**
     * Get the last error message
     * @return Error message or null if no error
     */
    public String getLastError() {
        return lastError;
    }
}
