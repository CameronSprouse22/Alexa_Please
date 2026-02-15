package com.alexaplease.ui.main;

import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.alexaplease.R;
import com.alexaplease.models.Command;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for CommandListAdapter
 * Testing: RecyclerView adapter, view binding, click handling
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class CommandListAdapterTest {

    private CommandListAdapter adapter;
    private List<Command> testCommands;
    private Command command1;
    private Command command2;
    private Command command3;

    @Before
    public void setUp() {
        command1 = new Command(
            "cmd_001",
            "Lights Off",
            "Alexa, turn off lights",
            "set_default",
            "2026-02-14T00:00:00Z",
            "2026-02-14T00:00:00Z",
            true
        );

        command2 = new Command(
            "cmd_002",
            "Play Music",
            "Alexa, play my favorite playlist",
            "set_default",
            "2026-02-14T00:00:00Z",
            "2026-02-14T00:00:00Z",
            true
        );

        command3 = new Command(
            "cmd_003",
            "Weather",
            "Alexa, what's the weather",
            "set_default",
            "2026-02-14T00:00:00Z",
            "2026-02-14T00:00:00Z",
            false
        );

        testCommands = new ArrayList<>();
        testCommands.add(command1);
        testCommands.add(command2);
        testCommands.add(command3);

        adapter = new CommandListAdapter(RuntimeEnvironment.getApplication(), testCommands);
    }

    @Test
    public void testAdapterCreation() {
        assertNotNull("Adapter should not be null", adapter);
        assertEquals("Item count should match command list", 3, adapter.getItemCount());
    }

    @Test
    public void testGetItemCount() {
        assertEquals("Should return correct item count", 3, adapter.getItemCount());
    }

    @Test
    public void testGetItemCount_EmptyList() {
        CommandListAdapter emptyAdapter = new CommandListAdapter(
            RuntimeEnvironment.getApplication(), 
            new ArrayList<>()
        );
        assertEquals("Empty adapter should return 0", 0, emptyAdapter.getItemCount());
    }

    @Test
    public void testUpdateCommands() {
        List<Command> newCommands = new ArrayList<>();
        newCommands.add(command1);
        
        adapter.updateCommands(newCommands);
        
        assertEquals("Item count should update", 1, adapter.getItemCount());
    }

    @Test
    public void testUpdateCommands_Null() {
        adapter.updateCommands(null);
        
        assertEquals("Null list should result in 0 items", 0, adapter.getItemCount());
    }

    @Test
    public void testClickListener_Set() {
        final boolean[] clicked = {false};
        final Command[] clickedCommand = {null};

        CommandListAdapter.OnCommandClickListener listener = command -> {
            clicked[0] = true;
            clickedCommand[0] = command;
        };

        adapter.setOnCommandClickListener(listener);
        
        assertNotNull("Listener should be set", adapter.getOnCommandClickListener());
    }

    @Test
    public void testGetCommand() {
        Command retrieved = adapter.getCommand(1);
        
        assertNotNull("Retrieved command should not be null", retrieved);
        assertEquals("Should retrieve correct command", command2.getId(), retrieved.getId());
        assertEquals("Should retrieve correct command", command2.getNickname(), retrieved.getNickname());
    }

    @Test
    public void testGetCommand_InvalidIndex() {
        Command retrieved = adapter.getCommand(999);
        
        assertNull("Invalid index should return null", retrieved);
    }

    @Test
    public void testGetCommand_NegativeIndex() {
        Command retrieved = adapter.getCommand(-1);
        
        assertNull("Negative index should return null", retrieved);
    }

    @Test
    public void testFilterActiveCommands() {
        // All 3 commands (2 active, 1 inactive) in the list
        List<Command> allCommands = new ArrayList<>();
        allCommands.add(command1); // active
        allCommands.add(command2); // active
        allCommands.add(command3); // inactive

        CommandListAdapter filterAdapter = new CommandListAdapter(
            RuntimeEnvironment.getApplication(), 
            allCommands
        );

        // By default should show all commands
        assertEquals("Should show all commands by default", 3, filterAdapter.getItemCount());
    }

    @Test
    public void testRemoveCommand() {
        adapter.removeCommand(1);
        
        assertEquals("Item count should decrease", 2, adapter.getItemCount());
        Command remaining = adapter.getCommand(1);
        assertEquals("Should remove correct item", command3.getId(), remaining.getId());
    }

    @Test
    public void testRemoveCommand_InvalidIndex() {
        int originalCount = adapter.getItemCount();
        
        adapter.removeCommand(999);
        
        assertEquals("Count should not change", originalCount, adapter.getItemCount());
    }
}
