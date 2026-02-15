package com.alexaplease.models;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for Command model
 * Testing: validation, creation, modification, equality
 */
public class CommandTest {

    private Command validCommand;
    
    @Before
    public void setUp() {
        validCommand = new Command(
            "cmd_1708012800_001",
            "Living Room Lights Off",
            "Alexa, turn off the living room lights",
            "set_default",
            "2026-02-14T00:00:00Z",
            "2026-02-14T00:00:00Z",
            true
        );
    }

    @Test
    public void testCommandCreation() {
        assertNotNull("Command should not be null", validCommand);
        assertEquals("cmd_1708012800_001", validCommand.getId());
        assertEquals("Living Room Lights Off", validCommand.getNickname());
        assertEquals("Alexa, turn off the living room lights", validCommand.getAlexaCommandText());
        assertEquals("set_default", validCommand.getCommandSetId());
        assertTrue(validCommand.isActive());
    }

    @Test
    public void testNicknameValidation_Empty() {
        try {
            new Command("cmd_001", "", "Alexa, test", "set_default",
                "2026-02-14T00:00:00Z", "2026-02-14T00:00:00Z", true);
            fail("Should throw exception for empty nickname");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Nickname"));
        }
    }

    @Test
    public void testNicknameValidation_TooLong() {
        String longNickname = "a".repeat(51);
        try {
            new Command("cmd_001", longNickname, "Alexa, test", "set_default",
                "2026-02-14T00:00:00Z", "2026-02-14T00:00:00Z", true);
            fail("Should throw exception for nickname > 50 chars");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("50"));
        }
    }

    @Test
    public void testCommandTextValidation_Empty() {
        try {
            new Command("cmd_001", "Test", "", "set_default",
                "2026-02-14T00:00:00Z", "2026-02-14T00:00:00Z", true);
            fail("Should throw exception for empty command text");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Command text"));
        }
    }

    @Test
    public void testCommandTextValidation_MustStartWithAlexa() {
        try {
            new Command("cmd_001", "Test", "Turn off lights", "set_default",
                "2026-02-14T00:00:00Z", "2026-02-14T00:00:00Z", true);
            fail("Should throw exception for command not starting with 'Alexa'");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Alexa"));
        }
    }

    @Test
    public void testCommandTextValidation_CaseInsensitive() {
        Command cmd1 = new Command("cmd_001", "Test1", "ALEXA, test", "set_default",
            "2026-02-14T00:00:00Z", "2026-02-14T00:00:00Z", true);
        Command cmd2 = new Command("cmd_002", "Test2", "alexa, test", "set_default",
            "2026-02-14T00:00:00Z", "2026-02-14T00:00:00Z", true);
        
        assertNotNull(cmd1);
        assertNotNull(cmd2);
    }

    @Test
    public void testModifiedDateUpdate() {
        String originalModified = validCommand.getModifiedDate();
        validCommand.setNickname("New Nickname");
        validCommand.updateModifiedDate();
        
        assertNotEquals("Modified date should be updated", originalModified, validCommand.getModifiedDate());
    }

    @Test
    public void testEquality() {
        Command cmd1 = new Command("cmd_001", "Test", "Alexa, test", "set_default",
            "2026-02-14T00:00:00Z", "2026-02-14T00:00:00Z", true);
        Command cmd2 = new Command("cmd_001", "Test", "Alexa, test", "set_default",
            "2026-02-14T00:00:00Z", "2026-02-14T00:00:00Z", true);
        
        assertEquals("Commands with same ID should be equal", cmd1, cmd2);
        assertEquals("Hash codes should match", cmd1.hashCode(), cmd2.hashCode());
    }

    @Test
    public void testIdValidation_Pattern() {
        try {
            new Command("invalid_id", "Test", "Alexa, test", "set_default",
                "2026-02-14T00:00:00Z", "2026-02-14T00:00:00Z", true);
            fail("Should throw exception for invalid ID pattern");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("ID"));
        }
    }

    @Test
    public void testActiveToggle() {
        assertTrue(validCommand.isActive());
        validCommand.setActive(false);
        assertFalse(validCommand.isActive());
    }
}
