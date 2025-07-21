package ca.streeteats.innovators.smartfoodtrucktracker.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

import ca.streeteats.innovators.smartfoodtrucktracker.R;
import ca.streeteats.innovators.smartfoodtrucktracker.models.MenuItem;

public class MenuItemAdapter extends RecyclerView.Adapter<MenuItemAdapter.MenuItemViewHolder> {

    private List<MenuItem> menuItems;
    private OnItemClickListener editClickListener;
    private OnItemClickListener deleteClickListener;

    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    public MenuItemAdapter(List<MenuItem> menuItems, OnItemClickListener editListener, OnItemClickListener deleteListener) {
        this.menuItems = menuItems;
        this.editClickListener = editListener;
        this.deleteClickListener = deleteListener;
    }

    @NonNull
    @Override
    public MenuItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_menu_card, parent, false);
        return new MenuItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuItemViewHolder holder, int position) {
        MenuItem item = menuItems.get(position);

        holder.tvItemName.setText(item.getName());
        holder.tvItemDescription.setText(item.getDescription());

        // Format price
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.US);
        holder.tvItemPrice.setText(currencyFormat.format(item.getPrice()));

        holder.chipCategory.setText(item.getCategory());

        // Set availability chip appearance
        if (item.isAvailable()) {
            holder.chipAvailability.setText("Available");
            holder.chipAvailability.setChipBackgroundColorResource(R.color.green);
            holder.chipAvailability.setTextColor(holder.itemView.getContext().getColor(android.R.color.white));
        } else {
            holder.chipAvailability.setText("Unavailable");
            holder.chipAvailability.setChipBackgroundColorResource(R.color.red);
            holder.chipAvailability.setTextColor(holder.itemView.getContext().getColor(android.R.color.white));
        }

        // Set click listeners
        holder.btnEdit.setOnClickListener(v -> {
            if (editClickListener != null) {
                editClickListener.onItemClick(holder.getAdapterPosition());
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (deleteClickListener != null) {
                deleteClickListener.onItemClick(holder.getAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        return menuItems.size();
    }

    public static class MenuItemViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardView;
        TextView tvItemName, tvItemDescription, tvItemPrice;
        Chip chipCategory, chipAvailability;
        ImageButton btnEdit, btnDelete;

        public MenuItemViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (MaterialCardView) itemView;
            tvItemName = itemView.findViewById(R.id.tvItemName);
            tvItemDescription = itemView.findViewById(R.id.tvItemDescription);
            tvItemPrice = itemView.findViewById(R.id.tvItemPrice);
            chipCategory = itemView.findViewById(R.id.chipCategory);
            chipAvailability = itemView.findViewById(R.id.chipAvailability);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}