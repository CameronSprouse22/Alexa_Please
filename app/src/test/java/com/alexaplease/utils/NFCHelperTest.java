package com.alexaplease.utils;

import android.nfc.NdefMessage;
import android.nfc.NdefRecord;

import com.alexaplease.models.NFCTagData;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.*;

/**
 * Unit tests for NFCHelper utility
 * Testing: NDEF serialization, payload formatting, size validation
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class NFCHelperTest {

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
    public void testCreateNdefMessage() {
        NdefMessage message = NFCHelper.createNdefMessage(validTagData);
        
        assertNotNull("NDEF message should not be null", message);
        NdefRecord[] records = message.getRecords();
        assertTrue("Should have at least 1 record", records.length >= 1);
    }

    @Test
    public void testCreateNdefMessage_NullData() {
        try {
            NFCHelper.createNdefMessage(null);
            fail("Should throw exception for null data");
        } catch (NullPointerException e) {
            // Expected
        }
    }

    @Test
    public void testCreateApplicationRecord() {
        NdefRecord record = NFCHelper.createApplicationRecord("com.alexaplease");
        
        assertNotNull("Application record should not be null", record);
        assertEquals("Should be external type", NdefRecord.TNF_EXTERNAL_TYPE, record.getTnf());
    }

    @Test
    public void testCreateApplicationRecord_NullPackage() {
        try {
            NFCHelper.createApplicationRecord(null);
            fail("Should throw exception for null package");
        } catch (NullPointerException e) {
            // Expected
        }
    }

    @Test
    public void testGetPayloadSize() {
        NdefMessage message = NFCHelper.createNdefMessage(validTagData);
        
        int size = NFCHelper.getPayloadSize(message);
        
        assertTrue("Payload size should be greater than 0", size > 0);
        assertTrue("Payload size should be less than 500 bytes for typical tags", size < 500);
    }

    @Test
    public void testGetPayloadSize_NullMessage() {
        int size = NFCHelper.getPayloadSize(null);
        
        assertEquals("Null message should return 0 size", 0, size);
    }

    @Test
    public void testParseNdefMessage() {
        NdefMessage message = NFCHelper.createNdefMessage(validTagData);
        
        NFCTagData parsed = NFCHelper.parseNdefMessage(message);
        
        assertNotNull("Parsed data should not be null", parsed);
        assertEquals("Version should match", validTagData.getVersion(), parsed.getVersion());
        assertEquals("AppId should match", validTagData.getAppId(), parsed.getAppId());
        assertEquals("Nickname should match", validTagData.getNickname(), parsed.getNickname());
        assertEquals("Command should match", validTagData.getCommand(), parsed.getCommand());
    }

    @Test
    public void testParseNdefMessage_Null() {
        NFCTagData parsed = NFCHelper.parseNdefMessage(null);
        
        assertNull("Null message should return null data", parsed);
    }

    @Test
    public void testParseNdefMessage_InvalidFormat() {
        // Create message with invalid payload
        NdefRecord invalidRecord = NdefRecord.createTextRecord("en", "Invalid data");
        NdefMessage invalidMessage = new NdefMessage(invalidRecord);
        
        NFCTagData parsed = NFCHelper.parseNdefMessage(invalidMessage);
        
        assertNull("Invalid message should return null", parsed);
    }

    @Test
    public void testValidateTagCapacity() {
        NdefMessage message = NFCHelper.createNdefMessage(validTagData);
        
        boolean valid = NFCHelper.validateTagCapacity(message, 1024);
        
        assertTrue("Message should fit in 1024 byte tag", valid);
    }

    @Test
    public void testValidateTagCapacity_TooSmall() {
        NdefMessage message = NFCHelper.createNdefMessage(validTagData);
        
        boolean valid = NFCHelper.validateTagCapacity(message, 10);
        
        assertFalse("Message should not fit in 10 byte tag", valid);
    }

    @Test
    public void testValidateTagCapacity_NullMessage() {
        boolean valid = NFCHelper.validateTagCapacity(null, 1024);
        
        assertFalse("Null message should be invalid", valid);
    }

    @Test
    public void testMimeType() {
        String mimeType = NFCHelper.getMimeType();
        
        assertNotNull("MIME type should not be null", mimeType);
        assertEquals("Should use correct MIME type", "application/vnd.alexaplease.command", mimeType);
    }

    @Test
    public void testFormatExternalType() {
        String formatted = NFCHelper.formatExternalType("com.alexaplease", "command");
        
        assertNotNull("Formatted type should not be null", formatted);
        assertTrue("Should contain package name", formatted.contains("alexaplease"));
        assertTrue("Should contain type name", formatted.contains("command"));
    }
}
