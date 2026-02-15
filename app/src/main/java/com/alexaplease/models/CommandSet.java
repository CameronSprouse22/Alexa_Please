package com.alexaplease.models;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Represents a collection of related commands organized into a named set
 */
public class CommandSet {
    private static final Pattern SET_ID_PATTERN = Pattern.compile("^set_[a-z0-9_]+$");

    private final String setId;
    private String setName;
    private String description;
    private final String createdDate;
    private String modifiedDate;
    private final List<Command> commands;

    public CommandSet(String setId, String setName, String description,
                      String createdDate, String modifiedDate) {
        // Validate setId pattern
        if (setId == null || !SET_ID_PATTERN.matcher(setId).matches()) {
            throw new IllegalArgumentException("setId must match pattern set_[a-z0-9_]+");
        }

        // Validate setName
        if (setName == null || setName.trim().isEmpty()) {
            throw new IllegalArgumentException("Set name cannot be empty");
        }

        this.setId = setId;
        this.setName = setName;
        this.description = description;
        this.createdDate = createdDate;
        this.modifiedDate = modifiedDate;
        this.commands = new ArrayList<>();
    }

    // Getters
    public String getSetId() { return setId; }
    public String getSetName() { return setName; }
    public String getDescription() { return description; }
    public String getCreatedDate() { return createdDate; }
    public String getModifiedDate() { return modifiedDate; }
    public List<Command> getCommands() { return new ArrayList<>(commands); }

    // Setters
    public void setSetName(String setName) {
        if (setName == null || setName.trim().isEmpty()) {
            throw new IllegalArgumentException("Set name cannot be empty");
        }
        this.setName = setName;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Add a command to this set
     * @throws IllegalArgumentException if nickname already exists (case-insensitive)
     */
    public void addCommand(Command command) {
        if (command == null) {
            throw new IllegalArgumentException("Command cannot be null");
        }

        // Check for duplicate nickname (case-insensitive)
        String nickname = command.getNickname().toLowerCase();
        for (Command existing : commands) {
            if (existing.getNickname().toLowerCase().equals(nickname)) {
                throw new IllegalArgumentException("Command with nickname '" +
                        command.getNickname() + "' already exists in this set");
            }
        }

        commands.add(command);
    }

    /**
     * Remove a command from this set
     */
    public void removeCommand(Command command) {
        commands.remove(command);
    }

    /**
     * Get a command by nickname (case-insensitive)
     */
    public Command getCommandByNickname(String nickname) {
        if (nickname == null) {
            return null;
        }

        String searchNickname = nickname.toLowerCase();
        for (Command command : commands) {
            if (command.getNickname().toLowerCase().equals(searchNickname)) {
                return command;
            }
        }
        return null;
    }

    /**
     * Get only active commands
     */
    public List<Command> getActiveCommands() {
        return commands.stream()
                .filter(Command::isActive)
                .collect(Collectors.toList());
    }

    /**
     * Get the number of commands in this set
     */
    public int size() {
        return commands.size();
    }

    @Override
    public String toString() {
        return "CommandSet{" +
                "setId='" + setId + '\'' +
                ", setName='" + setName + '\'' +
                ", commands=" + commands.size() +
                '}';
    }

    // JSON serialization helpers
    public String toJson() {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        return gson.toJson(this);
    }

    public static CommandSet fromJson(String json) {
        Gson gson = new Gson();
        return gson.fromJson(json, CommandSet.class);
    }
}
