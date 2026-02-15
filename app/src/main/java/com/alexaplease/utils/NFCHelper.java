package com.alexaplease.utils;

import android.nfc.NdefMessage;
import android.nfc.NdefRecord;

import com.alexaplease.models.NFCTagData;
import com.google.gson.Gson;

import java.nio.charset.StandardCharsets;

/**
 * Utility class for NFC operations
 * Handles NDEF message creation, parsing, and validation
 */
public class NFCHelper {

    private static final String MIME_TYPE = "application/vnd.alexaplease.command";
    private static final String EXTERNAL_TYPE_PREFIX = "alexaplease.com:command";

    /**
     * Create NDEF message from NFCTagData
     */
    public static NdefMessage createNdefMessage(NFCTagData tagData) {
        if (tagData == null) {
            throw new NullPointerException("Tag data cannot be null");
        }

        // Serialize tag data to JSON
        String json = tagData.toJsonString();
        byte[] payload = json.getBytes(StandardCharsets.UTF_8);

        // Create MIME record with JSON payload
        NdefRecord mimeRecord = NdefRecord.createMime(MIME_TYPE, payload);

        // Create application record (AAR) to launch app when tag is scanned
        NdefRecord appRecord = createApplicationRecord("com.alexaplease");

        return new NdefMessage(mimeRecord, appRecord);
    }

    /**
     * Create Android Application Record (AAR)
     */
    public static NdefRecord createApplicationRecord(String packageName) {
        if (packageName == null) {
            throw new NullPointerException("Package name cannot be null");
        }

        return NdefRecord.createApplicationRecord(packageName);
    }

    /**
     * Get MIME type used for NFC records
     */
    public static String getMimeType() {
        return MIME_TYPE;
    }

    /**
     * Get payload size in bytes
     */
    public static int getPayloadSize(NdefMessage message) {
        if (message == null) {
            return 0;
        }

        return message.toByteArray().length;
    }

    /**
     * Parse NDEF message to extract NFCTagData
     */
    public static NFCTagData parseNdefMessage(NdefMessage message) {
        if (message == null) {
            return null;
        }

        try {
            NdefRecord[] records = message.getRecords();
            if (records.length == 0) {
                return null;
            }

            // Find MIME record with our data
            for (NdefRecord record : records) {
                if (record.getTnf() == NdefRecord.TNF_MIME_MEDIA) {
                    String mimeType = new String(record.getType(), StandardCharsets.US_ASCII);
                    if (MIME_TYPE.equals(mimeType)) {
                        // Parse JSON payload
                        String json = new String(record.getPayload(), StandardCharsets.UTF_8);
                        return NFCTagData.fromJsonString(json);
                    }
                }
            }

            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Validate if message fits within tag capacity
     */
    public static boolean validateTagCapacity(NdefMessage message, int tagCapacity) {
        if (message == null) {
            return false;
        }

        int messageSize = getPayloadSize(message);
        return messageSize <= tagCapacity;
    }

    /**
     * Format external type for NDEF records
     */
    public static String formatExternalType(String domain, String type) {
        // Remove .com from domain if present
        String cleanDomain = domain.replace(".com", "").replace(".", "");
        return cleanDomain + ":" + type;
    }
}
