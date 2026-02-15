package com.alexaplease.ui.main;

import android.app.PendingIntent;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alexaplease.R;
import com.alexaplease.models.Command;
import com.alexaplease.models.CommandSet;
import com.alexaplease.repository.CommandRepository;
import com.alexaplease.repository.SettingsRepository;
import com.alexaplease.services.NFCService;
import com.alexaplease.ui.dialogs.NFCWriteDialogFragment;
import com.alexaplease.ui.edit.EditCommandActivity;
import com.alexaplease.ui.settings.SettingsActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Main activity displaying the list of Alexa commands
 */
public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_NFC_PERMISSION = 100;
    private static final int REQUEST_EDIT_COMMAND = 101;

    private RecyclerView recyclerViewCommands;
    private View emptyStateView;
    private CommandListAdapter adapter;
    private CommandRepository commandRepository;
    private SettingsRepository settingsRepository;
    private NFCService nfcService;
    private String currentSetId = "set_default";

    // NFC components
    private NfcAdapter nfcAdapter;
    private PendingIntent nfcPendingIntent;
    private IntentFilter[] nfcIntentFilters;
    private NFCWriteDialogFragment activeNFCDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize repositories
        commandRepository = new CommandRepository(this);
        settingsRepository = new SettingsRepository(this);
        nfcService = new NFCService(this);

        // Setup toolbar
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Initialize views
        recyclerViewCommands = findViewById(R.id.recyclerViewCommands);
        emptyStateView = findViewById(R.id.emptyStateView);

        // Setup RecyclerView
        setupRecyclerView();

        // Setup Settings FAB
        FloatingActionButton btnSettings = findViewById(R.id.btnSettings);
        btnSettings.setOnClickListener(v -> {
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
        });

        // Setup NFC
        setupNFC();
        checkNFCStatus();

        // Load commands
        loadCommands();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_settings) {
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Setup RecyclerView with adapter and layout manager
     */
    private void setupRecyclerView() {
        recyclerViewCommands.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CommandListAdapter(this, null);
        recyclerViewCommands.setAdapter(adapter);

        // Set item click listener to highlight/select command
        adapter.setOnCommandClickListener(command -> {
            // Highlight selected item (simple feedback)
            Toast.makeText(this, 
                "Selected: " + command.getNickname(), 
                Toast.LENGTH_SHORT)
                .show();
            
            // TODO: In future phases, this could open edit dialog or show details
        });

        // Set write button click listener
        adapter.setOnWriteButtonClickListener(command -> {
            showNFCWriteDialog(command);
        });

        // Set edit button click listener
        adapter.setOnEditButtonClickListener(command -> {
            Intent intent = new Intent(this, EditCommandActivity.class);
            intent.putExtra(EditCommandActivity.EXTRA_COMMAND, command);
            startActivityForResult(intent, REQUEST_EDIT_COMMAND);
        });
    }

    /**
     * Load commands from repository
     * If default set doesn't exist, load from assets
     */
    private void loadCommands() {
        // Try to load existing command set
        CommandSet commandSet = commandRepository.getCommandSet(currentSetId);

        // If command set doesn't exist, load default from assets
        if (commandSet == null) {
            commandSet = loadDefaultCommandSetFromAssets();
            if (commandSet != null) {
                commandRepository.saveCommandSet(commandSet);
            }
        }

        // Update UI
        if (commandSet != null && !commandSet.getCommands().isEmpty()) {
            List<Command> commands = commandSet.getActiveCommands();
            adapter.updateCommands(commands);
            showCommandList();
        } else {
            showEmptyState();
        }
    }

    /**
     * Load default command set from assets/default.json
     */
    private CommandSet loadDefaultCommandSetFromAssets() {
        try {
            InputStream is = getAssets().open("default.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            
            String json = new String(buffer, StandardCharsets.UTF_8);
            CommandSet commandSet = CommandSet.fromJson(json);
            
            return commandSet;
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to load default commands", Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    /**
     * Show command list and hide empty state
     */
    private void showCommandList() {
        recyclerViewCommands.setVisibility(View.VISIBLE);
        emptyStateView.setVisibility(View.GONE);
    }

    /**
     * Show empty state and hide command list
     */
    private void showEmptyState() {
        recyclerViewCommands.setVisibility(View.GONE);
        emptyStateView.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh command list when returning to activity
        loadCommands();

        // Enable foreground dispatch for NFC
        if (nfcAdapter != null && nfcPendingIntent != null) {
            nfcAdapter.enableForegroundDispatch(this, nfcPendingIntent, nfcIntentFilters, null);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();

        // Disable foreground dispatch for NFC
        if (nfcAdapter != null) {
            nfcAdapter.disableForegroundDispatch(this);
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);

        // Handle NFC tag discovery
        if (NfcAdapter.ACTION_TAG_DISCOVERED.equals(intent.getAction()) ||
            NfcAdapter.ACTION_NDEF_DISCOVERED.equals(intent.getAction()) ||
            NfcAdapter.ACTION_TECH_DISCOVERED.equals(intent.getAction())) {
            
            Tag tag = intent.getParcelableExtra(NfcAdapter.EXTRA_TAG);
            if (tag != null && activeNFCDialog != null) {
                activeNFCDialog.onTagDetected(tag);
            }
        }
    }

    /**
     * Setup NFC components
     */
    private void setupNFC() {
        nfcAdapter = nfcService.getNfcAdapter();

        if (nfcAdapter != null) {
            // Create pending intent for foreground dispatch
            Intent intent = new Intent(this, getClass());
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            
            int flags = PendingIntent.FLAG_MUTABLE;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                flags = PendingIntent.FLAG_MUTABLE;
            }
            
            nfcPendingIntent = PendingIntent.getActivity(this, 0, intent, flags);

            // Setup intent filters for NFC discovery
            IntentFilter tagDiscovered = new IntentFilter(NfcAdapter.ACTION_TAG_DISCOVERED);
            IntentFilter ndefDiscovered = new IntentFilter(NfcAdapter.ACTION_NDEF_DISCOVERED);
            
            try {
                ndefDiscovered.addDataType("*/*");
            } catch (IntentFilter.MalformedMimeTypeException e) {
                e.printStackTrace();
            }
            
            nfcIntentFilters = new IntentFilter[]{ndefDiscovered, tagDiscovered};
        }
    }

    /**
     * Check NFC availability and status
     */
    private void checkNFCStatus() {
        if (!nfcService.isNfcAvailable()) {
            // NFC not available on this device - inform user but don't block app usage
            Snackbar.make(findViewById(android.R.id.content), 
                R.string.nfc_not_available, 
                Snackbar.LENGTH_LONG)
                .show();
            return;
        }

        if (!nfcService.isNfcEnabled()) {
            // NFC is available but disabled - prompt user to enable it
            showEnableNFCDialog();
        }
    }

    /**
     * Show dialog to enable NFC
     */
    private void showEnableNFCDialog() {
        new AlertDialog.Builder(this)
            .setTitle(R.string.nfc_disabled_title)
            .setMessage(R.string.nfc_disabled_message)
            .setPositiveButton(R.string.btn_enable_nfc, (dialog, which) -> {
                // Open NFC settings
                Intent intent = new Intent(Settings.ACTION_NFC_SETTINGS);
                startActivity(intent);
            })
            .setNegativeButton(R.string.btn_cancel, null)
            .show();
    }

    /**
     * Show NFC write dialog for a command
     */
    private void showNFCWriteDialog(Command command) {
        // Check NFC permissions (required for Android 12+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.NFC) 
                != PackageManager.PERMISSION_GRANTED) {
                
                ActivityCompat.requestPermissions(this,
                    new String[]{android.Manifest.permission.NFC},
                    REQUEST_NFC_PERMISSION);
                return;
            }
        }

        // Check if NFC is available and enabled
        if (!nfcService.isNfcAvailable()) {
            Toast.makeText(this, R.string.nfc_not_available, Toast.LENGTH_LONG).show();
            return;
        }

        if (!nfcService.isNfcEnabled()) {
            showEnableNFCDialog();
            return;
        }

        // Show NFC write dialog
        activeNFCDialog = NFCWriteDialogFragment.newInstance(command);
        activeNFCDialog.show(getSupportFragmentManager(), "nfc_write");
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_EDIT_COMMAND) {
            if (resultCode == EditCommandActivity.RESULT_UPDATED) {
                // Refresh command list after edit
                loadCommands();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, 
                                          @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_NFC_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "NFC permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "NFC permission required for tag writing", 
                    Toast.LENGTH_LONG).show();
            }
        }
    }
}
