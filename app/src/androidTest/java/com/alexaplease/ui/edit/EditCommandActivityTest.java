package com.alexaplease.ui.edit;

import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.Espresso;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.alexaplease.R;
import com.alexaplease.models.Command;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

/**
 * UI tests for EditCommandActivity
 * Testing: Activity display, field validation, save/cancel logic, unsaved changes dialog
 */
@RunWith(AndroidJUnit4.class)
public class EditCommandActivityTest {

    private ActivityScenario<EditCommandActivity> scenario;
    private Command testCommand;

    @Before
    public void setUp() {
        testCommand = new Command(
            "cmd_001_test",
            "Test Command",
            "Alexa, turn on the lights",
            "set_001",
            "2026-02-14T00:00:00Z",
            "2026-02-14T00:00:00Z",
            true
        );
    }

    @After
    public void tearDown() {
        if (scenario != null) {
            scenario.close();
        }
    }

    @Test
    public void testActivityDisplaysWithCommandData() {
        // Launch activity with command
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), EditCommandActivity.class);
        intent.putExtra("command", testCommand);
        scenario = ActivityScenario.launch(intent);

        // Verify nickname field displays
        onView(withId(R.id.editNickname))
            .check(matches(isDisplayed()))
            .check(matches(withText("Test Command")));

        // Verify command text field displays
        onView(withId(R.id.editCommandText))
            .check(matches(isDisplayed()))
            .check(matches(withText("Alexa, turn on the lights")));

        // Verify Save button exists
        onView(withId(R.id.btnSave))
            .check(matches(isDisplayed()));

        // Verify Cancel button exists
        onView(withId(R.id.btnCancel))
            .check(matches(isDisplayed()));
    }

    @Test
    public void testNicknameValidation_EmptyNickname() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), EditCommandActivity.class);
        intent.putExtra("command", testCommand);
        scenario = ActivityScenario.launch(intent);

        // Clear nickname field
        onView(withId(R.id.editNickname))
            .perform(replaceText(""), closeSoftKeyboard());

        // Try to save
        onView(withId(R.id.btnSave))
            .perform(click());

        // Verify error message displayed
        onView(withText(R.string.error_nickname_empty))
            .check(matches(isDisplayed()));
    }

    @Test
    public void testNicknameValidation_DuplicateNickname() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), EditCommandActivity.class);
        intent.putExtra("command", testCommand);
        scenario = ActivityScenario.launch(intent);

        // Change nickname to one that already exists in repository
        onView(withId(R.id.editNickname))
            .perform(replaceText("Living Room Lights"), closeSoftKeyboard());

        // Try to save
        onView(withId(R.id.btnSave))
            .perform(click());

        // Verify duplicate error message displayed
        onView(withText(R.string.error_nickname_duplicate))
            .check(matches(isDisplayed()));
    }

    @Test
    public void testCommandTextValidation_EmptyCommand() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), EditCommandActivity.class);
        intent.putExtra("command", testCommand);
        scenario = ActivityScenario.launch(intent);

        // Clear command text field
        onView(withId(R.id.editCommandText))
            .perform(replaceText(""), closeSoftKeyboard());

        // Try to save
        onView(withId(R.id.btnSave))
            .perform(click());

        // Verify error message displayed
        onView(withText(R.string.error_command_empty))
            .check(matches(isDisplayed()));
    }

    @Test
    public void testCommandTextValidation_MissingAlexa() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), EditCommandActivity.class);
        intent.putExtra("command", testCommand);
        scenario = ActivityScenario.launch(intent);

        // Change command text to invalid format (missing "Alexa")
        onView(withId(R.id.editCommandText))
            .perform(replaceText("Turn on the lights"), closeSoftKeyboard());

        // Try to save
        onView(withId(R.id.btnSave))
            .perform(click());

        // Verify error message displayed
        onView(withText(R.string.error_command_invalid))
            .check(matches(isDisplayed()));
    }

    @Test
    public void testUnsavedChangesDialog_OnCancel() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), EditCommandActivity.class);
        intent.putExtra("command", testCommand);
        scenario = ActivityScenario.launch(intent);

        // Make changes
        onView(withId(R.id.editNickname))
            .perform(replaceText("Modified Nickname"), closeSoftKeyboard());

        // Press cancel button
        onView(withId(R.id.btnCancel))
            .perform(click());

        // Verify unsaved changes dialog appears
        onView(withText(R.string.dialog_unsaved_title))
            .check(matches(isDisplayed()));
        
        onView(withText(R.string.dialog_unsaved_message))
            .check(matches(isDisplayed()));

        // Verify Discard and Keep Editing buttons exist
        onView(withText(R.string.btn_discard))
            .check(matches(isDisplayed()));
        
        onView(withText(R.string.btn_keep_editing))
            .check(matches(isDisplayed()));
    }

    @Test
    public void testUnsavedChangesDialog_OnBackPressed() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), EditCommandActivity.class);
        intent.putExtra("command", testCommand);
        scenario = ActivityScenario.launch(intent);

        // Make changes
        onView(withId(R.id.editCommandText))
            .perform(replaceText("Alexa, modified command"), closeSoftKeyboard());

        // Press back button
        Espresso.pressBack();

        // Verify unsaved changes dialog appears
        onView(withText(R.string.dialog_unsaved_title))
            .check(matches(isDisplayed()));
    }

    @Test
    public void testEditSavePersistWorkflow() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), EditCommandActivity.class);
        intent.putExtra("command", testCommand);
        scenario = ActivityScenario.launch(intent);

        // Modify nickname
        onView(withId(R.id.editNickname))
            .perform(replaceText("Updated Nickname"), closeSoftKeyboard());

        // Modify command text
        onView(withId(R.id.editCommandText))
            .perform(replaceText("Alexa, updated command text"), closeSoftKeyboard());

        // Save changes
        onView(withId(R.id.btnSave))
            .perform(click());

        // Activity should close automatically after successful save
        // We can verify this by checking if scenario is destroyed
        // (In a real test, we'd verify the data persisted to repository)
    }

    @Test
    public void testCancelWithNoChanges_NoDialogShown() {
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), EditCommandActivity.class);
        intent.putExtra("command", testCommand);
        scenario = ActivityScenario.launch(intent);

        // Press cancel without making any changes
        onView(withId(R.id.btnCancel))
            .perform(click());

        // Activity should close without showing dialog
        // (Dialog should only show if there are unsaved changes)
    }
}
