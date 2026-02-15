package com.alexaplease.ui.main;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.alexaplease.R;
import com.alexaplease.models.Command;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter for displaying Command items
 */
public class CommandListAdapter extends RecyclerView.Adapter<CommandListAdapter.CommandViewHolder> {

    private Context context;
    private List<Command> commands;
    private OnCommandClickListener clickListener;
    private OnWriteButtonClickListener writeButtonClickListener;
    private OnEditButtonClickListener editButtonClickListener;

    /**
     * Interface for handling command item clicks
     */
    public interface OnCommandClickListener {
        void onCommandClick(Command command);
    }

    /**
     * Interface for handling write button clicks
     */
    public interface OnWriteButtonClickListener {
        void onWriteButtonClick(Command command);
    }

    /**
     * Interface for handling edit button clicks
     */
    public interface OnEditButtonClickListener {
        void onEditButtonClick(Command command);
    }

    public CommandListAdapter(Context context, List<Command> commands) {
        this.context = context;
        this.commands = commands != null ? new ArrayList<>(commands) : new ArrayList<>();
    }

    @NonNull
    @Override
    public CommandViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_command, parent, false);
        return new CommandViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CommandViewHolder holder, int position) {
        Command command = commands.get(position);
        holder.bind(command, clickListener, writeButtonClickListener, editButtonClickListener);
    }

    @Override
    public int getItemCount() {
        return commands.size();
    }

    /**
     * Update the command list and refresh the adapter
     */
    public void updateCommands(List<Command> newCommands) {
        this.commands = newCommands != null ? new ArrayList<>(newCommands) : new ArrayList<>();
        notifyDataSetChanged();
    }

    /**
     * Set click listener for command items
     */
    public void setOnCommandClickListener(OnCommandClickListener listener) {
        this.clickListener = listener;
    }

    /**
     * Set click listener for write buttons
     */
    public void setOnWriteButtonClickListener(OnWriteButtonClickListener listener) {
        this.writeButtonClickListener = listener;
    }

    /**
     * Set click listener for edit buttons
     */
    public void setOnEditButtonClickListener(OnEditButtonClickListener listener) {
        this.editButtonClickListener = listener;
    }

    /**
     * Get the current click listener
     */
    public OnCommandClickListener getOnCommandClickListener() {
        return clickListener;
    }

    /**
     * Get command at specific position
     */
    public Command getCommand(int position) {
        if (position >= 0 && position < commands.size()) {
            return commands.get(position);
        }
        return null;
    }

    /**
     * Remove command at specific position
     */
    public void removeCommand(int position) {
        if (position >= 0 && position < commands.size()) {
            commands.remove(position);
            notifyItemRemoved(position);
        }
    }

    /**
     * ViewHolder class for command items
     */
    public static class CommandViewHolder extends RecyclerView.ViewHolder {
        private MaterialCardView cardCommand;
        private TextView txtNickname;
        private TextView txtCommand;
        private View activeIndicator;
        private android.widget.ImageButton btnEdit;
        private android.widget.ImageButton btnWrite;

        public CommandViewHolder(@NonNull View itemView) {
            super(itemView);
            cardCommand = itemView.findViewById(R.id.cardCommand);
            txtNickname = itemView.findViewById(R.id.txtNickname);
            txtCommand = itemView.findViewById(R.id.txtCommand);
            activeIndicator = itemView.findViewById(R.id.activeIndicator);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnWrite = itemView.findViewById(R.id.btnWrite);
        }

        public void bind(Command command, OnCommandClickListener listener, OnWriteButtonClickListener writeListener, OnEditButtonClickListener editListener) {
            txtNickname.setText(command.getNickname());
            txtCommand.setText(command.getAlexaCommandText());
            
            // Show/hide active indicator
            activeIndicator.setVisibility(command.isActive() ? View.VISIBLE : View.GONE);

            // Set click listener
            if (listener != null) {
                cardCommand.setOnClickListener(v -> listener.onCommandClick(command));
            }

            // Set edit button listener
            if (editListener != null) {
                btnEdit.setOnClickListener(v -> editListener.onEditButtonClick(command));
            }

            // Set write button listener
            if (writeListener != null) {
                btnWrite.setOnClickListener(v -> writeListener.onWriteButtonClick(command));
            }
        }
    }
}
