package com.alexaplease.ui.edit;

import android.content.DialogInterface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.alexaplease.R;
import com.alexaplease.models.Command;
import com.alexaplease.models.CommandSet;
import com.alexaplease.repository.CommandRepository;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Activity for editing command configurations
 * Handles: Field validation, duplicate detection, save/cancel logic, unsaved changes confirmation
 */
public class EditCommandActivity extends AppCompatActivity {

    public static final String EXTRA_COMMAND = "command";
    public static final int RESULT_UPDATED = RESULT_OK;

    private MaterialToolbar toolbar;
    private TextInputLayout layoutNickname;
    private TextInputLayout layoutCommandText;
    private TextInputEditText editNickname;
    private TextInputEditText editCommandText;
    private MaterialButton btnSave;
    private MaterialButton btnCancel;

    private Command originalCommand;
    private CommandRepository repository;
    private boolean hasUnsavedChanges = false;
    private String originalNickname;
    private String originalCommandText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_command);

        // Get command from intent
        originalCommand = (Command) getIntent().getSerializableExtra(EXTRA_COMMAND);
        if (originalCommand == null) {
            Toast.makeText(this, "Error: No command to edit", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize repository
        repository = new CommandRepository(this);

        // Setup UI
        initializeViews();
        setupToolbar();
        setupTextChangeListeners();
        setupButtons();
        setupBackPressHandler();

        // Populate fields with command data
        loadCommandData();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        layoutNickname = findViewById(R.id.layoutNickname);
        layoutCommandText = findViewById(R.id.layoutCommandText);
        editNickname = findViewById(R.id.editNickname);
        editCommandText = findViewById(R.id.editCommandText);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.edit_title);
        }
    }

    private void setupTextChangeListeners() {
        TextWatcher textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                checkForUnsavedChanges();
            }
        };

        editNickname.addTextChangedListener(textWatcher);
        editCommandText.addTextChangedListener(textWatcher);
    }

    private void setupButtons() {
        btnSave.setOnClickListener(v -> saveChanges());
        btnCancel.setOnClickListener(v -> handleCancel());
    }

    private void setupBackPressHandler() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                handleCancel();
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            handleCancel();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void loadCommandData() {
        originalNickname = originalCommand.getNickname();
        originalCommandText = originalCommand.getAlexaCommandText();

        editNickname.setText(originalNickname);
        editCommandText.setText(originalCommandText);

        // No unsaved changes initially
        hasUnsavedChanges = false;
    }

    private void checkForUnsavedChanges() {
        String currentNickname = editNickname.getText() != null ? editNickname.getText().toString().trim() : "";
        String currentCommandText = editCommandText.getText() != null ? editCommandText.getText().toString().trim() : "";

        hasUnsavedChanges = !currentNickname.equals(originalNickname) || 
                           !currentCommandText.equals(originalCommandText);
    }

    private void handleCancel() {
        if (hasUnsavedChanges) {
            showUnsavedChangesDialog();
        } else {
            finish();
        }
    }

    private void showUnsavedChangesDialog() {
        new AlertDialog.Builder(this)
            .setTitle(R.string.dialog_unsaved_title)
            .setMessage(R.string.dialog_unsaved_message)
            .setPositiveButton(R.string.btn_discard, (dialog, which) -> {
                finish();
            })
            .setNegativeButton(R.string.btn_keep_editing, null)
            .show();
    }

    private void saveChanges() {
        // Clear previous errors
        layoutNickname.setError(null);
        layoutCommandText.setError(null);

        // Get current values
        String nickname = editNickname.getText() != null ? editNickname.getText().toString().trim() : "";
        String commandText = editCommandText.getText() != null ? editCommandText.getText().toString().trim() : "";

        // Validate inputs
        if (!validateNickname(nickname)) {
            return;
        }

        if (!validateCommandText(commandText)) {
            return;
        }

        // Check for duplicate nickname (only if nickname changed)
        if (!nickname.equals(originalNickname) && isDuplicateNickname(nickname)) {
            layoutNickname.setError(getString(R.string.error_nickname_duplicate));
            return;
        }

        // Save changes
        try {
            // Create updated command with new modifiedDate
            String modifiedDate = getCurrentTimestamp();
            Command updatedCommand = new Command(
                originalCommand.getId(),
                nickname,
                commandText,
                originalCommand.getCommandSetId(),
                originalCommand.getCreatedDate(),
                modifiedDate,
                originalCommand.isActive()
            );

            // Update in repository
            String setId = originalCommand.getCommandSetId();
            CommandSet commandSet = repository.getCommandSet(setId);
            if (commandSet != null) {
                List<Command> commands = commandSet.getCommands();
                for (int i = 0; i < commands.size(); i++) {
                    if (commands.get(i).getId().equals(originalCommand.getId())) {
                        commands.set(i, updatedCommand);
                        break;
                    }
                }
                
                CommandSet updatedSet = new CommandSet(
                    commandSet.getSetId(),
                    commandSet.getSetName(),
                    commandSet.getDescription(),
                    commandSet.getCreatedDate(),
                    modifiedDate
                );
                
                // Re-add all commands
                for (Command cmd : commands) {
                    updatedSet.addCommand(cmd);
                }
                
                repository.saveCommandSet(updatedSet);
                
                Toast.makeText(this, "Command updated successfully", Toast.LENGTH_SHORT).show();
                setResult(RESULT_UPDATED);
                finish();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Failed to save changes: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private boolean validateNickname(String nickname) {
        if (nickname.isEmpty()) {
            layoutNickname.setError(getString(R.string.error_nickname_empty));
            return false;
        }

        if (nickname.length() > 50) {
            layoutNickname.setError("Nickname must be 50 characters or less");
            return false;
        }

        return true;
    }

    private boolean validateCommandText(String commandText) {
        if (commandText.isEmpty()) {
            layoutCommandText.setError(getString(R.string.error_command_empty));
            return false;
        }

        if (!commandText.toLowerCase().startsWith("alexa")) {
            layoutCommandText.setError(getString(R.string.error_command_invalid));
            return false;
        }

        if (commandText.length() < 10) {
            layoutCommandText.setError("Command must be at least 10 characters");
            return false;
        }

        if (commandText.length() > 500) {
            layoutCommandText.setError("Command must be 500 characters or less");
            return false;
        }

        return true;
    }

    private boolean isDuplicateNickname(String nickname) {
        try {
            String setId = originalCommand.getCommandSetId();
            CommandSet commandSet = repository.getCommandSet(setId);
            if (commandSet != null) {
                List<Command> commands = commandSet.getCommands();
                for (Command cmd : commands) {
                    // Skip the current command being edited
                    if (cmd.getId().equals(originalCommand.getId())) {
                        continue;
                    }
                    
                    if (cmd.getNickname().equalsIgnoreCase(nickname)) {
                        return true;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return false;
    }

    private String getCurrentTimestamp() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        return sdf.format(new Date());
    }
}
