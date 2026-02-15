package com.alexaplease.ui.dialogs;

import android.app.Dialog;
import android.content.Intent;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.os.Bundle;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.alexaplease.R;
import com.alexaplease.models.Command;
import com.alexaplease.models.NFCTagData;
import com.alexaplease.services.NFCService;
import com.alexaplease.utils.AudioHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Dialog fragment for writing commands to NFC tags
 */
public class NFCWriteDialogFragment extends DialogFragment {

    private static final String ARG_COMMAND = "command";

    private Command command;
    private NFCService nfcService;
    private AudioHelper audioHelper;

    // UI elements
    private TextView txtCommandNickname;
    private TextView txtStatus;
    private TextView txtError;
    private CircularProgressIndicator progressIndicator;
    private MaterialButton btnCancel;
    private MaterialButton btnRetry;

    // State tracking
    private boolean writeComplete = false;
    private boolean cancelled = false;
    private boolean showingEnableNFCPrompt = false;
    private boolean waitingForTag = true;
    private String lastError = null;

    public static NFCWriteDialogFragment newInstance(Command command) {
        NFCWriteDialogFragment fragment = new NFCWriteDialogFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_COMMAND, command);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        if (getArguments() != null) {
            command = (Command) getArguments().getSerializable(ARG_COMMAND);
        }

        nfcService = new NFCService(requireContext());
        audioHelper = new AudioHelper(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_nfc_write, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize views
        txtCommandNickname = view.findViewById(R.id.txtCommandNickname);
        txtStatus = view.findViewById(R.id.txtStatus);
        txtError = view.findViewById(R.id.txtError);
        progressIndicator = view.findViewById(R.id.progressIndicator);
        btnCancel = view.findViewById(R.id.btnCancel);
        btnRetry = view.findViewById(R.id.btnRetry);

        // Setup UI
        setupUI();

        // Check NFC availability
        checkNFCStatus();
    }

    private void setupUI() {
        if (command != null) {
            txtCommandNickname.setText(command.getNickname());
        }

        btnCancel.setOnClickListener(v -> {
            cancelled = true;
            dismiss();
        });

        btnRetry.setOnClickListener(v -> retry());
    }

    private void checkNFCStatus() {
        if (!nfcService.isNfcAvailable()) {
            showError(getString(R.string.nfc_not_available));
            btnRetry.setVisibility(View.GONE);
            return;
        }

        if (!nfcService.isNfcEnabled()) {
            onNFCDisabled();
            return;
        }

        // NFC is ready, wait for tag
        waitForTag();
    }

    private void waitForTag() {
        waitingForTag = true;
        txtStatus.setText(R.string.nfc_write_message);
        txtError.setVisibility(View.GONE);
        progressIndicator.setVisibility(View.VISIBLE);
        btnRetry.setVisibility(View.GONE);
    }

    /**
     * Called when a tag is detected
     */
    public void onTagDetected(Tag tag) {
        if (!waitingForTag || writeComplete || cancelled) {
            return;
        }

        waitingForTag = false;

        // Create tag data
        NFCTagData tagData = createTagData();

        // Write to tag
        boolean success = nfcService.writeTag(tag, tagData);

        if (success) {
            onWriteSuccess();
        } else {
            onWriteError(nfcService.getLastError());
        }
    }

    private NFCTagData createTagData() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        String timestamp = sdf.format(new Date());

        return new NFCTagData(
            "1.0",
            "com.alexaplease",
            command.getNickname(),
            command.getAlexaCommandText(),
            timestamp
        );
    }

    /**
     * Called when write succeeds
     */
    public void onWriteSuccess() {
        writeComplete = true;

        if (getActivity() != null && getView() != null) {
            getActivity().runOnUiThread(() -> {
                txtStatus.setText(R.string.nfc_write_success);
                progressIndicator.setVisibility(View.GONE);
                audioHelper.playSuccessSound();

                // Dismiss after short delay
                getView().postDelayed(() -> {
                    if (!cancelled) {
                        dismiss();
                    }
                }, 1000);
            });
        }
    }

    /**
     * Called when write fails
     */
    public void onWriteError(String error) {
        lastError = error;

        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                showError(error != null ? error : getString(R.string.nfc_write_error));
                audioHelper.playErrorSound();
                progressIndicator.setVisibility(View.GONE);
                btnRetry.setVisibility(View.VISIBLE);
            });
        }
    }

    /**
     * Called when NFC is disabled
     */
    public void onNFCDisabled() {
        showingEnableNFCPrompt = true;
        showError(getString(R.string.nfc_disabled_message));
        progressIndicator.setVisibility(View.GONE);
        btnRetry.setText(R.string.btn_enable_nfc);
        btnRetry.setVisibility(View.VISIBLE);

        btnRetry.setOnClickListener(v -> {
            // Open NFC settings
            Intent intent = new Intent(Settings.ACTION_NFC_SETTINGS);
            startActivity(intent);
        });
    }

    /**
     * Retry writing after error
     */
    public void retry() {
        lastError = null;
        showingEnableNFCPrompt = false;
        btnRetry.setText(R.string.btn_retry);
        checkNFCStatus();
    }

    private void showError(String error) {
        txtError.setText(error);
        txtError.setVisibility(View.VISIBLE);
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        dialog.setCanceledOnTouchOutside(false);
        return dialog;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (audioHelper != null) {
            audioHelper.release();
        }
    }

    // Getter methods for testing
    public Command getCommand() {
        return command;
    }

    public boolean isWriteComplete() {
        return writeComplete;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public boolean hasError() {
        return lastError != null;
    }

    public String getLastError() {
        return lastError;
    }

    public boolean isShowingEnableNFCPrompt() {
        return showingEnableNFCPrompt;
    }

    public boolean isWaitingForTag() {
        return waitingForTag;
    }
}
