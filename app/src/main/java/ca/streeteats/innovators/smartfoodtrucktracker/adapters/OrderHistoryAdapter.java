package ca.streeteats.innovators.smartfoodtrucktracker.adapters;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.List;
import java.util.Locale;

import ca.streeteats.innovators.smartfoodtrucktracker.R;
import ca.streeteats.innovators.smartfoodtrucktracker.models.Order;
import ca.streeteats.innovators.smartfoodtrucktracker.models.OrderItem;

public class OrderHistoryAdapter extends RecyclerView.Adapter<OrderHistoryAdapter.ViewHolder> {

    private List<Order> orders;
    private OnOrderClickListener listener;

    public interface OnOrderClickListener {
        void onTrackOrder(Order order);
        void onContactTruck(Order order);
        void onReorder(Order order);
    }

    public OrderHistoryAdapter(List<Order> orders, OnOrderClickListener listener) {
        this.orders = orders;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Order order = orders.get(position);
        holder.bind(order);
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTruckName, tvOrderDate, tvOrderStatus, tvOrderNumber, tvTotalPrice;
        LinearLayout orderItemsContainer, actionButtonsContainer;
        MaterialButton btnTrackOrder, btnContactTruck, btnReorder;

        ViewHolder(View itemView) {
            super(itemView);
            tvTruckName = itemView.findViewById(R.id.tvTruckName);
            tvOrderDate = itemView.findViewById(R.id.tvOrderDate);
            tvOrderStatus = itemView.findViewById(R.id.tvOrderStatus);
            tvOrderNumber = itemView.findViewById(R.id.tvOrderNumber);
            tvTotalPrice = itemView.findViewById(R.id.tvTotalPrice);
            orderItemsContainer = itemView.findViewById(R.id.orderItemsContainer);
            actionButtonsContainer = itemView.findViewById(R.id.actionButtonsContainer);
            btnTrackOrder = itemView.findViewById(R.id.btnTrackOrder);
            btnContactTruck = itemView.findViewById(R.id.btnContactTruck);
            btnReorder = itemView.findViewById(R.id.btnReorder);
        }

        void bind(Order order) {
            tvTruckName.setText(order.getTruckName());
            tvOrderDate.setText(order.getOrderDate());
            tvOrderNumber.setText("Order #" + order.getOrderNumber());
            tvTotalPrice.setText(String.format(Locale.US, "$%.2f", order.getTotalPrice()));

            // Set status with color
            tvOrderStatus.setText(order.getStatus().getDisplayName());
            GradientDrawable background = (GradientDrawable) tvOrderStatus.getBackground();
            if (background != null) {
                background.setColor(Color.parseColor(order.getStatus().getColorHex()));
            }

            // Clear and add order items
            orderItemsContainer.removeAllViews();
            for (OrderItem item : order.getItems()) {
                LinearLayout itemLayout = new LinearLayout(itemView.getContext());
                itemLayout.setOrientation(LinearLayout.HORIZONTAL);
                itemLayout.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT));
                itemLayout.setPadding(0, 0, 0, 8);

                // Quantity
                TextView quantityText = new TextView(itemView.getContext());
                quantityText.setText(item.getQuantity() + "x");
                quantityText.setTextColor(Color.parseColor("#FC350B"));
                quantityText.setTextSize(14);
                quantityText.setTypeface(null, android.graphics.Typeface.BOLD);
                LinearLayout.LayoutParams quantityParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                quantityParams.setMarginEnd(16);
                quantityText.setLayoutParams(quantityParams);

                // Item name
                TextView nameText = new TextView(itemView.getContext());
                nameText.setText(item.getItemName());
                nameText.setTextColor(Color.parseColor("#333333"));
                nameText.setTextSize(14);
                LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
                nameText.setLayoutParams(nameParams);

                // Price
                TextView priceText = new TextView(itemView.getContext());
                priceText.setText(String.format(Locale.US, "$%.2f", item.getTotalPrice()));
                priceText.setTextColor(Color.parseColor("#333333"));
                priceText.setTextSize(14);

                itemLayout.addView(quantityText);
                itemLayout.addView(nameText);
                itemLayout.addView(priceText);

                orderItemsContainer.addView(itemLayout);
            }

            // Show/hide buttons based on order status
            if (order.getStatus() == Order.OrderStatus.DELIVERED ||
                    order.getStatus() == Order.OrderStatus.CANCELLED) {
                // Completed order - show reorder button
                actionButtonsContainer.setVisibility(View.GONE);
                btnReorder.setVisibility(View.VISIBLE);
            } else {
                // Active order - show track and contact buttons
                actionButtonsContainer.setVisibility(View.VISIBLE);
                btnReorder.setVisibility(View.GONE);
            }

            // Set click listeners
            btnTrackOrder.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onTrackOrder(order);
                }
            });

            btnContactTruck.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onContactTruck(order);
                }
            });

            btnReorder.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onReorder(order);
                }
            });
        }
    }
}