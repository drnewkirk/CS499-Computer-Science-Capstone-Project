package com.example.warehouseinventory;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

// Adapter for the RecyclerView in MainActivity. 
// Uses ListAdapter for efficient item management and DiffUtil for optimized UI updates.
// Citation: https://developer.android.com/reference/androidx/recyclerview/widget/ListAdapter
// Citation: https://developer.android.com/reference/androidx/recyclerview/widget/DiffUtil
public class InventoryAdapter extends ListAdapter<InventoryItem, InventoryAdapter.InventoryViewHolder> {

    private final OnItemClickListener listener;

    // Interface to handle user interactions within the inventory list items.
    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    public InventoryAdapter(OnItemClickListener listener) {
        super(new InventoryDiffCallback());
        this.listener = listener;
    }

    @NonNull
    @Override
    public InventoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the custom layout for a single inventory item row
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_inventory, parent, false);
        return new InventoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull InventoryViewHolder holder, int position) {
        // Retrieve the item at the current list position
        InventoryItem item = getItem(position);
        
        // Populate the views with item data
        holder.nameText.setText(item.getName());
        holder.qtyText.setText(String.valueOf(item.getQuantity()));
        holder.dateText.setText(item.getDate());

        // Open the detail screen when an inventory row is selected.
        holder.itemView.setOnClickListener(v -> {
            int currentPosition = holder.getBindingAdapterPosition();

            if (currentPosition != RecyclerView.NO_POSITION) {
                listener.onItemClick(currentPosition);
            }
        });
        

    }

    // ViewHolder class that holds references to the UI components for an item row.
    public static class InventoryViewHolder extends RecyclerView.ViewHolder {
        public TextView nameText, qtyText, dateText;


        public InventoryViewHolder(@NonNull View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.itemNameText);
            qtyText = itemView.findViewById(R.id.itemQuantityText);
            dateText = itemView.findViewById(R.id.itemDateText);
        }
    }

    // Utility class that calculates the difference between two lists for optimized UI updates.
    private static class InventoryDiffCallback extends DiffUtil.ItemCallback<InventoryItem> {
        @Override
        public boolean areItemsTheSame(@NonNull InventoryItem oldItem, @NonNull InventoryItem newItem) {
            // Items are the same if they share the same database ID
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull InventoryItem oldItem, @NonNull InventoryItem newItem) {
            // Check if the data content of the items has changed
            return oldItem.equals(newItem);
        }
    }
}
