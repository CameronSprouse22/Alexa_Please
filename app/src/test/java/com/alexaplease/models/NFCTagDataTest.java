package com.alexaplease.models;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for NFCTagData model
 * Testing: NDEF payload formatting, JSON serialization, validation
 */
public class NFCTagDataTest {

    private NFCTagData validTagData;

    @Before
    public void setUp() {
        validTagData = new NFCTagData(
            "1.0",
            "com.alexaplease",
            "Lights",
            "Alexa, lights off",
            "2026-02-14T00:00:00Z"
        );
    }

    @Test
    public void testNFCTagDataCreation() {
        assertNotNull("NFCTagData should not be null", validTagData);
        assertEquals("1.0", validTagData.getVersion());
        assertEquals("com.alexaplease", validTagData.getAppId());
        assertEquals("Lights", validTagData.getNickname());
        assertEquals("Alexa, lights off", validTagData.getCommand());
    }

    @Test
    public void testToJsonString() {
        String json = validTagData.toJsonString();
        
        assertNotNull("JSON string should not be null", json);
        assertTrue("JSON should contain version", json.contains("\"version\""));
        assertTrue("JSON should contain appId", json.contains("\"appId\""));
        assertTrue("JSON should contain nickname", json.contains("Lights"));
        assertTrue("JSON should contain command", json.contains("Alexa"));
    }

    @Test
    public void testFromJsonString() {
        String json = validTagData.toJsonString();
        NFCTagData deserialized = NFCTagData.fromJsonString(json);

        assertNotNull("Deserialized object should not be null", deserialized);
        assertEquals(validTagData.getNickname(), deserialized.getNickname());
        assertEquals(validTagData.getCommand(), deserialized.getCommand());
        assertEquals(validTagData.getAppId(), deserialized.getAppId());
    }

    @Test
    public void testRoundTripSerialization() {
        String json = validTagData.toJsonString();
        NFCTagData deserialized = NFCTagData.fromJsonString(json);
        String json2 = deserialized.toJsonString();

        assertEquals("Round-trip serialization should produce same JSON", json, json2);
    }

    @Test
    public void testPayloadSizeValidation() {
        // NFC tags should support at least 144 bytes
        String json = validTagData.toJsonString();
        int size = json.getBytes().length;

        assertTrue("Payload should be less than 144 bytes for basic tags", size < 144);
    }

    @Test
    public void testVersionValidation_Empty() {
        try {
            new NFCTagData("", "com.alexaplease", "Test", "Alexa, test",
                "2026-02-14T00:00:00Z");
            fail("Should throw exception for empty version");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("version"));
        }
    }

    @Test
    public void testAppIdValidation_Empty() {
        try {
            new NFCTagData("1.0", "", "Test", "Alexa, test",
                "2026-02-14T00:00:00Z");
            fail("Should throw exception for empty appId");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("appId"));
        }
    }

    @Test
    public void testNicknameValidation_Empty() {
        try {
            new NFCTagData("1.0", "com.alexaplease", "", "Alexa, test",
                "2026-02-14T00:00:00Z");
            fail("Should throw exception for empty nickname");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("nickname"));
        }
    }

    @Test
    public void testCommandValidation_Empty() {
        try {
            new NFCTagData("1.0", "com.alexaplease", "Test", "",
                "2026-02-14T00:00:00Z");
            fail("Should throw exception for empty command");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("command"));
        }
    }

    @Test
    public void testCommandValidation_MustStartWithAlexa() {
        try {
            new NFCTagData("1.0", "com.alexaplease", "Test", "Turn off lights",
                "2026-02-14T00:00:00Z");
            fail("Should throw exception for command not starting with 'Alexa'");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Alexa"));
        }
    }

    @Test
    public void testFromJsonString_InvalidJson() {
        try {
            NFCTagData.fromJsonString("invalid json");
            fail("Should throw exception for invalid JSON");
        } catch (Exception e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testFromJsonString_MissingFields() {
        String incompleteJson = "{\"version\":\"1.0\"}";
        try {
            NFCTagData.fromJsonString(incompleteJson);
            fail("Should throw exception for missing required fields");
        } catch (Exception e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testEquality() {
        NFCTagData tag1 = new NFCTagData("1.0", "com.alexaplease", "Test",
            "Alexa, test", "2026-02-14T00:00:00Z");
        NFCTagData tag2 = new NFCTagData("1.0", "com.alexaplease", "Test",
            "Alexa, test", "2026-02-14T00:00:00Z");

        assertEquals("Tags with same data should be equal", tag1, tag2);
    }

    @Test
    public void testLargePayloadHandling() {
        // Test with maximum length command text (500 chars)
        String longCommand = "Alexa, " + "test ".repeat(99);
        
        NFCTagData largeTag = new NFCTagData("1.0", "com.alexaplease",
            "Long Command", longCommand, "2026-02-14T00:00:00Z");
        
        String json = largeTag.toJsonString();
        assertTrue("Should handle large payloads", json.length() > 400);
        
        NFCTagData deserialized = NFCTagData.fromJsonString(json);
        assertEquals(longCommand, deserialized.getCommand());
    }
}
