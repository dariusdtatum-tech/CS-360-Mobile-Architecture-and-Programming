package com.zybooks.inventoryapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

// Binds warehouse items to the 2-column RecyclerView grid cards.
public class InventoryAdapter extends RecyclerView.Adapter<InventoryAdapter.InventoryViewHolder> {

    // Forward card taps back to InventoryActivity so all database writes stay in one place
    public interface OnItemActionListener {
        void onIncrement(int position);
        void onDecrement(int position);
        void onDelete(int position);
        void onEdit(int position);
    }

    private final List<InventoryItem> items;
    private final OnItemActionListener listener;

    public InventoryAdapter(List<InventoryItem> items, OnItemActionListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public InventoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_inventory_card, parent, false);
        return new InventoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull InventoryViewHolder holder, int position) {
        InventoryItem item = items.get(position);
        Context context = holder.itemView.getContext();

        holder.textItemName.setText(item.getName());
        holder.textQuantity.setText(String.valueOf(item.getQuantity()));

        // Hide the location line when an item has no aisle note
        String notes = item.getNotes();
        if (notes.trim().isEmpty()) {
            holder.textItemLocation.setVisibility(View.GONE);
        } else {
            holder.textItemLocation.setVisibility(View.VISIBLE);
            holder.textItemLocation.setText(notes);
        }

        // Switch the card to red alert styling whenever stock hits zero
        boolean isZeroStock = item.getQuantity() == 0;
        if (isZeroStock) {
            holder.cardItem.setCardBackgroundColor(ContextCompat.getColor(context, R.color.alert_red_bg));
            holder.cardItem.setStrokeColor(ContextCompat.getColor(context, R.color.alert_red_border));
            holder.textQuantity.setTextColor(ContextCompat.getColor(context, R.color.alert_red));
            holder.textStockStatus.setText(R.string.zero_stock_badge);
            holder.textStockStatus.setTextColor(ContextCompat.getColor(context, R.color.alert_red));
        } else {
            holder.cardItem.setCardBackgroundColor(ContextCompat.getColor(context, R.color.surface_card));
            holder.cardItem.setStrokeColor(ContextCompat.getColor(context, R.color.border_subtle));
            holder.textQuantity.setTextColor(ContextCompat.getColor(context, R.color.text_primary));
            holder.textStockStatus.setText(R.string.in_stock_badge);
            holder.textStockStatus.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
        }

        // Use getBindingAdapterPosition() so clicks stay accurate after rows are added or deleted
        holder.btnIncrement.setOnClickListener(v -> {
            int adapterPos = holder.getBindingAdapterPosition();
            if (adapterPos != RecyclerView.NO_POSITION) {
                listener.onIncrement(adapterPos);
            }
        });

        holder.btnDecrement.setOnClickListener(v -> {
            int adapterPos = holder.getBindingAdapterPosition();
            if (adapterPos != RecyclerView.NO_POSITION) {
                listener.onDecrement(adapterPos);
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            int adapterPos = holder.getBindingAdapterPosition();
            if (adapterPos != RecyclerView.NO_POSITION) {
                listener.onDelete(adapterPos);
            }
        });

        holder.cardItem.setOnClickListener(v -> {
            int adapterPos = holder.getBindingAdapterPosition();
            if (adapterPos != RecyclerView.NO_POSITION) {
                listener.onEdit(adapterPos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    // Caches view lookups for each inventory card
    static class InventoryViewHolder extends RecyclerView.ViewHolder {
        final MaterialCardView cardItem;
        final TextView textItemName;
        final TextView textItemLocation;
        final TextView textQuantity;
        final TextView textStockStatus;
        final ImageButton btnDelete;
        final MaterialButton btnDecrement;
        final MaterialButton btnIncrement;

        InventoryViewHolder(@NonNull View itemView) {
            super(itemView);
            cardItem = itemView.findViewById(R.id.cardInventoryItem);
            textItemName = itemView.findViewById(R.id.textItemName);
            textItemLocation = itemView.findViewById(R.id.textItemLocation);
            textQuantity = itemView.findViewById(R.id.textQuantity);
            textStockStatus = itemView.findViewById(R.id.textStockStatus);
            btnDelete = itemView.findViewById(R.id.btnDeleteItem);
            btnDecrement = itemView.findViewById(R.id.btnDecrement);
            btnIncrement = itemView.findViewById(R.id.btnIncrement);
        }
    }
}
