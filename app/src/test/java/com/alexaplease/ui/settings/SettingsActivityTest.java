package com.alexaplease.ui.settings;

import android.content.Intent;
import android.net.Uri;
import android.widget.Button;
import android.widget.TextView;
import android.widget.ProgressBar;

import androidx.appcompat.widget.Toolbar;

import com.alexaplease.R;
import com.alexaplease.models.Command;
import com.alexaplease.models.CommandSet;
import com.alexaplease.repository.CommandRepository;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowToast;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * UI tests for SettingsActivity
 * Testing: Export/Import buttons, file picker, progress states
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class SettingsActivityTest {

    private CommandRepository repository;
    private SettingsActivity activity;

    @Before
    public void setUp() {
        repository = new CommandRepository(RuntimeEnvironment.getApplication());
        
        // Create test command set
        List<Command> commands = new ArrayList<>();
        commands.add(new Command(
            "cmd_test_001",
            "Test Command",
            "Alexa, test command",
            "set_default",
            "2026-02-14T00:00:00Z",
            "2026-02-14T00:00:00Z",
            true
        ));

        CommandSet testSet = new CommandSet(
            "set_default",
            "My Commands",
            "Default command set",
            "2026-02-14T00:00:00Z",
            "2026-02-14T00:00:00Z"
        );
        
        for (Command cmd : commands) {
            testSet.addCommand(cmd);
        }
        
        repository.saveCommandSet(testSet);

        // Launch activity
        activity = Robolectric.buildActivity(SettingsActivity.class).create().start().resume().get();
    }

    @Test
    public void testActivityDisplaysExportImportButtons() {
        Toolbar toolbar = activity.findViewById(R.id.toolbar);
        Button btnExport = activity.findViewById(R.id.btnExport);
        Button btnImport = activity.findViewById(R.id.btnImport);

        assertNotNull("Toolbar should exist", toolbar);
        assertNotNull("Export button should exist", btnExport);
        assertNotNull("Import button should exist", btnImport);
        
        assertEquals("Export button should have correct text", 
            activity.getString(R.string.btn_export), btnExport.getText());
        assertEquals("Import button should have correct text", 
            activity.getString(R.string.btn_import), btnImport.getText());
    }

    @Test
    public void testToolbarDisplaysTitle() {
        Toolbar toolbar = activity.findViewById(R.id.toolbar);
        CharSequence title = toolbar.getTitle();

        assertNotNull("Toolbar title should not be null", title);
        assertEquals("Toolbar should display 'Settings'", 
            activity.getString(R.string.title_settings), title.toString());
    }

    @Test
    public void testProgressBarInitiallyHidden() {
        ProgressBar progressBar = activity.findViewById(R.id.progressBar);

        assertNotNull("Progress bar should exist", progressBar);
        assertEquals("Progress bar should be hidden initially", 
            android.view.View.GONE, progressBar.getVisibility());
    }

    @Test
    public void testExportSectionDisplaysInfo() {
        TextView txtExportDescription = activity.findViewById(R.id.txtExportDescription);
        TextView txtLastExport = activity.findViewById(R.id.txtLastExport);

        assertNotNull("Export description should exist", txtExportDescription);
        assertNotNull("Last export text should exist", txtLastExport);
        
        String description = txtExportDescription.getText().toString();
        assertTrue("Description should mention export", 
            description.toLowerCase().contains("export"));
    }

    @Test
    public void testImportSectionDisplaysInfo() {
        TextView txtImportDescription = activity.findViewById(R.id.txtImportDescription);
        TextView txtLastImport = activity.findViewById(R.id.txtLastImport);

        assertNotNull("Import description should exist", txtImportDescription);
        assertNotNull("Last import text should exist", txtLastImport);
        
        String description = txtImportDescription.getText().toString();
        assertTrue("Description should mention import", 
            description.toLowerCase().contains("import"));
    }

    @Test
    public void testExportButtonClickDoesNotCrash() {
        Button btnExport = activity.findViewById(R.id.btnExport);
        
        // Click should launch file picker intent (can't fully test picker in unit tests)
        btnExport.performClick();

        assertNotNull("Activity should still be active", activity);
        assertFalse("Activity should not be finishing", activity.isFinishing());
    }

    @Test
    public void testImportButtonClickDoesNotCrash() {
        Button btnImport = activity.findViewById(R.id.btnImport);
        
        // Click should launch file picker intent
        btnImport.performClick();

        assertNotNull("Activity should still be active", activity);
        assertFalse("Activity should not be finishing", activity.isFinishing());
    }

    @Test
    public void testBackNavigationClosesActivity() {
        // Simulate back button click
        activity.onBackPressed();

        // Activity should finish
        assertTrue("Activity should be finishing", activity.isFinishing());
    }

    @Test
    public void testExportResult_HandlerExists() {
        // Test that handleExportResult method exists and can be called
        Uri mockUri = Uri.parse("file:///test/export.json");
        
        try {
            activity.handleExportResult(mockUri);
            // Method should execute without throwing exception
            assertNotNull("Activity should still exist", activity);
        } catch (Exception e) {
            fail("handleExportResult should not throw exception: " + e.getMessage());
        }
    }

    @Test
    public void testImportResult_HandlerExists() {
        // Test that handleImportResult method exists and can be called
        Uri mockUri = Uri.parse("content://test/import.json");
        
        try {
            activity.handleImportResult(mockUri);
            // Method should execute (may show toast for file not found)
            assertNotNull("Activity should still exist", activity);
        } catch (Exception e) {
            fail("handleImportResult should not throw exception: " + e.getMessage());
        }
    }

    @Test
    public void testShowImportError_ShowsToast() {
        activity.showImportError("Test error message");

        // Verify toast is shown
        String toastText = ShadowToast.getTextOfLatestToast();
        assertNotNull("Error toast should be shown", toastText);
        assertTrue("Toast should contain error text", 
            toastText.toLowerCase().contains("error") || 
            toastText.toLowerCase().contains("failed"));
    }

    @Test
    public void testConflictDialog_HandlerExists() {
        List<String> duplicates = new ArrayList<>();
        duplicates.add("Command 1");
        duplicates.add("Command 2");

        CommandSet mockImportedSet = new CommandSet(
            "set_imported",
            "Imported",
            "Test",
            "2026-02-14T00:00:00Z",
            "2026-02-14T00:00:00Z"
        );

        try {
            activity.showConflictDialog(duplicates, mockImportedSet);
            // Method should execute without throwing exception
            assertNotNull("Activity should still exist", activity);
        } catch (Exception e) {
            fail("showConflictDialog should not throw exception: " + e.getMessage());
        }
    }

    @Test
    public void testLastExportDate_DisplaysDefault() {
        TextView txtLastExport = activity.findViewById(R.id.txtLastExport);
        String text = txtLastExport.getText().toString();

        assertNotNull("Last export text should not be null", text);
        assertTrue("Should display 'Never' or date", 
            text.contains("Never") || text.contains("Last Export"));
    }

    @Test
    public void testLastImportDate_DisplaysDefault() {
        TextView txtLastImport = activity.findViewById(R.id.txtLastImport);
        String text = txtLastImport.getText().toString();

        assertNotNull("Last import text should not be null", text);
        assertTrue("Should display 'Never' or date", 
            text.contains("Never") || text.contains("Last Import"));
    }
}
