package ca.streeteats.innovators.smartfoodtrucktracker.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import ca.streeteats.innovators.smartfoodtrucktracker.R;
import ca.streeteats.innovators.smartfoodtrucktracker.models.OrderModel;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private final List<OrderModel> orders;

    public OrderAdapter(List<OrderModel> orders) {
        this.orders = orders;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        OrderModel order = orders.get(position);
        holder.customerName.setText("Customer: " + order.getCustomerName());
        holder.truckName.setText("Truck: " + order.getTruckName());
        holder.items.setText("Items: " + String.join(", ", order.getItems()));
        holder.total.setText("Total: $" + order.getTotal());
        holder.timestamp.setText("Ordered at: " + order.getTimestamp());
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView customerName, truckName, items, total, timestamp;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            customerName = itemView.findViewById(R.id.tv_customer_name);
            truckName = itemView.findViewById(R.id.tv_truck_name);
            items = itemView.findViewById(R.id.tv_items);
            total = itemView.findViewById(R.id.tv_total);
            timestamp = itemView.findViewById(R.id.tv_timestamp);
        }
    }
}
