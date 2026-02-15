package com.alexaplease.services;

import android.content.Context;

import com.alexaplease.models.CommandSet;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

/**
 * Service for reading and writing CommandSet JSON files to internal storage
 */
public class StorageService {
    private static final String COMMAND_SETS_DIR = "command_sets";
    private static final String FILE_EXTENSION = ".json";
    
    private final Context context;
    private final Gson gson;

    public StorageService(Context context) {
        if (context == null) {
            throw new IllegalArgumentException("Context cannot be null");
        }
        this.context = context;
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    /**
     * Get the storage directory for command sets
     */
    public File getStorageDirectory() {
        File dir = new File(context.getFilesDir(), COMMAND_SETS_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    /**
     * Save a CommandSet to a JSON file
     */
    public boolean saveCommandSet(CommandSet commandSet) {
        if (commandSet == null) {
            throw new IllegalArgumentException("CommandSet cannot be null");
        }

        File dir = getStorageDirectory();
        File file = new File(dir, commandSet.getSetId() + FILE_EXTENSION);

        try (FileOutputStream fos = new FileOutputStream(file);
             OutputStreamWriter writer = new OutputStreamWriter(fos, StandardCharsets.UTF_8)) {
            
            String json = gson.toJson(commandSet);
            writer.write(json);
            writer.flush();
            return true;
            
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Load a CommandSet from a JSON file
     */
    public CommandSet loadCommandSet(String setId) {
        if (setId == null || setId.trim().isEmpty()) {
            throw new IllegalArgumentException("setId cannot be null or empty");
        }

        File dir = getStorageDirectory();
        File file = new File(dir, setId + FILE_EXTENSION);

        if (!file.exists()) {
            return null;
        }

        try (FileInputStream fis = new FileInputStream(file);
             InputStreamReader reader = new InputStreamReader(fis, StandardCharsets.UTF_8)) {
            
            return gson.fromJson(reader, CommandSet.class);
            
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Delete a CommandSet file
     */
    public boolean deleteCommandSet(String setId) {
        if (setId == null || setId.trim().isEmpty()) {
            return false;
        }

        File dir = getStorageDirectory();
        File file = new File(dir, setId + FILE_EXTENSION);

        if (!file.exists()) {
            return false;
        }

        return file.delete();
    }

    /**
     * Check if a CommandSet exists
     */
    public boolean commandSetExists(String setId) {
        if (setId == null || setId.trim().isEmpty()) {
            return false;
        }

        File dir = getStorageDirectory();
        File file = new File(dir, setId + FILE_EXTENSION);
        return file.exists();
    }

    /**
     * List all CommandSet IDs
     */
    public String[] listCommandSets() {
        File dir = getStorageDirectory();
        File[] files = dir.listFiles((d, name) -> name.endsWith(FILE_EXTENSION));

        if (files == null || files.length == 0) {
            return new String[0];
        }

        String[] setIds = new String[files.length];
        for (int i = 0; i < files.length; i++) {
            String filename = files[i].getName();
            setIds[i] = filename.substring(0, filename.length() - FILE_EXTENSION.length());
        }

        return setIds;
    }
}
