package com.alexaplease.models;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;
import java.util.TimeZone;
import java.util.regex.Pattern;

/**
 * Represents a single Alexa command configuration with a user-friendly nickname
 */
public class Command implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final Pattern ID_PATTERN = Pattern.compile("^cmd_[0-9a-zA-Z_]+$");
    private static final Pattern ALEXA_COMMAND_PATTERN = Pattern.compile("^(?i)alexa[,\\s].*");
    private static final int MAX_NICKNAME_LENGTH = 50;
    private static final int MIN_COMMAND_LENGTH = 10;
    private static final int MAX_COMMAND_LENGTH = 500;

    private final String id;
    private String nickname;
    private String alexaCommandText;
    private final String commandSetId;
    private final String createdDate;
    private String modifiedDate;
    private boolean isActive;

    public Command(String id, String nickname, String alexaCommandText, String commandSetId,
                   String createdDate, String modifiedDate, boolean isActive) {
        // Validate ID pattern
        if (id == null || !ID_PATTERN.matcher(id).matches()) {
            throw new IllegalArgumentException("ID must match pattern cmd_[0-9a-zA-Z_]+");
        }

        // Validate nickname
        if (nickname == null || nickname.trim().isEmpty()) {
            throw new IllegalArgumentException("Nickname cannot be empty");
        }
        if (nickname.length() > MAX_NICKNAME_LENGTH) {
            throw new IllegalArgumentException("Nickname must be 50 characters or less");
        }

        // Validate command text
        if (alexaCommandText == null || alexaCommandText.trim().isEmpty()) {
            throw new IllegalArgumentException("Command text cannot be empty");
        }
        if (!ALEXA_COMMAND_PATTERN.matcher(alexaCommandText).matches()) {
            throw new IllegalArgumentException("Command must start with 'Alexa'");
        }
        if (alexaCommandText.length() < MIN_COMMAND_LENGTH || alexaCommandText.length() > MAX_COMMAND_LENGTH) {
            throw new IllegalArgumentException("Command text must be between 10 and 500 characters");
        }

        this.id = id;
        this.nickname = nickname;
        this.alexaCommandText = alexaCommandText;
        this.commandSetId = commandSetId;
        this.createdDate = createdDate;
        this.modifiedDate = modifiedDate;
        this.isActive = isActive;
    }

    // Getters
    public String getId() { return id; }
    public String getNickname() { return nickname; }
    public String getAlexaCommandText() { return alexaCommandText; }
    public String getCommandSetId() { return commandSetId; }
    public String getCreatedDate() { return createdDate; }
    public String getModifiedDate() { return modifiedDate; }
    public boolean isActive() { return isActive; }

    // Setters
    public void setNickname(String nickname) {
        if (nickname == null || nickname.trim().isEmpty()) {
            throw new IllegalArgumentException("Nickname cannot be empty");
        }
        if (nickname.length() > MAX_NICKNAME_LENGTH) {
            throw new IllegalArgumentException("Nickname must be 50 characters or less");
        }
        this.nickname = nickname;
    }

    public void setAlexaCommandText(String alexaCommandText) {
        if (alexaCommandText == null || alexaCommandText.trim().isEmpty()) {
            throw new IllegalArgumentException("Command text cannot be empty");
        }
        if (!ALEXA_COMMAND_PATTERN.matcher(alexaCommandText).matches()) {
            throw new IllegalArgumentException("Command must start with 'Alexa'");
        }
        if (alexaCommandText.length() < MIN_COMMAND_LENGTH || alexaCommandText.length() > MAX_COMMAND_LENGTH) {
            throw new IllegalArgumentException("Command text must be between 10 and 500 characters");
        }
        this.alexaCommandText = alexaCommandText;
    }

    public void setActive(boolean active) {
        this.isActive = active;
    }

    public void updateModifiedDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        this.modifiedDate = sdf.format(new Date());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Command command = (Command) o;
        return Objects.equals(id, command.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Command{" +
                "id='" + id + '\'' +
                ", nickname='" + nickname + '\'' +
                ", isActive=" + isActive +
                '}';
    }

    // JSON serialization helpers
    public String toJson() {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        return gson.toJson(this);
    }

    public static Command fromJson(String json) {
        Gson gson = new Gson();
        return gson.fromJson(json, Command.class);
    }
}
