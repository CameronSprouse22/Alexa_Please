package com.alexaplease.services;

import android.content.Context;
import android.nfc.NdefMessage;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.nfc.tech.Ndef;
import android.nfc.tech.NdefFormatable;

import com.alexaplease.models.NFCTagData;
import com.alexaplease.utils.NFCHelper;

import java.io.IOException;

/**
 * Service for NFC tag operations
 * Handles writing and reading NDEF messages
 */
public class NFCService {

    private Context context;
    private NfcAdapter nfcAdapter;
    private String lastError;

    public NFCService(Context context) {
        this.context = context.getApplicationContext();
        this.nfcAdapter = NfcAdapter.getDefaultAdapter(this.context);
        this.lastError = null;
    }

    /**
     * Check if NFC is available on this device
     */
    public boolean isNfcAvailable() {
        return nfcAdapter != null;
    }

    /**
     * Check if NFC is enabled
     */
    public boolean isNfcEnabled() {
        return nfcAdapter != null && nfcAdapter.isEnabled();
    }

    /**
     * Create NDEF message from tag data
     */
    public NdefMessage createNdefMessage(NFCTagData tagData) {
        if (tagData == null) {
            throw new NullPointerException("Tag data cannot be null");
        }

        return NFCHelper.createNdefMessage(tagData);
    }

    /**
     * Write tag data to NFC tag
     */
    public boolean writeTag(Tag tag, NFCTagData tagData) {
        lastError = null;

        if (tag == null) {
            lastError = "Tag is null";
            return false;
        }

        if (tagData == null) {
            lastError = "Tag data is null";
            return false;
        }

        try {
            // Create NDEF message
            NdefMessage message = createNdefMessage(tagData);

            // Try writing with Ndef technology
            Ndef ndef = Ndef.get(tag);
            if (ndef != null) {
                return writeNdefTag(ndef, message);
            }

            // Try formatting as NDEF if not already formatted
            NdefFormatable formatable = NdefFormatable.get(tag);
            if (formatable != null) {
                return formatAndWriteTag(formatable, message);
            }

            lastError = "Tag is not NDEF compatible";
            return false;

        } catch (Exception e) {
            lastError = "Write error: " + e.getMessage();
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Write to NDEF-formatted tag
     */
    private boolean writeNdefTag(Ndef ndef, NdefMessage message) {
        try {
            if (!ndef.isConnected()) {
                ndef.connect();
            }

            // Check if tag is writable
            if (!ndef.isWritable()) {
                lastError = "Tag is read-only";
                ndef.close();
                return false;
            }

            // Check if message fits on tag
            int messageSize = message.toByteArray().length;
            int tagCapacity = ndef.getMaxSize();
            if (messageSize > tagCapacity) {
                lastError = String.format("Message too large (%d bytes) for tag (%d bytes)", 
                    messageSize, tagCapacity);
                ndef.close();
                return false;
            }

            // Write message
            ndef.writeNdefMessage(message);
            ndef.close();

            return true;

        } catch (IOException e) {
            lastError = "I/O error: " + e.getMessage();
            e.printStackTrace();
            return false;
        } catch (Exception e) {
            lastError = "Write error: " + e.getMessage();
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Format and write to unformatted tag
     */
    private boolean formatAndWriteTag(NdefFormatable formatable, NdefMessage message) {
        try {
            formatable.connect();
            formatable.format(message);
            formatable.close();

            return true;

        } catch (IOException e) {
            lastError = "Format error: " + e.getMessage();
            e.printStackTrace();
            return false;
        } catch (Exception e) {
            lastError = "Format error: " + e.getMessage();
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Read NDEF message from tag
     */
    public NFCTagData readTag(Tag tag) {
        lastError = null;

        if (tag == null) {
            lastError = "Tag is null";
            return null;
        }

        try {
            Ndef ndef = Ndef.get(tag);
            if (ndef == null) {
                lastError = "Tag is not NDEF formatted";
                return null;
            }

            if (!ndef.isConnected()) {
                ndef.connect();
            }

            NdefMessage message = ndef.getNdefMessage();
            ndef.close();

            if (message == null) {
                lastError = "No NDEF message on tag";
                return null;
            }

            return NFCHelper.parseNdefMessage(message);

        } catch (IOException e) {
            lastError = "Read error: " + e.getMessage();
            e.printStackTrace();
            return null;
        } catch (Exception e) {
            lastError = "Read error: " + e.getMessage();
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Get last error message
     */
    public String getLastError() {
        return lastError;
    }

    /**
     * Get NFC adapter
     */
    public NfcAdapter getNfcAdapter() {
        return nfcAdapter;
    }
}
