package com.alexaplease.services;

import android.content.Context;

import com.alexaplease.models.Command;
import com.alexaplease.models.CommandSet;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for ExportService
 * Testing: JSON export, file creation, validation
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class ExportServiceTest {

    private ExportService exportService;
    private Context context;
    private CommandSet testCommandSet;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        exportService = new ExportService(context);

        // Create test command set
        List<Command> commands = new ArrayList<>();
        commands.add(new Command(
            "cmd_001_test",
            "Test Command 1",
            "Alexa, test command one",
            "set_test",
            "2026-02-14T00:00:00Z",
            "2026-02-14T00:00:00Z",
            true
        ));
        commands.add(new Command(
            "cmd_002_test",
            "Test Command 2",
            "Alexa, test command two",
            "set_test",
            "2026-02-14T00:00:00Z",
            "2026-02-14T00:00:00Z",
            true
        ));

        testCommandSet = new CommandSet(
            "set_test",
            "Test Command Set",
            "Test description",
            "2026-02-14T00:00:00Z",
            "2026-02-14T00:00:00Z"
        );
        
        for (Command cmd : commands) {
            testCommandSet.addCommand(cmd);
        }
    }

    @Test
    public void testExportToJson_ValidCommandSet() {
        String json = exportService.exportToJson(testCommandSet);

        assertNotNull("Exported JSON should not be null", json);
        assertTrue("JSON should contain setId", json.contains("set_test"));
        assertTrue("JSON should contain setName", json.contains("Test Command Set"));
        assertTrue("JSON should contain commands", json.contains("Test Command 1"));
    }

    @Test
    public void testExportToJson_NullCommandSet() {
        try {
            exportService.exportToJson(null);
            fail("Should throw exception for null command set");
        } catch (IllegalArgumentException e) {
            // Expected
            assertTrue(e.getMessage().contains("Command set cannot be null"));
        }
    }

    @Test
    public void testExportToJson_EmptyCommandSet() {
        CommandSet emptySet = new CommandSet(
            "set_empty",
            "Empty Set",
            "No commands",
            "2026-02-14T00:00:00Z",
            "2026-02-14T00:00:00Z"
        );

        String json = exportService.exportToJson(emptySet);

        assertNotNull("JSON should not be null for empty set", json);
        assertTrue("JSON should contain setId", json.contains("set_empty"));
    }

    @Test
    public void testExportToFile_CreatesFile() {
        File exportDir = new File(context.getFilesDir(), "exports");
        File exportFile = new File(exportDir, "test_export.json");

        // Clean up if file exists
        if (exportFile.exists()) {
            exportFile.delete();
        }

        boolean result = exportService.exportToFile(testCommandSet, exportFile);

        assertTrue("Export should succeed", result);
        assertTrue("File should exist", exportFile.exists());
        assertTrue("File should have content", exportFile.length() > 0);

        // Clean up
        exportFile.delete();
    }

    @Test
    public void testExportToFile_NullCommandSet() {
        File exportDir = new File(context.getFilesDir(), "exports");
        exportDir.mkdirs();
        File exportFile = new File(exportDir, "test_export.json");

        boolean result = exportService.exportToFile(null, exportFile);

        assertFalse("Export should fail for null command set", result);
        assertNotNull("Error should be set", exportService.getLastError());
    }

    @Test
    public void testGetExportFileName_GeneratesValidName() {
        String fileName = exportService.getExportFileName(testCommandSet);

        assertNotNull("File name should not be null", fileName);
        assertTrue("File name should contain set name", fileName.contains("Test_Command_Set"));
        assertTrue("File name should end with .json", fileName.endsWith(".json"));
        assertTrue("File name should contain date", fileName.matches(".*\\d{8}.*"));
    }

    @Test
    public void testValidateExportSize_WithinLimit() {
        String json = exportService.exportToJson(testCommandSet);
        
        boolean isValid = exportService.validateExportSize(json);

        assertTrue("Small export should be valid", isValid);
    }

    @Test
    public void testValidateExportSize_ExceedsLimit() {
        // Create very large JSON string (>5MB)
        StringBuilder largeJson = new StringBuilder();
        for (int i = 0; i < 1000000; i++) {
            largeJson.append("test data for export size validation ");
        }

        boolean isValid = exportService.validateExportSize(largeJson.toString());

        assertFalse("Large export should be invalid", isValid);
    }

    @Test
    public void testGetLastError_AfterFailedExport() {
        File exportDir = new File(context.getFilesDir(), "exports");
        exportDir.mkdirs();
        File exportFile = new File(exportDir, "test.json");
        
        // Try to export null command set (should fail)
        exportService.exportToFile(null, exportFile);

        String error = exportService.getLastError();

        assertNotNull("Error message should be set", error);
        assertFalse("Error message should not be empty", error.isEmpty());
    }

    @Test
    public void testGetLastError_AfterSuccessfulExport() {
        File exportDir = new File(context.getFilesDir(), "exports");
        exportDir.mkdirs();
        File exportFile = new File(exportDir, "test_export.json");

        exportService.exportToFile(testCommandSet, exportFile);

        String error = exportService.getLastError();

        assertNull("Error should be null after successful export", error);

        // Clean up
        exportFile.delete();
    }
}
