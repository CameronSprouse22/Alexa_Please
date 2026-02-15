package com.alexaplease.services;

import android.content.Context;
import android.util.Log;

import com.alexaplease.models.Command;
import com.alexaplease.models.CommandSet;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Service for exporting command sets to JSON files
 */
public class ExportService {

    private static final String TAG = "ExportService";
    private static final long MAX_EXPORT_SIZE = 5 * 1024 * 1024; // 5MB

    private final Context context;
    private String lastError;

    public ExportService(Context context) {
        this.context = context;
    }

    /**
     * Export a command set to JSON string
     * @param commandSet The command set to export
     * @return JSON string representation
     * @throws IllegalArgumentException if commandSet is null
     */
    public String exportToJson(CommandSet commandSet) {
        if (commandSet == null) {
            throw new IllegalArgumentException("Command set cannot be null");
        }

        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("setId", commandSet.getSetId());
            jsonObject.put("setName", commandSet.getSetName());
            jsonObject.put("description", commandSet.getDescription());
            jsonObject.put("createdDate", commandSet.getCreatedDate());
            jsonObject.put("modifiedDate", commandSet.getModifiedDate());

            JSONArray commandsArray = new JSONArray();
            List<Command> commands = commandSet.getCommands();
            
            for (Command command : commands) {
                JSONObject commandJson = new JSONObject();
                commandJson.put("id", command.getId());
                commandJson.put("nickname", command.getNickname());
                commandJson.put("commandText", command.getAlexaCommandText());
                commandJson.put("setId", command.getCommandSetId());
                commandJson.put("createdDate", command.getCreatedDate());
                commandJson.put("modifiedDate", command.getModifiedDate());
                commandJson.put("enabled", command.isActive());
                
                commandsArray.put(commandJson);
            }

            jsonObject.put("commands", commandsArray);

            return jsonObject.toString(2); // Pretty print with indent of 2

        } catch (JSONException e) {
            Log.e(TAG, "Failed to export to JSON", e);
            lastError = "JSON serialization error: " + e.getMessage();
            return null;
        }
    }

    /**
     * Export a command set to a file
     * @param commandSet The command set to export
     * @param outputFile The file to write to
     * @return true if export succeeded, false otherwise
     */
    public boolean exportToFile(CommandSet commandSet, File outputFile) {
        lastError = null;
        
        if (commandSet == null) {
            lastError = "Command set cannot be null";
            return false;
        }

        try {
            String json = exportToJson(commandSet);
            if (json == null) {
                return false;
            }

            // Validate size
            if (!validateExportSize(json)) {
                lastError = "Export size exceeds maximum limit";
                return false;
            }

            // Ensure parent directory exists
            File parentDir = outputFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                if (!parentDir.mkdirs()) {
                    lastError = "Failed to create export directory";
                    return false;
                }
            }

            // Write to file
            FileWriter writer = new FileWriter(outputFile);
            writer.write(json);
            writer.close();

            Log.d(TAG, "Successfully exported to: " + outputFile.getAbsolutePath());
            return true;

        } catch (IOException e) {
            Log.e(TAG, "Failed to export to file", e);
            lastError = "File write error: " + e.getMessage();
            return false;
        } catch (Exception e) {
            Log.e(TAG, "Unexpected error during export", e);
            lastError = "Export error: " + e.getMessage();
            return false;
        }
    }

    /**
     * Generate a filename for export based on command set name and current date
     * @param commandSet The command set to export
     * @return Suggested filename
     */
    public String getExportFileName(CommandSet commandSet) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd", Locale.US);
        String timestamp = dateFormat.format(new Date());
        
        String setName = commandSet.getSetName()
            .replaceAll("[^a-zA-Z0-9]", "_")
            .replaceAll("_+", "_");
        
        return String.format("%s_%s.json", setName, timestamp);
    }

    /**
     * Validate that export size is within acceptable limits
     * @param json The JSON string to validate
     * @return true if size is acceptable
     */
    public boolean validateExportSize(String json) {
        if (json == null) {
            return false;
        }
        
        long size = json.getBytes().length;
        return size <= MAX_EXPORT_SIZE;
    }

    /**
     * Get the last error message
     * @return Error message or null if no error
     */
    public String getLastError() {
        return lastError;
    }
}
