package ca.streeteats.innovators.smartfoodtrucktracker.fragments.owner;

import android.app.AlertDialog;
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
import androidx.navigation.Navigation;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import ca.streeteats.innovators.smartfoodtrucktracker.R;
import ca.streeteats.innovators.smartfoodtrucktracker.models.FoodTruck;

public class OwnerDashboardFragment extends Fragment {

    private static final String TAG = "OwnerDashboard";

    private TextView tvOwnerName, tvTodayRevenue, tvTodayOrders, tvViewAllOrders;
    private SwitchMaterial switchStatus;
    private TextView tvStatusText;
    private LinearLayout activeOrdersContainer, llIncomingOrders;
    private MaterialCardView cardMenuManagement, cardAnalytics, cardLocation, cardReviews, cardTruckInfo, cardSensorReadings;

    // Add the new dynamic TextViews
    private TextView tvOrdersToday, tvTodaysRevenue;

    private static final String STATUS_OPEN = "OPEN";
    private static final String STATUS_CLOSED = "CLOSED";

    private FirebaseFirestore db;
    private String uid;
    private FoodTruck currentTruck;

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

            // Set up click listeners (including navigation)
            setupClickListeners();

            // Check and create truck
            checkAndCreateTruck();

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
            refreshDashboardData();
        }
    }

    private void initializeViews(View view) {
        try {
            tvOwnerName = view.findViewById(R.id.tvOwnerName);
            tvStatusText = view.findViewById(R.id.tvStatusText);
            tvTodayRevenue = view.findViewById(R.id.tvTodayRevenue);
            tvTodayOrders = view.findViewById(R.id.tvTodayOrders);
            tvViewAllOrders = view.findViewById(R.id.tvViewAllOrders);
            switchStatus = view.findViewById(R.id.switchStatus);
            activeOrdersContainer = view.findViewById(R.id.activeOrdersContainer);
            cardMenuManagement = view.findViewById(R.id.cardMenu);
            cardAnalytics = view.findViewById(R.id.cardAnalytics);
            cardLocation = view.findViewById(R.id.cardLocation);
            cardReviews = view.findViewById(R.id.cardReviews);
            cardTruckInfo = view.findViewById(R.id.cardTruckInfo);
            cardSensorReadings = view.findViewById(R.id.cardSensorReadings);

            // Initialize the new dynamic TextViews
            llIncomingOrders = view.findViewById(R.id.ll_incoming_orders);
            tvOrdersToday = view.findViewById(R.id.tv_orders_today_count);
            tvTodaysRevenue = view.findViewById(R.id.tv_todays_revenue);

            Log.d(TAG, "✅ All views initialized");
            Log.d(TAG, "llIncomingOrders: " + (llIncomingOrders != null ? "Found" : "Not found"));
            Log.d(TAG, "cardSensorReadings: " + (cardSensorReadings != null ? "Found" : "Not found"));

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

    private void setupClickListeners() {
        try {
            // Status switch
            if (switchStatus != null) {
                switchStatus.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    setStatusUI(isChecked);
                    updateTruckStatus(isChecked);
                });
            }

            // Navigation click listeners
            if (cardMenuManagement != null) {
                cardMenuManagement.setOnClickListener(v -> {
                    try {
                        Navigation.findNavController(v).navigate(R.id.nav_menu_management);
                    } catch (Exception e) {
                        Log.e(TAG, "Navigation error to menu", e);
                        Toast.makeText(getContext(), "Navigation error", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            if (cardAnalytics != null) {
                cardAnalytics.setOnClickListener(v -> {
                    try {
                        Navigation.findNavController(v).navigate(R.id.nav_analytics);
                    } catch (Exception e) {
                        Log.e(TAG, "Navigation error to analytics", e);
                        Toast.makeText(getContext(), "Navigation error", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            if (cardLocation != null) {
                cardLocation.setOnClickListener(v -> {
                    try {
                        Navigation.findNavController(v).navigate(R.id.nav_owner_location);
                    } catch (Exception e) {
                        Log.e(TAG, "Navigation error to location", e);
                        Toast.makeText(getContext(), "Navigation error", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            if (cardReviews != null) {
                cardReviews.setOnClickListener(v -> {
                    try {
                        Navigation.findNavController(v).navigate(R.id.nav_owner_feedback);
                    } catch (Exception e) {
                        Log.e(TAG, "Navigation error to reviews", e);
                        Toast.makeText(getContext(), "Navigation error", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            if (cardTruckInfo != null) {
                cardTruckInfo.setOnClickListener(v -> showTruckInfoDialog());
            }

            // NEW: Sensor Readings navigation
            if (cardSensorReadings != null) {
                cardSensorReadings.setOnClickListener(v -> {
                    try {
                        Navigation.findNavController(v).navigate(R.id.nav_truck_readings);
                        Log.d(TAG, "✅ Navigating to Truck Readings");
                    } catch (Exception e) {
                        Log.e(TAG, "Navigation error to sensor readings", e);
                        Toast.makeText(getContext(), "Navigation error", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            Log.d(TAG, "✅ All click listeners set up");

        } catch (Exception e) {
            Log.e(TAG, "Error setting up click listeners", e);
        }
    }

    private void checkAndCreateTruck() {
        if (uid == null) {
            Toast.makeText(getContext(), "User not logged in!", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("trucks").document(uid).get()
                .addOnSuccessListener(document -> {
                    if (!document.exists()) {
                        // Create initial truck with complete data
                        Map<String, Object> truckData = new HashMap<>();
                        truckData.put("name", "My Food Truck");
                        truckData.put("foodType", "Fast Food");
                        truckData.put("latitude", 43.7315);
                        truckData.put("longitude", -79.7627);
                        truckData.put("open", true);
                        truckData.put("rating", 4.0f);
                        truckData.put("distance", 0.0f);
                        truckData.put("ownerId", uid);
                        truckData.put("description", "Welcome to our food truck!");
                        truckData.put("phoneNumber", "");
                        truckData.put("createdAt", new Date());

                        db.collection("trucks").document(uid).set(truckData)
                                .addOnSuccessListener(unused -> {
                                    Log.d(TAG, "Truck created successfully");
                                    // Load the truck data
                                    FoodTruck truck = new FoodTruck();
                                    truck.setName("My Food Truck");
                                    truck.setFoodType("Fast Food");
                                    truck.setOpen(true);
                                    loadDashboardData(truck);
                                })
                                .addOnFailureListener(e -> {
                                    Log.e(TAG, "Truck creation failed", e);
                                    Toast.makeText(getContext(), "Failed to create truck", Toast.LENGTH_SHORT).show();
                                });
                    } else {
                        currentTruck = document.toObject(FoodTruck.class);
                        if (currentTruck != null) {
                            loadDashboardData(currentTruck);
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to check truck", e);
                    Toast.makeText(getContext(), "Failed to load truck data", Toast.LENGTH_SHORT).show();
                });
    }

    private void loadDashboardData(FoodTruck truck) {
        currentTruck = truck;
        if (tvOwnerName != null) {
            tvOwnerName.setText(truck.getName());
        }

        boolean isOpen = truck.isOpen();
        if (switchStatus != null) {
            switchStatus.setChecked(isOpen);
        }
        setStatusUI(isOpen);

        // Load real-time data
        refreshDashboardData();
    }

    private void refreshDashboardData() {
        if (uid == null) return;

        Log.d(TAG, "Refreshing dashboard data...");
        loadTodaysRevenue();
        loadTodaysOrderCount();
        loadIncomingOrders();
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

                            // Also update dynamic TextView if it exists
                            if (tvTodaysRevenue != null) {
                                tvTodaysRevenue.setText(revenueText);
                                tvTodaysRevenue.setVisibility(View.VISIBLE);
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

                            // Also update dynamic TextView if it exists
                            if (tvOrdersToday != null) {
                                tvOrdersToday.setText(String.valueOf(orderCount));
                                tvOrdersToday.setVisibility(View.VISIBLE);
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

    private void setStatusUI(boolean isOpen) {
        try {
            if (tvStatusText != null) {
                tvStatusText.setText(isOpen ? STATUS_OPEN : STATUS_CLOSED);
                if (getResources() != null) {
                    tvStatusText.setTextColor(getResources().getColor(isOpen ? R.color.green : R.color.red, null));
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error updating status UI", e);
        }
    }

    private void updateTruckStatus(boolean isOpen) {
        if (uid != null) {
            db.collection("trucks").document(uid)
                    .update("open", isOpen)
                    .addOnSuccessListener(unused -> {
                        Log.d(TAG, "Truck status updated to: " + isOpen);
                        if (currentTruck != null) {
                            currentTruck.setOpen(isOpen);
                        }
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Failed to update status", e);
                        Toast.makeText(getContext(), "Failed to update status", Toast.LENGTH_SHORT).show();
                        if (switchStatus != null) {
                            switchStatus.setChecked(!isOpen);
                        }
                    });
        }
    }

    private void showTruckInfoDialog() {
        try {
            // Create dialog layout programmatically to avoid missing layout file
            LinearLayout dialogLayout = new LinearLayout(getContext());
            dialogLayout.setOrientation(LinearLayout.VERTICAL);
            dialogLayout.setPadding(50, 50, 50, 50);

            // Truck name input
            TextView nameLabel = new TextView(getContext());
            nameLabel.setText("Truck Name:");
            nameLabel.setTextSize(16);
            nameLabel.setPadding(0, 0, 0, 8);
            dialogLayout.addView(nameLabel);

            EditText etTruckName = new EditText(getContext());
            etTruckName.setHint("Enter truck name");
            etTruckName.setPadding(16, 16, 16, 16);
            if (currentTruck != null) {
                etTruckName.setText(currentTruck.getName());
            }
            dialogLayout.addView(etTruckName);

            // Food type input
            TextView typeLabel = new TextView(getContext());
            typeLabel.setText("Food Type:");
            typeLabel.setTextSize(16);
            typeLabel.setPadding(0, 32, 0, 8);
            dialogLayout.addView(typeLabel);

            EditText etFoodType = new EditText(getContext());
            etFoodType.setHint("Enter food type (e.g., Mexican, Italian)");
            etFoodType.setPadding(16, 16, 16, 16);
            if (currentTruck != null) {
                etFoodType.setText(currentTruck.getFoodType());
            }
            dialogLayout.addView(etFoodType);

            new AlertDialog.Builder(getContext())
                    .setTitle("Update Truck Info")
                    .setView(dialogLayout)
                    .setPositiveButton("Save", (dialog, which) -> {
                        String truckName = etTruckName.getText().toString().trim();
                        String foodType = etFoodType.getText().toString().trim();

                        if (truckName.isEmpty()) {
                            Toast.makeText(getContext(), "Truck name is required", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (foodType.isEmpty()) {
                            Toast.makeText(getContext(), "Food type is required", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        Log.d(TAG, "Updating truck info - Name: " + truckName + ", Type: " + foodType);

                        Map<String, Object> updates = new HashMap<>();
                        updates.put("name", truckName);
                        updates.put("foodType", foodType);
                        updates.put("lastUpdated", new Date());

                        // Add other fields to ensure complete document
                        updates.put("latitude", 43.7315);
                        updates.put("longitude", -79.7627);
                        updates.put("open", currentTruck != null ? currentTruck.isOpen() : true);
                        updates.put("ownerId", uid);

                        db.collection("trucks").document(uid).update(updates)
                                .addOnSuccessListener(aVoid -> {
                                    Log.d(TAG, "✅ Truck info updated successfully");
                                    Toast.makeText(getContext(), "Truck info updated!", Toast.LENGTH_SHORT).show();

                                    // Update local data
                                    if (currentTruck != null) {
                                        currentTruck.setName(truckName);
                                        currentTruck.setFoodType(foodType);
                                    }

                                    // Update UI
                                    if (tvOwnerName != null) {
                                        tvOwnerName.setText(truckName);
                                    }
                                })
                                .addOnFailureListener(e -> {
                                    Log.e(TAG, "❌ Failed to update truck info", e);
                                    Toast.makeText(getContext(), "Failed to update: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                });
                    })
                    .setNegativeButton("Cancel", null)
                    .show();

        } catch (Exception e) {
            Log.e(TAG, "💥 Error showing truck info dialog", e);
            Toast.makeText(getContext(), "Error opening dialog: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    // Load and display incoming orders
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

    // Add order to UI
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

    // Accept order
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
                    refreshDashboardData();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to accept order", e);
                    if (getContext() != null) {
                        Toast.makeText(getContext(), "Failed to accept order", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // Public method for manual refresh (can be called from parent activity)
    public void refreshData() {
        refreshDashboardData();
    }
}