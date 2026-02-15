package com.alexaplease.models;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for AppSettings model
 * Testing: singleton pattern, settings persistence, defaults
 */
public class AppSettingsTest {

    private AppSettings settings;

    @Before
    public void setUp() {
        settings = new AppSettings();
    }

    @Test
    public void testAppSettingsCreation() {
        assertNotNull("AppSettings should not be null", settings);
    }

    @Test
    public void testDefaultValues() {
        assertEquals("Never", settings.getLastExportDate());
        assertEquals("Never", settings.getLastImportDate());
        assertEquals("set_default", settings.getCurrentSetId());
        assertTrue("NFC should be enabled by default", settings.isNfcEnabled());
    }

    @Test
    public void testSetLastExportDate() {
        String date = "2026-02-14T10:00:00Z";
        settings.setLastExportDate(date);
        assertEquals(date, settings.getLastExportDate());
    }

    @Test
    public void testSetLastImportDate() {
        String date = "2026-02-14T10:00:00Z";
        settings.setLastImportDate(date);
        assertEquals(date, settings.getLastImportDate());
    }

    @Test
    public void testSetCurrentSetId() {
        settings.setCurrentSetId("set_custom");
        assertEquals("set_custom", settings.getCurrentSetId());
    }

    @Test
    public void testSetNfcEnabled() {
        settings.setNfcEnabled(false);
        assertFalse(settings.isNfcEnabled());
        
        settings.setNfcEnabled(true);
        assertTrue(settings.isNfcEnabled());
    }

    @Test
    public void testSetSoundEnabled() {
        settings.setSoundEnabled(false);
        assertFalse(settings.isSoundEnabled());
        
        settings.setSoundEnabled(true);
        assertTrue(settings.isSoundEnabled());
    }

    @Test
    public void testToJsonString() {
        settings.setLastExportDate("2026-02-14T10:00:00Z");
        settings.setNfcEnabled(true);
        
        String json = settings.toJsonString();
        
        assertNotNull("JSON string should not be null", json);
        assertTrue("JSON should contain lastExportDate", json.contains("lastExportDate"));
        assertTrue("JSON should contain nfcEnabled", json.contains("nfcEnabled"));
    }

    @Test
    public void testFromJsonString() {
        settings.setLastExportDate("2026-02-14T10:00:00Z");
        settings.setLastImportDate("2026-02-14T11:00:00Z");
        settings.setNfcEnabled(false);
        settings.setSoundEnabled(false);
        
        String json = settings.toJsonString();
        AppSettings deserialized = AppSettings.fromJsonString(json);

        assertNotNull("Deserialized settings should not be null", deserialized);
        assertEquals("2026-02-14T10:00:00Z", deserialized.getLastExportDate());
        assertEquals("2026-02-14T11:00:00Z", deserialized.getLastImportDate());
        assertFalse(deserialized.isNfcEnabled());
        assertFalse(deserialized.isSoundEnabled());
    }

    @Test
    public void testRoundTripSerialization() {
        settings.setLastExportDate("2026-02-14T10:00:00Z");
        settings.setCurrentSetId("set_test");
        
        String json = settings.toJsonString();
        AppSettings deserialized = AppSettings.fromJsonString(json);
        String json2 = deserialized.toJsonString();

        assertEquals("Round-trip serialization should produce same JSON", json, json2);
    }

    @Test
    public void testFromJsonString_InvalidJson() {
        try {
            AppSettings.fromJsonString("invalid json");
            fail("Should throw exception for invalid JSON");
        } catch (Exception e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testFromJsonString_PartialData() {
        // Should handle partial data gracefully with defaults
        String partialJson = "{\"lastExportDate\":\"2026-02-14T10:00:00Z\"}";
        AppSettings deserialized = AppSettings.fromJsonString(partialJson);

        assertNotNull(deserialized);
        assertEquals("2026-02-14T10:00:00Z", deserialized.getLastExportDate());
        // Other fields should have defaults
        assertEquals("Never", deserialized.getLastImportDate());
    }

    @Test
    public void testSetCurrentSetId_Validation() {
        try {
            settings.setCurrentSetId("");
            fail("Should throw exception for empty setId");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("setId"));
        }
    }

    @Test
    public void testSetCurrentSetId_Null() {
        try {
            settings.setCurrentSetId(null);
            fail("Should throw exception for null setId");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("setId"));
        }
    }

    @Test
    public void testReset() {
        settings.setLastExportDate("2026-02-14T10:00:00Z");
        settings.setNfcEnabled(false);
        
        settings.reset();
        
        assertEquals("Never", settings.getLastExportDate());
        assertEquals("Never", settings.getLastImportDate());
        assertTrue(settings.isNfcEnabled());
    }
}
