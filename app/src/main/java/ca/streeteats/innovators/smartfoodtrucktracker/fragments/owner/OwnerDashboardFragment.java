package ca.streeteats.innovators.smartfoodtrucktracker.fragments.owner;

import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import ca.streeteats.innovators.smartfoodtrucktracker.R;

public class OwnerDashboardFragment extends Fragment {

    private static final String TAG = "OwnerDashboard";

    private TextView tvOwnerName, tvTodayRevenue, tvTodayOrders;
    private SwitchMaterial switchStatus;
    private TextView tvStatusText;
    private LinearLayout llIncomingOrders;
    private FirebaseFirestore db;
    private String uid;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Log.d(TAG, "=== STARTING onCreateView ===");

        try {
            View view = inflater.inflate(R.layout.fragment_home, container, false);
            Log.d(TAG, "✅ Layout inflated successfully");

            // Initialize Firebase
            db = FirebaseFirestore.getInstance();
            uid = FirebaseAuth.getInstance().getUid();
            Log.d(TAG, "✅ Firebase initialized - UID: " + uid);

            // Initialize views
            initializeViews(view);

            // Set up basic functionality
            setupBasicClickListeners();

            // Load data
            if (uid != null) {
                loadBasicData();
            }

            Log.d(TAG, "🎉 onCreateView completed successfully");
            return view;

        } catch (Exception e) {
            Log.e(TAG, "💥💥💥 CRASH in onCreateView: " + e.getMessage(), e);
            TextView errorView = new TextView(getContext());
            errorView.setText("Error: " + e.getMessage());
            errorView.setPadding(50, 50, 50, 50);
            return errorView;
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume called - refreshing data");
        if (uid != null) {
            loadBasicData();
        }
    }

    private void initializeViews(View view) {
        try {
            tvOwnerName = view.findViewById(R.id.tvOwnerName);
            tvTodayRevenue = view.findViewById(R.id.tvTodayRevenue);
            tvTodayOrders = view.findViewById(R.id.tvTodayOrders);
            switchStatus = view.findViewById(R.id.switchStatus);
            tvStatusText = view.findViewById(R.id.tvStatusText);
            llIncomingOrders = view.findViewById(R.id.ll_incoming_orders);

            Log.d(TAG, "✅ Basic views initialized");
            Log.d(TAG, "llIncomingOrders: " + (llIncomingOrders != null ? "Found" : "Not found"));

            // Set default values
            if (tvOwnerName != null) tvOwnerName.setText("Newkarin's TacoTruck");
            if (tvTodayRevenue != null) tvTodayRevenue.setText("$0.00");
            if (tvTodayOrders != null) tvTodayOrders.setText("0");

            // Hide sample order card if it exists
            View sampleOrderCard = view.findViewById(R.id.sampleOrderCard);
            if (sampleOrderCard != null) {
                sampleOrderCard.setVisibility(View.GONE);
                Log.d(TAG, "✅ Hidden sample order card");
            }

        } catch (Exception e) {
            Log.e(TAG, "Error in initializeViews", e);
        }
    }

