package com.alexaplease.services;

import android.content.Context;

import com.alexaplease.models.Command;
import com.alexaplease.models.CommandSet;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import java.io.File;

import static org.junit.Assert.*;

/**
 * Unit tests for StorageService
 * Testing: file operations, JSON persistence, error handling
 * Uses Robolectric for Android Context mocking
 */
@RunWith(RobolectricTestRunner.class)
public class StorageServiceTest {

    private StorageService storageService;
    private Context context;
    private CommandSet testCommandSet;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        storageService = new StorageService(context);

        // Create test command set
        testCommandSet = new CommandSet(
            "set_test",
            "Test Commands",
            "Test description",
            "2026-02-14T00:00:00Z",
            "2026-02-14T00:00:00Z"
        );

        Command cmd1 = new Command(
            "cmd_001",
            "Test Command 1",
            "Alexa, test one",
            "set_test",
            "2026-02-14T00:00:00Z",
            "2026-02-14T00:00:00Z",
            true
        );
        testCommandSet.addCommand(cmd1);

        // Clean up test files
        cleanupTestFiles();
    }

    private void cleanupTestFiles() {
        File commandSetsDir = new File(context.getFilesDir(), "command_sets");
        if (commandSetsDir.exists()) {
            File[] files = commandSetsDir.listFiles();
            if (files != null) {
                for (File file : files) {
                    file.delete();
                }
            }
        }
    }

    @Test
    public void testSaveCommandSet() {
        boolean result = storageService.saveCommandSet(testCommandSet);
        assertTrue("Save should succeed", result);
    }

    @Test
    public void testLoadCommandSet() {
        storageService.saveCommandSet(testCommandSet);
        
        CommandSet loaded = storageService.loadCommandSet("set_test");
        
        assertNotNull("Loaded command set should not be null", loaded);
        assertEquals("set_test", loaded.getSetId());
        assertEquals("Test Commands", loaded.getSetName());
        assertEquals(1, loaded.getCommands().size());
    }

    @Test
    public void testLoadNonexistentCommandSet() {
        CommandSet loaded = storageService.loadCommandSet("nonexistent");
        assertNull("Should return null for nonexistent set", loaded);
    }

    @Test
    public void testSaveAndLoadMultipleCommandSets() {
        CommandSet set1 = new CommandSet("set_1", "Set 1", "Desc 1",
            "2026-02-14T00:00:00Z", "2026-02-14T00:00:00Z");
        CommandSet set2 = new CommandSet("set_2", "Set 2", "Desc 2",
            "2026-02-14T00:00:00Z", "2026-02-14T00:00:00Z");

        storageService.saveCommandSet(set1);
        storageService.saveCommandSet(set2);

        CommandSet loaded1 = storageService.loadCommandSet("set_1");
        CommandSet loaded2 = storageService.loadCommandSet("set_2");

        assertNotNull(loaded1);
        assertNotNull(loaded2);
        assertEquals("set_1", loaded1.getSetId());
        assertEquals("set_2", loaded2.getSetId());
    }

    @Test
    public void testUpdateCommandSet() {
        storageService.saveCommandSet(testCommandSet);
        
        // Modify and save again
        testCommandSet.setSetName("Updated Name");
        Command cmd2 = new Command("cmd_002", "Test 2", "Alexa, test two",
            "set_test", "2026-02-14T00:00:00Z", "2026-02-14T00:00:00Z", true);
        testCommandSet.addCommand(cmd2);
        
        storageService.saveCommandSet(testCommandSet);
        
        CommandSet loaded = storageService.loadCommandSet("set_test");
        assertEquals("Updated Name", loaded.getSetName());
        assertEquals(2, loaded.getCommands().size());
    }

    @Test
    public void testDeleteCommandSet() {
        storageService.saveCommandSet(testCommandSet);
        
        boolean deleted = storageService.deleteCommandSet("set_test");
        assertTrue("Delete should succeed", deleted);
        
        CommandSet loaded = storageService.loadCommandSet("set_test");
        assertNull("Deleted set should not be loadable", loaded);
    }

    @Test
    public void testDeleteNonexistentCommandSet() {
        boolean deleted = storageService.deleteCommandSet("nonexistent");
        assertFalse("Delete of nonexistent set should return false", deleted);
    }

    @Test
    public void testListCommandSets() {
        CommandSet set1 = new CommandSet("set_1", "Set 1", "Desc",
            "2026-02-14T00:00:00Z", "2026-02-14T00:00:00Z");
        CommandSet set2 = new CommandSet("set_2", "Set 2", "Desc",
            "2026-02-14T00:00:00Z", "2026-02-14T00:00:00Z");

        storageService.saveCommandSet(set1);
        storageService.saveCommandSet(set2);

        String[] setIds = storageService.listCommandSets();
        
        assertNotNull(setIds);
        assertEquals(2, setIds.length);
        assertTrue(contains(setIds, "set_1"));
        assertTrue(contains(setIds, "set_2"));
    }

    private boolean contains(String[] array, String value) {
        for (String item : array) {
            if (item.equals(value)) {
                return true;
            }
        }
        return false;
    }

    @Test
    public void testCommandSetExists() {
        assertFalse(storageService.commandSetExists("set_test"));
        
        storageService.saveCommandSet(testCommandSet);
        
        assertTrue(storageService.commandSetExists("set_test"));
    }

    @Test
    public void testGetStorageDirectory() {
        File dir = storageService.getStorageDirectory();
        
        assertNotNull("Storage directory should not be null", dir);
        assertTrue("Storage directory should exist or be creatable", dir.exists() || dir.mkdirs());
    }

    @Test
    public void testSaveNullCommandSet() {
        try {
            storageService.saveCommandSet(null);
            fail("Should throw exception for null command set");
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testLoadNullSetId() {
        try {
            storageService.loadCommandSet(null);
            fail("Should throw exception for null setId");
        } catch (IllegalArgumentException e) {
            assertNotNull(e);
        }
    }

    @Test
    public void testFilePermissions() {
        storageService.saveCommandSet(testCommandSet);
        
        File file = new File(storageService.getStorageDirectory(), "set_test.json");
        assertTrue("File should exist", file.exists());
        assertTrue("File should be readable", file.canRead());
        assertTrue("File should be writable", file.canWrite());
    }
}
