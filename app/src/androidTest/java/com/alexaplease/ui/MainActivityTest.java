package com.alexaplease.ui;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.contrib.RecyclerViewActions;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.alexaplease.R;
import com.alexaplease.models.Command;
import com.alexaplease.models.CommandSet;
import com.alexaplease.services.StorageService;
import com.alexaplease.ui.main.MainActivity;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.hasDescendant;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

/**
 * Espresso UI tests for MainActivity
 * Tests command list display, empty state, scrolling, and item interaction
 */
@RunWith(AndroidJUnit4.class)
public class MainActivityTest {

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule = 
        new ActivityScenarioRule<>(MainActivity.class);

    private Context context;
    private StorageService storageService;

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        storageService = new StorageService(context);
        
        // Clean up any existing test data
        clearAllData();
    }

    /**
     * T032: Test command list displays correctly
     */
    @Test
    public void testCommandListDisplay() {
        // Create test command set
        CommandSet testSet = createTestCommandSet();
        storageService.saveCommandSet(testSet);
        
        // Launch activity
        ActivityScenario.launch(MainActivity.class);
        
        // Verify RecyclerView is displayed
        onView(withId(R.id.recyclerViewCommands))
            .check(matches(isDisplayed()));
        
        // Verify first command is displayed
        onView(withText("Lights Off"))
            .check(matches(isDisplayed()));
        
        // Verify second command is displayed
        onView(withText("Play Music"))
            .check(matches(isDisplayed()));
    }

    /**
     * T032: Test command details are displayed correctly in list items
     */
    @Test
    public void testCommandItemDetails() {
        // Create test command set
        CommandSet testSet = createTestCommandSet();
        storageService.saveCommandSet(testSet);
        
        // Launch activity
        ActivityScenario.launch(MainActivity.class);
        
        // Verify command nickname is displayed
        onView(withId(R.id.recyclerViewCommands))
            .check(matches(hasDescendant(withText("Lights Off"))));
        
        // Verify command text is displayed (partial match)
        onView(withId(R.id.recyclerViewCommands))
            .check(matches(hasDescendant(withText("Alexa, turn off lights"))));
    }

    /**
     * T033: Test empty state displays when no commands exist
     */
    @Test
    public void testEmptyStateDisplay() {
        // Ensure no commands exist
        clearAllData();
        
        // Launch activity
        ActivityScenario.launch(MainActivity.class);
        
        // Verify empty state view is displayed
        onView(withId(R.id.emptyStateView))
            .check(matches(isDisplayed()));
        
        // Verify empty state message
        onView(withId(R.id.emptyStateText))
            .check(matches(withText(R.string.empty_state_no_commands)));
    }

    /**
     * T034: Test list scrolling works correctly
     */
    @Test
    public void testListScrolling() {
        // Create command set with many items
        CommandSet largeSet = createLargeCommandSet(20);
        storageService.saveCommandSet(largeSet);
        
        // Launch activity
        ActivityScenario.launch(MainActivity.class);
        
        // Scroll to bottom item
        onView(withId(R.id.recyclerViewCommands))
            .perform(RecyclerViewActions.scrollToPosition(19));
        
        // Verify last item is displayed
        onView(withText("Command 20"))
            .check(matches(isDisplayed()));
        
        // Scroll back to top
        onView(withId(R.id.recyclerViewCommands))
            .perform(RecyclerViewActions.scrollToPosition(0));
        
        // Verify first item is displayed
        onView(withText("Command 1"))
            .check(matches(isDisplayed()));
    }

    /**
     * T034: Test item tap behavior
     */
    @Test
    public void testItemTapBehavior() {
        // Create test command set
        CommandSet testSet = createTestCommandSet();
        storageService.saveCommandSet(testSet);
        
        // Launch activity
        ActivityScenario.launch(MainActivity.class);
        
        // Tap on first item
        onView(withId(R.id.recyclerViewCommands))
            .perform(RecyclerViewActions.actionOnItemAtPosition(0, click()));
        
        // Note: Actual selection behavior will be implemented in MainActivity
        // This test just verifies the click action works without crashing
    }

    /**
     * Test settings button is displayed
     */
    @Test
    public void testSettingsButtonDisplayed() {
        ActivityScenario.launch(MainActivity.class);
        
        onView(withId(R.id.btnSettings))
            .check(matches(isDisplayed()));
    }

    /**
     * Test app title is displayed
     */
    @Test
    public void testAppTitleDisplayed() {
        ActivityScenario.launch(MainActivity.class);
        
        onView(withText(R.string.app_name))
            .check(matches(isDisplayed()));
    }

    // Helper methods

    private CommandSet createTestCommandSet() {
        CommandSet commandSet = new CommandSet(
            "set_default",
            "Default Commands",
            "Test command set"
        );

        Command cmd1 = new Command(
            "cmd_001",
            "Lights Off",
            "Alexa, turn off lights",
            "set_default",
            "2026-02-14T00:00:00Z",
            "2026-02-14T00:00:00Z",
            true
        );

        Command cmd2 = new Command(
            "cmd_002",
            "Play Music",
            "Alexa, play my favorite playlist",
            "set_default",
            "2026-02-14T00:00:00Z",
            "2026-02-14T00:00:00Z",
            true
        );

        commandSet.addCommand(cmd1);
        commandSet.addCommand(cmd2);

        return commandSet;
    }

    private CommandSet createLargeCommandSet(int count) {
        CommandSet commandSet = new CommandSet(
            "set_default",
            "Large Command Set",
            "Test command set with many items"
        );

        for (int i = 1; i <= count; i++) {
            Command cmd = new Command(
                "cmd_" + String.format("%03d", i),
                "Command " + i,
                "Alexa, execute command " + i,
                "set_default",
                "2026-02-14T00:00:00Z",
                "2026-02-14T00:00:00Z",
                true
            );
            commandSet.addCommand(cmd);
        }

        return commandSet;
    }

    private void clearAllData() {
        // Clear SharedPreferences
        SharedPreferences prefs = context.getSharedPreferences("alexa_please_settings", Context.MODE_PRIVATE);
        prefs.edit().clear().commit();
        
        // Clear command_sets directory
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
}
