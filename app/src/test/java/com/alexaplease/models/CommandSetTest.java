package com.alexaplease.models;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for CommandSet model
 * Testing: adding commands, uniqueness validation, retrieval
 */
public class CommandSetTest {

    private CommandSet commandSet;
    private Command command1;
    private Command command2;

    @Before
    public void setUp() {
        commandSet = new CommandSet(
            "set_default",
            "Default Commands",
            "Test command set",
            "2026-02-14T00:00:00Z",
            "2026-02-14T00:00:00Z"
        );

        command1 = new Command(
            "cmd_001",
            "Lights Off",
            "Alexa, turn off lights",
            "set_default",
            "2026-02-14T00:00:00Z",
            "2026-02-14T00:00:00Z",
            true
        );

        command2 = new Command(
            "cmd_002",
            "Lights On",
            "Alexa, turn on lights",
            "set_default",
            "2026-02-14T00:00:00Z",
            "2026-02-14T00:00:00Z",
            true
        );
    }

    @Test
    public void testCommandSetCreation() {
        assertNotNull("CommandSet should not be null", commandSet);
        assertEquals("set_default", commandSet.getSetId());
        assertEquals("Default Commands", commandSet.getSetName());
        assertEquals("Test command set", commandSet.getDescription());
        assertEquals(0, commandSet.getCommands().size());
    }

    @Test
    public void testAddCommand() {
        commandSet.addCommand(command1);
        assertEquals(1, commandSet.getCommands().size());
        assertTrue(commandSet.getCommands().contains(command1));
    }

    @Test
    public void testAddMultipleCommands() {
        commandSet.addCommand(command1);
        commandSet.addCommand(command2);
        assertEquals(2, commandSet.getCommands().size());
    }

    @Test
    public void testDuplicateNickname_ShouldThrowException() {
        commandSet.addCommand(command1);
        
        Command duplicateNickname = new Command(
            "cmd_003",
            "Lights Off", // Same nickname as command1
            "Alexa, test",
            "set_default",
            "2026-02-14T00:00:00Z",
            "2026-02-14T00:00:00Z",
            true
        );

        try {
            commandSet.addCommand(duplicateNickname);
            fail("Should throw exception for duplicate nickname");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("duplicate") || e.getMessage().contains("exists"));
        }
    }

    @Test
    public void testGetCommandByNickname() {
        commandSet.addCommand(command1);
        commandSet.addCommand(command2);

        Command found = commandSet.getCommandByNickname("Lights Off");
        assertNotNull(found);
        assertEquals(command1, found);
    }

    @Test
    public void testGetCommandByNickname_CaseInsensitive() {
        commandSet.addCommand(command1);

        Command found = commandSet.getCommandByNickname("lights off");
        assertNotNull("Should find command with case-insensitive search", found);
    }

    @Test
    public void testGetCommandByNickname_NotFound() {
        Command found = commandSet.getCommandByNickname("Nonexistent");
        assertNull("Should return null for nonexistent nickname", found);
    }

    @Test
    public void testRemoveCommand() {
        commandSet.addCommand(command1);
        commandSet.addCommand(command2);
        
        commandSet.removeCommand(command1);
        assertEquals(1, commandSet.getCommands().size());
        assertFalse(commandSet.getCommands().contains(command1));
    }

    @Test
    public void testSetIdValidation_Pattern() {
        try {
            new CommandSet("invalid id", "Name", "Desc",
                "2026-02-14T00:00:00Z", "2026-02-14T00:00:00Z");
            fail("Should throw exception for invalid setId pattern");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("setId"));
        }
    }

    @Test
    public void testSetNameValidation_Empty() {
        try {
            new CommandSet("set_test", "", "Desc",
                "2026-02-14T00:00:00Z", "2026-02-14T00:00:00Z");
            fail("Should throw exception for empty set name");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("name"));
        }
    }

    @Test
    public void testGetActiveCommandsOnly() {
        command1.setActive(true);
        command2.setActive(false);
        
        commandSet.addCommand(command1);
        commandSet.addCommand(command2);

        List<Command> activeCommands = commandSet.getActiveCommands();
        assertEquals(1, activeCommands.size());
        assertTrue(activeCommands.contains(command1));
        assertFalse(activeCommands.contains(command2));
    }

    @Test
    public void testCommandSetSize() {
        assertEquals(0, commandSet.size());
        commandSet.addCommand(command1);
        assertEquals(1, commandSet.size());
        commandSet.addCommand(command2);
        assertEquals(2, commandSet.size());
    }
}
