package ca.streeteats.innovators.smartfoodtrucktracker.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import ca.streeteats.innovators.smartfoodtrucktracker.R;
import ca.streeteats.innovators.smartfoodtrucktracker.models.Order;

public class IncomingOrdersAdapter extends RecyclerView.Adapter<IncomingOrdersAdapter.OrderViewHolder> {

    private List<Order> ordersList;
    private OnOrderActionListener listener;

    public interface OnOrderActionListener {
        void onAcceptOrder(Order order);
        void onRejectOrder(Order order);
        void onMarkReady(Order order);
        void onMarkCompleted(Order order);
    }

    public IncomingOrdersAdapter(List<Order> ordersList, OnOrderActionListener listener) {
        this.ordersList = ordersList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_incoming_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = ordersList.get(position);
        holder.bind(order);
    }

    @Override
    public int getItemCount() {
        return ordersList.size();
    }

    class OrderViewHolder extends RecyclerView.ViewHolder {
        private MaterialCardView cardView;
        private TextView tvOrderId, tvCustomerName, tvOrderTime, tvTotalAmount, tvStatus;
        private TextView tvCustomerPhone, tvPaymentMethod, tvCustomerNotes, tvOrderItems;
        private MaterialButton btnAccept, btnReject, btnMarkReady, btnMarkCompleted;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.card_order);
            tvOrderId = itemView.findViewById(R.id.tv_order_id);
            tvCustomerName = itemView.findViewById(R.id.tv_customer_name);
            tvOrderTime = itemView.findViewById(R.id.tv_order_time);
            tvTotalAmount = itemView.findViewById(R.id.tv_total_amount);
            tvStatus = itemView.findViewById(R.id.tv_status);
            tvCustomerPhone = itemView.findViewById(R.id.tv_customer_phone);
            tvPaymentMethod = itemView.findViewById(R.id.tv_payment_method);
            tvCustomerNotes = itemView.findViewById(R.id.tv_customer_notes);
            tvOrderItems = itemView.findViewById(R.id.tv_order_items);

            btnAccept = itemView.findViewById(R.id.btn_accept);
            btnReject = itemView.findViewById(R.id.btn_reject);
            btnMarkReady = itemView.findViewById(R.id.btn_mark_ready);
            btnMarkCompleted = itemView.findViewById(R.id.btn_mark_completed);
        }

        public void bind(Order order) {
            // Basic order info
            tvOrderId.setText("Order #" + order.getOrderId().substring(0, 8).toUpperCase());
            tvCustomerName.setText(order.getCustomerName());
            tvTotalAmount.setText(String.format("$%.2f", order.getTotalAmount()));
            tvStatus.setText(order.getStatusDisplayName());
            tvStatus.setTextColor(order.getStatusColor());

            // Format and display order time
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault());
            tvOrderTime.setText(sdf.format(new Date(order.getOrderTime())));

            // Customer details
            tvCustomerPhone.setText("📞 " + order.getCustomerPhone());
            tvPaymentMethod.setText("💳 " + order.getPaymentMethod());

            // Customer notes (show only if not empty)
            if (order.getCustomerNotes().isEmpty()) {
                tvCustomerNotes.setVisibility(View.GONE);
            } else {
                tvCustomerNotes.setVisibility(View.VISIBLE);
                tvCustomerNotes.setText("📝 " + order.getCustomerNotes());
            }

            // Order items summary
            StringBuilder itemsText = new StringBuilder();
            if (order.getItems() != null) {
                for (Map<String, Object> item : order.getItems()) {
                    String name = (String) item.get("name");
                    Long quantity = (Long) item.get("quantity");
                    if (name != null && quantity != null) {
                        itemsText.append("• ").append(quantity).append("x ").append(name).append("\n");
                    }
                }
            }
            tvOrderItems.setText(itemsText.toString().trim());

            // Button visibility based on status
            setupButtons(order);
        }

        private void setupButtons(Order order) {
            // Hide all buttons first
            btnAccept.setVisibility(View.GONE);
            btnReject.setVisibility(View.GONE);
            btnMarkReady.setVisibility(View.GONE);
            btnMarkCompleted.setVisibility(View.GONE);

            String status = order.getStatus();

            switch (status) {
                case "pending":
                    // Show accept/reject buttons for new orders
                    btnAccept.setVisibility(View.VISIBLE);
                    btnReject.setVisibility(View.VISIBLE);

                    btnAccept.setOnClickListener(v -> {
                        if (listener != null) listener.onAcceptOrder(order);
                    });
                    btnReject.setOnClickListener(v -> {
                        if (listener != null) listener.onRejectOrder(order);
                    });
                    break;

                case "confirmed":
                case "preparing":
                    // Show mark ready button for confirmed orders
                    btnMarkReady.setVisibility(View.VISIBLE);

                    btnMarkReady.setOnClickListener(v -> {
                        if (listener != null) listener.onMarkReady(order);
                    });
                    break;

                case "ready":
                    // Show mark completed button for ready orders
                    btnMarkCompleted.setVisibility(View.VISIBLE);

                    btnMarkCompleted.setOnClickListener(v -> {
                        if (listener != null) listener.onMarkCompleted(order);
                    });
                    break;

                case "completed":
                case "cancelled":
                    // No buttons for final states
                    break;
            }
        }
    }
}