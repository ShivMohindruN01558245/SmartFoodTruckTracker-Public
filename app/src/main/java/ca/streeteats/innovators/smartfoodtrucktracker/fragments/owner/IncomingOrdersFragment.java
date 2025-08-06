package ca.streeteats.innovators.smartfoodtrucktracker.fragments.owner;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

import ca.streeteats.innovators.smartfoodtrucktracker.R;
import ca.streeteats.innovators.smartfoodtrucktracker.adapters.IncomingOrdersAdapter;
import ca.streeteats.innovators.smartfoodtrucktracker.models.Order;

public class IncomingOrdersFragment extends Fragment implements IncomingOrdersAdapter.OnOrderActionListener {

    private static final String TAG = "IncomingOrders";

    private RecyclerView rvIncomingOrders;
    private LinearLayout llEmptyState;
    private SwipeRefreshLayout swipeRefresh;

    private IncomingOrdersAdapter ordersAdapter;
    private List<Order> ordersList;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private ListenerRegistration ordersListener;
    private String truckId;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        ordersList = new ArrayList<>();

        // Get truck ID (should be same as user ID for owners)
        truckId = auth.getCurrentUser().getUid();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_incoming_orders, container, false);

        initializeViews(view);
        setupRecyclerView();
        loadIncomingOrders();

        return view;
    }

    private void initializeViews(View view) {
        rvIncomingOrders = view.findViewById(R.id.rv_incoming_orders);
        llEmptyState = view.findViewById(R.id.ll_empty_state);
        swipeRefresh = view.findViewById(R.id.swipe_refresh);

        swipeRefresh.setOnRefreshListener(this::loadIncomingOrders);
        swipeRefresh.setColorSchemeColors(getResources().getColor(R.color.primary_green));
    }

    private void setupRecyclerView() {
        ordersAdapter = new IncomingOrdersAdapter(ordersList, this);
        rvIncomingOrders.setLayoutManager(new LinearLayoutManager(getContext()));
        rvIncomingOrders.setAdapter(ordersAdapter);
    }

    private void loadIncomingOrders() {
        Log.d(TAG, "Loading incoming orders for truck: " + truckId);

        // Listen for real-time updates
        ordersListener = db.collection("trucks")
                .document(truckId)
                .collection("incomingOrders")
                .orderBy("orderTime", Query.Direction.DESCENDING)
                .addSnapshotListener((queryDocumentSnapshots, e) -> {
                    swipeRefresh.setRefreshing(false);

                    if (e != null) {
                        Log.e(TAG, "Error loading orders", e);
                        Toast.makeText(getContext(), "Error loading orders", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (queryDocumentSnapshots != null) {
                        ordersList.clear();

                        for (DocumentSnapshot doc : queryDocumentSnapshots) {
                            Order order = doc.toObject(Order.class);
                            if (order != null) {
                                order.setOrderId(doc.getId());
                                ordersList.add(order);
                            }
                        }

                        ordersAdapter.notifyDataSetChanged();
                        updateEmptyState();

                        Log.d(TAG, "Loaded " + ordersList.size() + " orders");
                    }
                });
    }

    private void updateEmptyState() {
        if (ordersList.isEmpty()) {
            rvIncomingOrders.setVisibility(View.GONE);
            llEmptyState.setVisibility(View.VISIBLE);
        } else {
            rvIncomingOrders.setVisibility(View.VISIBLE);
            llEmptyState.setVisibility(View.GONE);
        }
    }

    @Override
    public void onAcceptOrder(Order order) {
        updateOrderStatus(order, "confirmed");
    }

    @Override
    public void onRejectOrder(Order order) {
        updateOrderStatus(order, "cancelled");
    }

    @Override
    public void onMarkReady(Order order) {
        updateOrderStatus(order, "ready");
    }

    @Override
    public void onMarkCompleted(Order order) {
        updateOrderStatus(order, "completed");
    }

    private void updateOrderStatus(Order order, String newStatus) {
        Log.d(TAG, "Updating order " + order.getOrderId() + " to status: " + newStatus);

        // Update in truck's incoming orders
        db.collection("trucks").document(truckId)
                .collection("incomingOrders").document(order.getOrderId())
                .update("status", newStatus, "lastUpdated", System.currentTimeMillis())
                .addOnSuccessListener(aVoid -> {
                    // Also update in main orders collection
                    db.collection("orders").document(order.getOrderId())
                            .update("status", newStatus, "lastUpdated", System.currentTimeMillis());

                    // Also update in customer's orders
                    db.collection("users").document(order.getCustomerId())
                            .collection("orders").document(order.getOrderId())
                            .update("status", newStatus, "lastUpdated", System.currentTimeMillis());

                    String message = getStatusUpdateMessage(newStatus);
                    Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to update order status", e);
                    Toast.makeText(getContext(), "Failed to update order", Toast.LENGTH_SHORT).show();
                });
    }

    private String getStatusUpdateMessage(String status) {
        switch (status) {
            case "confirmed":
                return "Order accepted and is being prepared";
            case "cancelled":
                return "Order has been cancelled";
            case "ready":
                return "Order is ready for pickup";
            case "completed":
                return "Order completed";
            default:
                return "Order updated";
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (ordersListener != null) {
            ordersListener.remove();
        }
    }
}