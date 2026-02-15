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
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for ImportService
 * Testing: JSON import, validation, error handling
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class ImportServiceTest {

    private ImportService importService;
    private Context context;
    private File testFile;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        importService = new ImportService(context);
        
        // Create test directory
        File testDir = new File(context.getFilesDir(), "test_imports");
        testDir.mkdirs();
        testFile = new File(testDir, "test_import.json");
    }

    private void writeJsonToFile(String json) throws IOException {
        FileWriter writer = new FileWriter(testFile);
        writer.write(json);
        writer.close();
    }

    @Test
    public void testImportFromFile_ValidJson() throws IOException {
        String validJson = "{\n" +
            "  \"setId\": \"set_001\",\n" +
            "  \"setName\": \"Imported Commands\",\n" +
            "  \"description\": \"Test import\",\n" +
            "  \"createdDate\": \"2026-02-14T00:00:00Z\",\n" +
            "  \"modifiedDate\": \"2026-02-14T00:00:00Z\",\n" +
            "  \"commands\": [\n" +
            "    {\n" +
            "      \"id\": \"cmd_001\",\n" +
            "      \"nickname\": \"Test 1\",\n" +
            "      \"commandText\": \"Alexa, test one\",\n" +
            "      \"setId\": \"set_001\",\n" +
            "      \"createdDate\": \"2026-02-14T00:00:00Z\",\n" +
            "      \"modifiedDate\": \"2026-02-14T00:00:00Z\",\n" +
            "      \"enabled\": true\n" +
            "    }\n" +
            "  ]\n" +
            "}";

        writeJsonToFile(validJson);

        CommandSet result = importService.importFromFile(testFile);

        assertNotNull("Imported command set should not be null", result);
        assertEquals("Set ID should match", "set_001", result.getSetId());
        assertEquals("Set name should match", "Imported Commands", result.getSetName());
        assertEquals("Should have 1 command", 1, result.getCommands().size());
        
        Command cmd = result.getCommands().get(0);
        assertEquals("Command nickname should match", "Test 1", cmd.getNickname());
        assertEquals("Command text should match", "Alexa, test one", cmd.getAlexaCommandText());
    }

    @Test
    public void testImportFromFile_InvalidJson() throws IOException {
        String invalidJson = "{ this is not valid json }";
        
        writeJsonToFile(invalidJson);

        CommandSet result = importService.importFromFile(testFile);

        assertNull("Import should return null for invalid JSON", result);
        assertNotNull("Error message should be set", importService.getLastError());
    }

    @Test
    public void testImportFromFile_MissingRequiredFields() throws IOException {
        String incompleteJson = "{\n" +
            "  \"setId\": \"set_001\",\n" +
            "  \"commands\": []\n" +
            "}";

        writeJsonToFile(incompleteJson);

        CommandSet result = importService.importFromFile(testFile);

        assertNull("Import should fail for missing required fields", result);
        assertNotNull("Error should be set", importService.getLastError());
        assertTrue("Error should mention missing fields", 
            importService.getLastError().contains("required"));
    }

    @Test
    public void testImportFromFile_EmptyCommands() throws IOException {
        String emptyCommandsJson = "{\n" +
            "  \"setId\": \"set_empty\",\n" +
            "  \"setName\": \"Empty Set\",\n" +
            "  \"description\": \"No commands\",\n" +
            "  \"createdDate\": \"2026-02-14T00:00:00Z\",\n" +
            "  \"modifiedDate\": \"2026-02-14T00:00:00Z\",\n" +
            "  \"commands\": []\n" +
            "}";

        writeJsonToFile(emptyCommandsJson);

        CommandSet result = importService.importFromFile(testFile);

        assertNotNull("Import should succeed for empty commands", result);
        assertEquals("Set ID should match", "set_empty", result.getSetId());
        assertEquals("Should have 0 commands", 0, result.getCommands().size());
    }

    @Test
    public void testImportFromFile_FileNotFound() {
        File nonExistentFile = new File("/nonexistent/path/test.json");

        CommandSet result = importService.importFromFile(nonExistentFile);

        assertNull("Import should fail for non-existent file", result);
        assertNotNull("Error should be set", importService.getLastError());
    }

    @Test
    public void testImportFromJson_ValidString() {
        String validJson = "{\n" +
            "  \"setId\": \"set_002\",\n" +
            "  \"setName\": \"Direct Import\",\n" +
            "  \"description\": \"From string\",\n" +
            "  \"createdDate\": \"2026-02-14T00:00:00Z\",\n" +
            "  \"modifiedDate\": \"2026-02-14T00:00:00Z\",\n" +
            "  \"commands\": []\n" +
            "}";

        CommandSet result = importService.importFromJson(validJson);

        assertNotNull("Import should succeed", result);
        assertEquals("Set ID should match", "set_002", result.getSetId());
        assertEquals("Set name should match", "Direct Import", result.getSetName());
    }

    @Test
    public void testImportFromJson_NullString() {
        CommandSet result = importService.importFromJson(null);

        assertNull("Import should fail for null string", result);
        assertNotNull("Error should be set", importService.getLastError());
    }

    @Test
    public void testImportFromJson_EmptyString() {
        CommandSet result = importService.importFromJson("");

        assertNull("Import should fail for empty string", result);
        assertNotNull("Error should be set", importService.getLastError());
    }

    @Test
    public void testValidateFileSize_WithinLimit() {
        // Create small file (< 1MB)
        File smallFile = new File(context.getFilesDir(), "small.json");
        try {
            FileWriter writer = new FileWriter(smallFile);
            writer.write("{\"test\": \"data\"}");
            writer.close();

            boolean isValid = importService.validateFileSize(smallFile);

            assertTrue("Small file should be valid", isValid);
            
            smallFile.delete();
        } catch (IOException e) {
            fail("Failed to create test file: " + e.getMessage());
        }
    }

    @Test
    public void testValidateFileSize_ExceedsLimit() {
        // Create large file (> 5MB)
        File largeFile = new File(context.getFilesDir(), "large.json");
        try {
            FileWriter writer = new FileWriter(largeFile);
            // Write enough data to exceed 5MB (5 * 1024 * 1024 = 5,242,880 bytes)
            // Each line is ~50 bytes, so write 120,000 lines = ~6MB
            for (int i = 0; i < 120000; i++) {
                writer.write("This is test data to exceed the file size limit ");
            }
            writer.close();

            boolean isValid = importService.validateFileSize(largeFile);

            assertFalse("Large file should be invalid", isValid);
            
            largeFile.delete();
        } catch (IOException e) {
            fail("Failed to create test file: " + e.getMessage());
        }
    }

    @Test
    public void testDetectDuplicateNicknames_NoDuplicates() {
        CommandSet existingSet = createTestCommandSet("set_existing", 
            new String[]{"Command 1", "Command 2"});
        CommandSet importedSet = createTestCommandSet("set_imported", 
            new String[]{"Command 3", "Command 4"});

        List<String> duplicates = importService.detectDuplicateNicknames(existingSet, importedSet);

        assertNotNull("Duplicate list should not be null", duplicates);
        assertEquals("Should have no duplicates", 0, duplicates.size());
    }

    @Test
    public void testDetectDuplicateNicknames_WithDuplicates() {
        CommandSet existingSet = createTestCommandSet("set_existing", 
            new String[]{"Command 1", "Command 2"});
        CommandSet importedSet = createTestCommandSet("set_imported", 
            new String[]{"Command 2", "Command 3"});

        List<String> duplicates = importService.detectDuplicateNicknames(existingSet, importedSet);

        assertNotNull("Duplicate list should not be null", duplicates);
        assertEquals("Should have 1 duplicate", 1, duplicates.size());
        assertTrue("Should contain 'Command 2'", duplicates.contains("Command 2"));
    }

    @Test
    public void testDetectDuplicateNicknames_CaseInsensitive() {
        CommandSet existingSet = createTestCommandSet("set_existing", 
            new String[]{"Command One"});
        CommandSet importedSet = createTestCommandSet("set_imported", 
            new String[]{"command one"}); // Different case

        List<String> duplicates = importService.detectDuplicateNicknames(existingSet, importedSet);

        assertEquals("Should detect case-insensitive duplicate", 1, duplicates.size());
    }

    @Test
    public void testGetLastError_AfterSuccessfulImport() throws IOException {
        String validJson = "{\n" +
            "  \"setId\": \"set_001\",\n" +
            "  \"setName\": \"Test\",\n" +
            "  \"description\": \"Test\",\n" +
            "  \"createdDate\": \"2026-02-14T00:00:00Z\",\n" +
            "  \"modifiedDate\": \"2026-02-14T00:00:00Z\",\n" +
            "  \"commands\": []\n" +
            "}";

        writeJsonToFile(validJson);
        importService.importFromFile(testFile);

        String error = importService.getLastError();

        assertNull("Error should be null after successful import", error);
    }

    // Helper method
    private CommandSet createTestCommandSet(String setId, String[] nicknames) {
        CommandSet set = new CommandSet(
            setId,
            "Test Set",
            "Test description",
            "2026-02-14T00:00:00Z",
            "2026-02-14T00:00:00Z"
        );

        for (String nickname : nicknames) {
            Command cmd = new Command(
                "cmd_" + nickname.replaceAll(" ", "_"),
                nickname,
                "Alexa, " + nickname,
                setId,
                "2026-02-14T00:00:00Z",
                "2026-02-14T00:00:00Z",
                true
            );
            set.addCommand(cmd);
        }

        return set;
    }
}