    private void setupBasicClickListeners() {
        try {
            if (switchStatus != null) {
                switchStatus.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    updateStatusUI(isChecked);
                    updateTruckStatusInFirebase(isChecked);
                });
            }
            Log.d(TAG, "✅ Click listeners set up");
        } catch (Exception e) {
            Log.e(TAG, "Error setting up click listeners", e);
        }
    }

    private void updateStatusUI(boolean isOpen) {
        try {
            if (tvStatusText != null) {
                tvStatusText.setText(isOpen ? "OPEN" : "CLOSED");
                int colorId = isOpen ? R.color.green : R.color.red;
                if (getResources() != null) {
                    tvStatusText.setTextColor(getResources().getColor(colorId, null));
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error updating status UI", e);
        }
    }

    private void updateTruckStatusInFirebase(boolean isOpen) {
        if (uid == null) return;

        try {
            db.collection("trucks").document(uid)
                    .update("open", isOpen)
                    .addOnSuccessListener(aVoid -> {
                        Log.d(TAG, "✅ Truck status updated to: " + isOpen);
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Failed to update truck status", e);
                        if (getContext() != null) {
                            Toast.makeText(getContext(), "Failed to update status", Toast.LENGTH_SHORT).show();
                        }
                    });
        } catch (Exception e) {
            Log.e(TAG, "Error updating truck status", e);
        }
    }

    private void loadBasicData() {
        if (uid == null) {
            Log.w(TAG, "UID is null, cannot load data");
            return;
        }

        Log.d(TAG, "Loading basic data...");
        loadTodaysRevenue();
        loadTodaysOrderCount();
        loadIncomingOrders(); // NEW: Load incoming orders
    }

    private void loadTodaysRevenue() {
        try {
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            Log.d(TAG, "Loading revenue for: " + today);

            db.collection("orders")
                    .whereEqualTo("truckId", uid)
                    .whereEqualTo("date", today)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        try {
                            double totalRevenue = 0.0;
                            Log.d(TAG, "Found " + queryDocumentSnapshots.size() + " orders for revenue");

                            for (DocumentSnapshot doc : queryDocumentSnapshots) {
                                Double amount = doc.getDouble("totalAmount");
                                String status = doc.getString("status");
                                Log.d(TAG, "Order " + doc.getId() + ": $" + amount + " - " + status);

                                if (amount != null) {
                                    totalRevenue += amount;
                                }
                            }

                            String revenueText = String.format(Locale.getDefault(), "$%.2f", totalRevenue);
                            Log.d(TAG, "Total revenue: " + revenueText);

                            if (tvTodayRevenue != null) {
                                tvTodayRevenue.setText(revenueText);
                            }

                        } catch (Exception e) {
                            Log.e(TAG, "Error processing revenue data", e);
                        }
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Failed to load revenue", e);
                        if (tvTodayRevenue != null) {
                            tvTodayRevenue.setText("$0.00");
                        }
                    });
        } catch (Exception e) {
            Log.e(TAG, "Error in loadTodaysRevenue", e);
        }
    }

    private void loadTodaysOrderCount() {
        try {
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            Log.d(TAG, "Loading order count for: " + today);

            db.collection("orders")
                    .whereEqualTo("truckId", uid)
                    .whereEqualTo("date", today)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        try {
                            int orderCount = queryDocumentSnapshots.size();
                            Log.d(TAG, "Order count: " + orderCount);

                            if (tvTodayOrders != null) {
                                tvTodayOrders.setText(String.valueOf(orderCount));
                            }

                        } catch (Exception e) {
                            Log.e(TAG, "Error processing order count", e);
                        }
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Failed to load order count", e);
                        if (tvTodayOrders != null) {
                            tvTodayOrders.setText("0");
                        }
                    });
        } catch (Exception e) {
            Log.e(TAG, "Error in loadTodaysOrderCount", e);
        }
    }

    // NEW METHOD: Load and display incoming orders
    private void loadIncomingOrders() {
        if (uid == null || llIncomingOrders == null) {
            Log.w(TAG, "Cannot load incoming orders - uid or container is null");
            return;
        }

        Log.d(TAG, "Loading incoming orders...");

        // Clear existing orders
        llIncomingOrders.removeAllViews();

        // Query for pending orders
        db.collection("orders")
                .whereEqualTo("truckId", uid)
                .whereEqualTo("status", "pending")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    try {
                        Log.d(TAG, "Found " + queryDocumentSnapshots.size() + " pending orders");

                        if (queryDocumentSnapshots.isEmpty()) {
                            // Show "no orders" message
                            TextView noOrdersText = new TextView(getContext());
                            noOrdersText.setText("No pending orders");
                            noOrdersText.setTextColor(getResources().getColor(android.R.color.darker_gray, null));
                            noOrdersText.setPadding(16, 16, 16, 16);
                            noOrdersText.setTextSize(14);
                            llIncomingOrders.addView(noOrdersText);
                            return;
                        }

                        // Add each pending order
                        for (DocumentSnapshot doc : queryDocumentSnapshots) {
                            Log.d(TAG, "Adding pending order: " + doc.getId());
                            addOrderToUI(doc);
                        }

                    } catch (Exception e) {
                        Log.e(TAG, "Error processing incoming orders", e);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to load incoming orders", e);
                });
    }

    // NEW METHOD: Add order to UI
    private void addOrderToUI(DocumentSnapshot orderDoc) {
        if (llIncomingOrders == null || getContext() == null) return;

        try {
            // Get order data
            String orderId = orderDoc.getId();
            String customerName = orderDoc.getString("customerName");
            String items = orderDoc.getString("items");
            Double totalAmount = orderDoc.getDouble("totalAmount");

            Log.d(TAG, "Creating UI for order: " + orderId);
            Log.d(TAG, "Customer: " + customerName + ", Items: " + items + ", Total: $" + totalAmount);

            // Create order card
            LinearLayout orderCard = new LinearLayout(getContext());
            orderCard.setOrientation(LinearLayout.HORIZONTAL);
            orderCard.setPadding(24, 16, 24, 16);
            orderCard.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));

            // Add margin
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) orderCard.getLayoutParams();
            params.setMargins(0, 0, 0, 12);
            orderCard.setLayoutParams(params);

            // Set background
            orderCard.setBackgroundColor(getResources().getColor(android.R.color.white, null));
            orderCard.setElevation(4);

            // Order text
            TextView orderText = new TextView(getContext());
            String displayText = String.format("Order #%s - %s ($%.2f)",
                    orderId.substring(0, Math.min(orderId.length(), 6)),
                    items != null ? items : "Unknown items",
                    totalAmount != null ? totalAmount : 0.0);

            orderText.setText(displayText);
            orderText.setTextColor(getResources().getColor(android.R.color.black, null));
            orderText.setTextSize(14);
            orderText.setTypeface(null, Typeface.BOLD);

            LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
            orderText.setLayoutParams(textParams);

            // Accept button
            Button acceptButton = new Button(getContext());
            acceptButton.setText("ACCEPT");
            acceptButton.setTextColor(getResources().getColor(android.R.color.white, null));
            acceptButton.setBackgroundTintList(ColorStateList.valueOf(
                    getResources().getColor(R.color.green, null)));
            acceptButton.setTextSize(12);

            LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            acceptButton.setLayoutParams(buttonParams);

            // Accept button click
            acceptButton.setOnClickListener(v -> {
                Log.d(TAG, "Accepting order: " + orderId);
                acceptOrder(orderId);
            });

            // Add to card
            orderCard.addView(orderText);
            orderCard.addView(acceptButton);

            // Add to container
            llIncomingOrders.addView(orderCard);
            Log.d(TAG, "✅ Added order card to UI");

        } catch (Exception e) {
            Log.e(TAG, "Error adding order to UI", e);
        }
    }

    // NEW METHOD: Accept order
    private void acceptOrder(String orderId) {
        Log.d(TAG, "Accepting order: " + orderId);

        db.collection("orders").document(orderId)
                .update("status", "accepted")
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "✅ Order accepted successfully");
                    if (getContext() != null) {
                        Toast.makeText(getContext(), "Order accepted!", Toast.LENGTH_SHORT).show();
                    }
                    // Refresh the dashboard
                    loadBasicData();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to accept order", e);
                    if (getContext() != null) {
                        Toast.makeText(getContext(), "Failed to accept order", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}