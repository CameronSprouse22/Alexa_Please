package com.alexaplease.repository;

import android.content.Context;

import com.alexaplease.models.Command;
import com.alexaplease.models.CommandSet;
import com.alexaplease.services.StorageService;

import java.util.List;

/**
 * Repository for managing CommandSet operations
 * Provides high-level interface to StorageService
 */
public class CommandRepository {
    private final StorageService storageService;

    public CommandRepository(Context context) {
        this.storageService = new StorageService(context);
    }

    /**
     * Get a CommandSet by ID
     */
    public CommandSet getCommandSet(String setId) {
        return storageService.loadCommandSet(setId);
    }

    /**
     * Save a CommandSet
     */
    public boolean saveCommandSet(CommandSet commandSet) {
        return storageService.saveCommandSet(commandSet);
    }

    /**
     * Delete a CommandSet
     */
    public boolean deleteCommandSet(String setId) {
        return storageService.deleteCommandSet(setId);
    }

    /**
     * Check if a CommandSet exists
     */
    public boolean commandSetExists(String setId) {
        return storageService.commandSetExists(setId);
    }

    /**
     * List all CommandSet IDs
     */
    public String[] listCommandSets() {
        return storageService.listCommandSets();
    }

    /**
     * Get a specific command from a CommandSet by nickname
     */
    public Command getCommand(String setId, String nickname) {
        CommandSet commandSet = getCommandSet(setId);
        if (commandSet == null) {
            return null;
        }
        return commandSet.getCommandByNickname(nickname);
    }

    /**
     * Add a command to a CommandSet
     */
    public boolean addCommand(String setId, Command command) {
        CommandSet commandSet = getCommandSet(setId);
        if (commandSet == null) {
            return false;
        }

        try {
            commandSet.addCommand(command);
            return saveCommandSet(commandSet);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Update a command in a CommandSet
     */
    public boolean updateCommand(String setId, Command updatedCommand) {
        CommandSet commandSet = getCommandSet(setId);
        if (commandSet == null) {
            return false;
        }

        // Find and update the command
        List<Command> commands = commandSet.getCommands();
        for (int i = 0; i < commands.size(); i++) {
            if (commands.get(i).getId().equals(updatedCommand.getId())) {
                commandSet.removeCommand(commands.get(i));
                commandSet.addCommand(updatedCommand);
                return saveCommandSet(commandSet);
            }
        }

        return false;
    }

    /**
     * Delete a command from a CommandSet
     */
    public boolean deleteCommand(String setId, String commandId) {
        CommandSet commandSet = getCommandSet(setId);
        if (commandSet == null) {
            return false;
        }

        List<Command> commands = commandSet.getCommands();
        for (Command command : commands) {
            if (command.getId().equals(commandId)) {
                commandSet.removeCommand(command);
                return saveCommandSet(commandSet);
            }
        }

        return false;
    }

    /**
     * Get all active commands from a CommandSet
     */
    public List<Command> getActiveCommands(String setId) {
        CommandSet commandSet = getCommandSet(setId);
        if (commandSet == null) {
            return null;
        }
        return commandSet.getActiveCommands();
    }
}
