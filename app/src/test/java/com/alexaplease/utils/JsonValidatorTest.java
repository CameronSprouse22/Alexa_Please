package com.alexaplease.utils;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for JsonValidator utility
 * Testing: JSON schema validation, format checking
 */
public class JsonValidatorTest {

    private JsonValidator validator;

    @Before
    public void setUp() {
        validator = new JsonValidator();
    }

    @Test
    public void testValidCommandSetJson() {
        String validJson = "{"
            + "\"setId\":\"set_default\","
            + "\"setName\":\"Default Commands\","
            + "\"description\":\"Test set\","
            + "\"createdDate\":\"2026-02-14T00:00:00Z\","
            + "\"modifiedDate\":\"2026-02-14T00:00:00Z\","
            + "\"commands\":[]"
            + "}";

        assertTrue("Valid JSON should pass validation", validator.isValidCommandSetJson(validJson));
    }

    @Test
    public void testInvalidJson_Malformed() {
        String invalidJson = "{invalid json}";
        assertFalse("Malformed JSON should fail validation", validator.isValidCommandSetJson(invalidJson));
    }

    @Test
    public void testInvalidJson_MissingRequiredFields() {
        String incompleteJson = "{\"setId\":\"set_test\"}";
        assertFalse("JSON missing required fields should fail", validator.isValidCommandSetJson(incompleteJson));
    }

    @Test
    public void testValidCommandJson() {
        String validJson = "{"
            + "\"id\":\"cmd_001\","
            + "\"nickname\":\"Test\","
            + "\"alexaCommandText\":\"Alexa, test\","
            + "\"commandSetId\":\"set_default\","
            + "\"createdDate\":\"2026-02-14T00:00:00Z\","
            + "\"modifiedDate\":\"2026-02-14T00:00:00Z\","
            + "\"isActive\":true"
            + "}";

        assertTrue("Valid command JSON should pass", validator.isValidCommandJson(validJson));
    }

    @Test
    public void testValidateNicknameLength() {
        assertTrue(validator.isValidNickname("Test"));
        assertTrue(validator.isValidNickname("A".repeat(50)));
        assertFalse("Nickname > 50 chars should fail", validator.isValidNickname("A".repeat(51)));
        assertFalse("Empty nickname should fail", validator.isValidNickname(""));
        assertFalse("Null nickname should fail", validator.isValidNickname(null));
    }

    @Test
    public void testValidateCommandText() {
        assertTrue(validator.isValidCommandText("Alexa, turn on lights"));
        assertTrue(validator.isValidCommandText("ALEXA, test"));
        assertTrue(validator.isValidCommandText("alexa, test"));
        
        assertFalse("Command not starting with Alexa should fail",
            validator.isValidCommandText("Turn on lights"));
        assertFalse("Empty command should fail", validator.isValidCommandText(""));
        assertFalse("Null command should fail", validator.isValidCommandText(null));
    }

    @Test
    public void testValidateCommandTextLength() {
        String shortCommand = "Alexa, test";
        String longCommand = "Alexa, " + "test ".repeat(98); // ~497 chars
        String tooLongCommand = "Alexa, " + "test ".repeat(150); // > 500 chars

        assertTrue(validator.isValidCommandText(shortCommand));
        assertTrue(validator.isValidCommandText(longCommand));
        assertFalse("Command > 500 chars should fail", validator.isValidCommandText(tooLongCommand));
    }

    @Test
    public void testValidateIdPattern() {
        assertTrue(validator.isValidCommandId("cmd_1708012800_001"));
        assertTrue(validator.isValidCommandId("cmd_123_abc"));
        
        assertFalse("Invalid ID pattern should fail", validator.isValidCommandId("invalid_id"));
        assertFalse("Empty ID should fail", validator.isValidCommandId(""));
        assertFalse("Null ID should fail", validator.isValidCommandId(null));
    }

    @Test
    public void testValidateSetIdPattern() {
        assertTrue(validator.isValidSetId("set_default"));
        assertTrue(validator.isValidSetId("set_my_commands"));
        
        assertFalse("Invalid setId pattern should fail", validator.isValidSetId("invalid set"));
        assertFalse("Empty setId should fail", validator.isValidSetId(""));
        assertFalse("Null setId should fail", validator.isValidSetId(null));
    }

    @Test
    public void testValidateIso8601Date() {
        assertTrue(validator.isValidIso8601Date("2026-02-14T00:00:00Z"));
        assertTrue(validator.isValidIso8601Date("2026-02-14T10:30:45.123Z"));
        
        assertFalse("Invalid date format should fail", validator.isValidIso8601Date("2026-02-14"));
        assertFalse("Empty date should fail", validator.isValidIso8601Date(""));
        assertFalse("Null date should fail", validator.isValidIso8601Date(null));
    }

    @Test
    public void testValidJson_WithCommands() {
        String jsonWithCommands = "{"
            + "\"setId\":\"set_default\","
            + "\"setName\":\"Default\","
            + "\"description\":\"Test\","
            + "\"createdDate\":\"2026-02-14T00:00:00Z\","
            + "\"modifiedDate\":\"2026-02-14T00:00:00Z\","
            + "\"commands\":["
            + "  {"
            + "    \"id\":\"cmd_001\","
            + "    \"nickname\":\"Test\","
            + "    \"alexaCommandText\":\"Alexa, test\","
            + "    \"commandSetId\":\"set_default\","
            + "    \"createdDate\":\"2026-02-14T00:00:00Z\","
            + "    \"modifiedDate\":\"2026-02-14T00:00:00Z\","
            + "    \"isActive\":true"
            + "  }"
            + "]"
            + "}";

        assertTrue("JSON with nested commands should pass", validator.isValidCommandSetJson(jsonWithCommands));
    }

    @Test
    public void testGetValidationErrors() {
        String invalidJson = "{\"setId\":\"invalid id\"}";
        validator.isValidCommandSetJson(invalidJson);
        
        String errors = validator.getLastValidationErrors();
        assertNotNull("Should have validation errors", errors);
        assertFalse("Errors should not be empty", errors.isEmpty());
    }
}
