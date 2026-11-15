package com.example.warehouseinventory;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import java.util.Objects;

// Adapter for the Log RecyclerView used in the Full Report screen.
// Manages the display of inventory audit logs using ListAdapter for optimal performance.
public class LogAdapter extends ListAdapter<LogEntry, LogAdapter.LogViewHolder> {

    public LogAdapter() {
        super(new LogDiffCallback());
    }

    @NonNull
    @Override
    public LogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the layout for a single log entry row
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_log, parent, false);
        return new LogViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LogViewHolder holder, int position) {
        // Map data from the LogEntry object to the UI components in the ViewHolder
        LogEntry entry = getItem(position);
        holder.itemName.setText(entry.getItemName());
        holder.event.setText(entry.getEvent());
        holder.qty.setText(String.valueOf(entry.getQty()));
        holder.user.setText(entry.getUser());
        holder.timestamp.setText(entry.getTimestamp());
    }

    // ViewHolder class that stores references to the views for each log entry row.
    public static class LogViewHolder extends RecyclerView.ViewHolder {
        public TextView itemName, event, qty, user, timestamp;

        public LogViewHolder(@NonNull View itemView) {
            super(itemView);
            itemName = itemView.findViewById(R.id.logItemName);
            event = itemView.findViewById(R.id.logEvent);
            qty = itemView.findViewById(R.id.logQty);
            user = itemView.findViewById(R.id.logUser);
            timestamp = itemView.findViewById(R.id.logTime);
        }
    }

    // Callback used by ListAdapter to calculate updates between list states efficiently.
    private static class LogDiffCallback extends DiffUtil.ItemCallback<LogEntry> {
        @Override
        public boolean areItemsTheSame(@NonNull LogEntry oldItem, @NonNull LogEntry newItem) {
            // Uniquely identify log entries using a combination of timestamp and item name
            return Objects.equals(oldItem.getTimestamp(), newItem.getTimestamp()) &&
                   Objects.equals(oldItem.getItemName(), newItem.getItemName());
        }

        @Override
        public boolean areContentsTheSame(@NonNull LogEntry oldItem, @NonNull LogEntry newItem) {
            // Determine if the content of a specific log entry has changed
            return oldItem.equals(newItem);
        }
    }
}
