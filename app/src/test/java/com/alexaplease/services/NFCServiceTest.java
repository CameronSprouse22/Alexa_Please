package com.alexaplease.services;

import android.nfc.NdefMessage;
import android.nfc.NdefRecord;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.nfc.tech.Ndef;

import com.alexaplease.models.NFCTagData;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for NFCService
 * Testing: NDEF message creation, tag writing, NFC availability checks
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class NFCServiceTest {

    @Mock
    private NfcAdapter mockNfcAdapter;

    @Mock
    private Tag mockTag;

    @Mock
    private Ndef mockNdef;

    private NFCService nfcService;
    private NFCTagData testTagData;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        
        testTagData = new NFCTagData(
            "1.0",
            "com.alexaplease",
            "Test Command",
            "Alexa, test command",
            "2026-02-14T00:00:00Z"
        );
    }

    @Test
    public void testCreateNdefMessage() {
        NFCService service = new NFCService(RuntimeEnvironment.getApplication());
        
        NdefMessage message = service.createNdefMessage(testTagData);
        
        assertNotNull("NDEF message should not be null", message);
        NdefRecord[] records = message.getRecords();
        assertTrue("Should have at least one record", records.length > 0);
    }

    @Test
    public void testCreateNdefMessage_NullData() {
        NFCService service = new NFCService(RuntimeEnvironment.getApplication());
        
        try {
            service.createNdefMessage(null);
            fail("Should throw NullPointerException for null data");
        } catch (NullPointerException e) {
            // Expected
        }
    }

    @Test
    public void testIsNfcAvailable_AdapterNull() {
        NFCService service = new NFCService(RuntimeEnvironment.getApplication());
        
        // In Robolectric without NFC hardware, adapter should be null
        assertFalse("NFC should not be available in test environment", service.isNfcAvailable());
    }

    @Test
    public void testIsNfcEnabled_AdapterNull() {
        NFCService service = new NFCService(RuntimeEnvironment.getApplication());
        
        assertFalse("NFC should not be enabled in test environment", service.isNfcEnabled());
    }

    @Test
    public void testWriteTag_Success() throws Exception {
        NFCService service = new NFCService(RuntimeEnvironment.getApplication());
        
        // Mock static Ndef.get() to return our mock
        try (MockedStatic<Ndef> ndefMock = mockStatic(Ndef.class)) {
            ndefMock.when(() -> Ndef.get(mockTag)).thenReturn(mockNdef);
            
            when(mockNdef.isConnected()).thenReturn(false);
            when(mockNdef.isWritable()).thenReturn(true);
            when(mockNdef.getMaxSize()).thenReturn(1024);
            
            // Mock successful write
            doNothing().when(mockNdef).connect();
            doNothing().when(mockNdef).writeNdefMessage(any(NdefMessage.class));
            doNothing().when(mockNdef).close();
            
            boolean result = service.writeTag(mockTag, testTagData);
            
            assertTrue("Write should succeed", result);
        }
    }

    @Test
    public void testWriteTag_NullTag() {
        NFCService service = new NFCService(RuntimeEnvironment.getApplication());
        
        boolean result = service.writeTag(null, testTagData);
        
        assertFalse("Write should fail with null tag", result);
    }

    @Test
    public void testWriteTag_NullData() {
        NFCService service = new NFCService(RuntimeEnvironment.getApplication());
        
        boolean result = service.writeTag(mockTag, null);
        
        assertFalse("Write should fail with null data", result);
    }

    @Test
    public void testWriteTag_TagTooSmall() throws Exception {
        NFCService service = new NFCService(RuntimeEnvironment.getApplication());
        
        when(mockNdef.isConnected()).thenReturn(false);
        when(mockNdef.getMaxSize()).thenReturn(10); // Too small
        doNothing().when(mockNdef).connect();
        
        boolean result = service.writeTag(mockTag, testTagData);
        
        assertFalse("Write should fail if tag is too small", result);
    }

    @Test
    public void testGetLastError_NoError() {
        NFCService service = new NFCService(RuntimeEnvironment.getApplication());
        
        String error = service.getLastError();
        
        assertNull("Last error should be null initially", error);
    }

    @Test
    public void testGetLastError_AfterFailure() {
        NFCService service = new NFCService(RuntimeEnvironment.getApplication());
        
        service.writeTag(null, testTagData);
        
        String error = service.getLastError();
        assertNotNull("Last error should be set after failure", error);
    }

    @Test
    public void testNdefRecordFormat() {
        NFCService service = new NFCService(RuntimeEnvironment.getApplication());
        
        NdefMessage message = service.createNdefMessage(testTagData);
        NdefRecord[] records = message.getRecords();
        
        // First record should be application record
        assertEquals("First record should be MIME type", 
            NdefRecord.TNF_MIME_MEDIA, records[0].getTnf());
    }
}
