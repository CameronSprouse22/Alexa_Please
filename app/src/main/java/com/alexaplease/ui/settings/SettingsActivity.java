package com.alexaplease.ui.settings;

import androidx.appcompat.app.AlertDialog;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;

import com.alexaplease.R;
import com.alexaplease.models.CommandSet;
import com.alexaplease.repository.CommandRepository;
import com.alexaplease.repository.SettingsRepository;
import com.alexaplease.services.ExportService;
import com.alexaplease.services.ImportService;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Activity for managing app settings including export/import
 */
public class SettingsActivity extends AppCompatActivity {

    private static final String TAG = "SettingsActivity";
    private static final String DEFAULT_SET_ID = "set_default";

    private MaterialToolbar toolbar;
    private Button btnExport;
    private Button btnImport;
    private TextView txtLastExport;
    private TextView txtLastImport;
    private ProgressBar progressBar;

    private CommandRepository commandRepository;
    private SettingsRepository settingsRepository;
    private ExportService exportService;
    private ImportService importService;

    private ActivityResultLauncher<String> exportLauncher;
    private ActivityResultLauncher<String[]> importLauncher;

    private CommandSet pendingImport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        initializeViews();
        initializeRepositories();
        initializeFilePickers();
        setupToolbar();
        setupListeners();
        updateLastDates();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        btnExport = findViewById(R.id.btnExport);
        btnImport = findViewById(R.id.btnImport);
        txtLastExport = findViewById(R.id.txtLastExport);
        txtLastImport = findViewById(R.id.txtLastImport);
        progressBar = findViewById(R.id.progressBar);
    }

    private void initializeRepositories() {
        commandRepository = new CommandRepository(this);
        settingsRepository = new SettingsRepository(this);
        exportService = new ExportService(this);
        importService = new ImportService(this);
    }

    private void initializeFilePickers() {
        // Export launcher - create document
        exportLauncher = registerForActivityResult(
            new ActivityResultContracts.CreateDocument("application/json"),
            uri -> {
                if (uri != null) {
                    handleExportResult(uri);
                }
            }
        );

        // Import launcher - open document
        importLauncher = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(),
            uri -> {
                if (uri != null) {
                    handleImportResult(uri);
                }
            }
        );
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void setupListeners() {
        btnExport.setOnClickListener(v -> launchExport());
        btnImport.setOnClickListener(v -> launchImport());
    }

    private void launchExport() {
        CommandSet commandSet = commandRepository.getCommandSet(DEFAULT_SET_ID);
        
        if (commandSet == null || commandSet.getCommands().isEmpty()) {
            Toast.makeText(this, "No commands to export", Toast.LENGTH_SHORT).show();
            return;
        }

        String fileName = exportService.getExportFileName(commandSet);
        exportLauncher.launch(fileName);
    }

    private void launchImport() {
        String[] mimeTypes = {"application/json", "text/plain"};
        importLauncher.launch(mimeTypes);
    }

    public void handleExportResult(Uri uri) {
        showProgress(true);

        new Thread(() -> {
            CommandSet commandSet = commandRepository.getCommandSet(DEFAULT_SET_ID);
            
            if (commandSet == null) {
                runOnUiThread(() -> {
                    showProgress(false);
                    Toast.makeText(this, getString(R.string.export_error), 
                        Toast.LENGTH_SHORT).show();
                });
                return;
            }

            try {
                String json = exportService.exportToJson(commandSet);
                
                if (json == null) {
                    throw new Exception(exportService.getLastError());
                }

                // Write to URI using ContentResolver
                OutputStream outputStream = getContentResolver().openOutputStream(uri);
                outputStream.write(json.getBytes());
                outputStream.close();

                // Update last export date
                String timestamp = getCurrentTimestamp();
                settingsRepository.updateLastExportDate(timestamp);

                runOnUiThread(() -> {
                    showProgress(false);
                    Toast.makeText(this, getString(R.string.export_success), 
                        Toast.LENGTH_SHORT).show();
                    updateLastDates();
                });

            } catch (Exception e) {
                Log.e(TAG, "Export failed", e);
                runOnUiThread(() -> {
                    showProgress(false);
                    Toast.makeText(this, getString(R.string.export_error) + ": " + e.getMessage(), 
                        Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    public void handleImportResult(Uri uri) {
        showProgress(true);

        new Thread(() -> {
            try {
                // Read from URI using ContentResolver
                InputStream inputStream = getContentResolver().openInputStream(uri);
                
                // Copy to temp file for ImportService to process
                File tempFile = new File(getCacheDir(), "temp_import.json");
                OutputStream outputStream = new FileOutputStream(tempFile);
                
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
                
                inputStream.close();
                outputStream.close();

                // Validate file size
                if (!importService.validateFileSize(tempFile)) {
                    runOnUiThread(() -> {
                        showProgress(false);
                        Toast.makeText(this, getString(R.string.import_file_too_large), 
                            Toast.LENGTH_SHORT).show();
                    });
                    tempFile.delete();
                    return;
                }

                // Import command set
                CommandSet importedSet = importService.importFromFile(tempFile);
                tempFile.delete();

                if (importedSet == null) {
                    String error = importService.getLastError();
                    runOnUiThread(() -> {
                        showProgress(false);
                        showImportError(error);
                    });
                    return;
                }

                // Check for duplicate nicknames
                CommandSet existingSet = commandRepository.getCommandSet(DEFAULT_SET_ID);
                List<String> duplicates = importService.detectDuplicateNicknames(existingSet, importedSet);

                if (!duplicates.isEmpty()) {
                    // Store pending import and show conflict dialog
                    pendingImport = importedSet;
                    runOnUiThread(() -> {
                        showProgress(false);
                        showConflictDialog(duplicates, importedSet);
                    });
                } else {
                    // No conflicts, merge directly
                    mergeCommands(existingSet, importedSet);
                    
                    runOnUiThread(() -> {
                        showProgress(false);
                        Toast.makeText(this, getString(R.string.import_success), 
                            Toast.LENGTH_SHORT).show();
                        updateLastDates();
                    });
                }

            } catch (Exception e) {
                Log.e(TAG, "Import failed", e);
                runOnUiThread(() -> {
                    showProgress(false);
                    showImportError(e.getMessage());
                });
            }
        }).start();
    }

    public void showConflictDialog(List<String> duplicates, CommandSet importedSet) {
        StringBuilder message = new StringBuilder(getString(R.string.conflict_message));
        message.append("\n\nDuplicate commands:\n");
        
        for (String nickname : duplicates) {
            message.append("• ").append(nickname).append("\n");
        }

        new AlertDialog.Builder(this)
            .setTitle(getString(R.string.conflict_title))
            .setMessage(message.toString())
            .setPositiveButton(getString(R.string.btn_overwrite), (dialog, which) -> {
                overwriteCommands(importedSet);
            })
            .setNegativeButton(getString(R.string.btn_merge), (dialog, which) -> {
                CommandSet existingSet = commandRepository.getCommandSet(DEFAULT_SET_ID);
                mergeCommands(existingSet, importedSet);
                Toast.makeText(this, getString(R.string.import_success), 
                    Toast.LENGTH_SHORT).show();
                updateLastDates();
            })
            .setNeutralButton(android.R.string.cancel, null)
            .show();
    }

    private void overwriteCommands(CommandSet importedSet) {
        // Replace existing command set with imported one
        CommandSet existingSet = commandRepository.getCommandSet(DEFAULT_SET_ID);
        
        // Clear existing commands
        for (int i = existingSet.getCommands().size() - 1; i >= 0; i--) {
            existingSet.removeCommand(existingSet.getCommands().get(i));
        }

        // Add imported commands
        for (int i = 0; i < importedSet.getCommands().size(); i++) {
            existingSet.addCommand(importedSet.getCommands().get(i));
        }

        commandRepository.saveCommandSet(existingSet);
        
        String timestamp = getCurrentTimestamp();
        settingsRepository.updateLastImportDate(timestamp);
        
        Toast.makeText(this, getString(R.string.import_success), Toast.LENGTH_SHORT).show();
        updateLastDates();
    }

    private void mergeCommands(CommandSet existingSet, CommandSet importedSet) {
        // Add non-duplicate commands, skipping any that conflict
        for (int i = 0; i < importedSet.getCommands().size(); i++) {
            try {
                existingSet.addCommand(importedSet.getCommands().get(i));
            } catch (IllegalArgumentException e) {
                // Skip commands with duplicate nicknames
                Log.d(TAG, "Skipping duplicate command: " + e.getMessage());
            }
        }

        commandRepository.saveCommandSet(existingSet);
        
        String timestamp = getCurrentTimestamp();
        settingsRepository.updateLastImportDate(timestamp);
    }

    public void showImportError(String error) {
        String message = error != null ? error : getString(R.string.import_error);
        Toast.makeText(this, getString(R.string.import_error) + ": " + message, 
            Toast.LENGTH_LONG).show();
    }

    private void showProgress(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnExport.setEnabled(!show);
        btnImport.setEnabled(!show);
    }

    private void updateLastDates() {
        String lastExport = settingsRepository.getSettings().getLastExportDate();
        String lastImport = settingsRepository.getSettings().getLastImportDate();

        if (lastExport != null && !lastExport.isEmpty() && !lastExport.equals("Never")) {
            txtLastExport.setText(String.format(
                getString(R.string.settings_last_export), 
                formatTimestamp(lastExport)
            ));
        } else {
            txtLastExport.setText(String.format(
                getString(R.string.settings_last_export), 
                getString(R.string.settings_never)
            ));
        }

        if (lastImport != null && !lastImport.isEmpty() && !lastImport.equals("Never")) {
            txtLastImport.setText(String.format(
                getString(R.string.settings_last_import), 
                formatTimestamp(lastImport)
            ));
        } else {
            txtLastImport.setText(String.format(
                getString(R.string.settings_last_import), 
                getString(R.string.settings_never)
            ));
        }
    }

    private String getCurrentTimestamp() {
        SimpleDateFormat dateFormat = new SimpleDateFormat(
            "yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        return dateFormat.format(new Date());
    }

    private String formatTimestamp(String timestamp) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat(
                "yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
            SimpleDateFormat outputFormat = new SimpleDateFormat(
                "MMM dd, yyyy hh:mm a", Locale.US);
            Date date = inputFormat.parse(timestamp);
            return outputFormat.format(date);
        } catch (Exception e) {
            return timestamp;
        }
    }

    @Override
    public boolean onOptionsItemSelected(@androidx.annotation.NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
