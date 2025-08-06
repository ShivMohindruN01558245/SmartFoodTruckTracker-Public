/* Full Name: Renz Jubran Abdul Baki, Shiv Mohindru, Arya Ketankumar Patel, Newkarin Rai
   Student IDs: n01556548, n01558245, n01540737, n01558307. Section Number: Group 3 */

package ca.streeteats.innovators.smartfoodtrucktracker.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import ca.streeteats.innovators.smartfoodtrucktracker.R;
import ca.streeteats.innovators.smartfoodtrucktracker.databinding.ActivityMainBinding;

public class OwnerMainActivity extends AppCompatActivity {

    private static final String TAG = "OwnerMainActivity";

    private AppBarConfiguration mAppBarConfiguration;
    private ActivityMainBinding binding;

    // Firebase and Orders
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private ListenerRegistration ordersListener;
    private String truckId;

    // UI Components for Orders
    private LinearLayout llIncomingOrders;
    private TextView tvOrdersCount, tvTodaysRevenue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Set up toolbar
        setSupportActionBar(binding.appBarMain.toolbar);

        // Set up DrawerLayout & NavigationView
        DrawerLayout drawer = binding.drawerLayout;
        NavigationView navigationView = binding.navView;

        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_owner_home)
                .setOpenableLayout(drawer)
                .build();

        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
        NavigationUI.setupWithNavController(navigationView, navController);

        // Handle menu item clicks
        navigationView.setNavigationItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_logout) {
                showLogoutDialog();
                return true;
            }
            return NavigationUI.onNavDestinationSelected(item, navController)
                    || super.onOptionsItemSelected(item);
        });

        // Set user info in drawer header (name & email)
        View headerView = navigationView.getHeaderView(0);
        TextView tvUserName = headerView.findViewById(R.id.tvUserName);
        TextView tvUserEmail = headerView.findViewById(R.id.tvUserEmail);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String name = user.getDisplayName();
            String email = user.getEmail();

            tvUserName.setText(name != null ? name : "User");
            tvUserEmail.setText(email != null ? email : "user@example.com");
        }

        // Add Switch to drawer header (switch roles)
        View switchView = getLayoutInflater().inflate(R.layout.drawer_switch_item, navigationView, false);
        navigationView.addHeaderView(switchView);

        TextView switchLabel = switchView.findViewById(R.id.switch_label);
        SwitchCompat toggle = switchView.findViewById(R.id.switch_toggle);

        toggle.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                Toast.makeText(this, "Switching to Customer View...", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(this, CustomerMainActivity.class);
                intent.putExtra("fromOwner", true);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "You are already in Owner View", Toast.LENGTH_SHORT).show();
            }
        });

        // Initialize Firebase and Orders System
        initializeFirebaseAndOrders();

        // Confirm before exiting the app
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                new AlertDialog.Builder(OwnerMainActivity.this)
                        .setTitle("Exit App")
                        .setMessage("Are you sure you want to exit?")
                        .setIcon(R.drawable.ic_arrow_back)
                        .setPositiveButton("Yes", (dialog, which) -> finish())
                        .setNegativeButton("No", null)
                        .show();
            }
        });
    }

    private void initializeFirebaseAndOrders() {
        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        if (auth.getCurrentUser() != null) {
            truckId = auth.getCurrentUser().getUid();
            Log.d(TAG, "Initializing orders for truck: " + truckId);

            // Initialize UI components (these should be in your home fragment layout)
            initializeOrderViews();

            // Set up real-time order monitoring
            setupRealTimeOrderListener();

            // Load today's statistics
            loadTodaysStatistics();
        }
    }

    private void initializeOrderViews() {
        // Post a runnable to ensure fragment is loaded first
        binding.getRoot().post(() -> {
            try {
                // Try to find the views in the current fragment
                // You'll need to add these IDs to your home fragment layout
                llIncomingOrders = findViewById(R.id.ll_incoming_orders);
                tvOrdersCount = findViewById(R.id.tv_orders_today_count);
                tvTodaysRevenue = findViewById(R.id.tv_todays_revenue);

                if (llIncomingOrders != null) {
                    Log.d(TAG, "✅ Order views found and initialized");
                } else {
                    Log.w(TAG, "⚠️ Order container not found. Make sure ll_incoming_orders exists in your home fragment layout");
                }
            } catch (Exception e) {
                Log.e(TAG, "Error initializing order views", e);
            }
        });
    }

    private void setupRealTimeOrderListener() {
        if (truckId == null) return;

        Log.d(TAG, "Setting up real-time order listener...");

        // Listen for pending and confirmed orders
        ordersListener = db.collection("trucks")
                .document(truckId)
                .collection("incomingOrders")
                .whereIn("status", java.util.Arrays.asList("pending", "confirmed", "preparing"))
                .orderBy("orderTime", Query.Direction.DESCENDING)
                .limit(5) // Show only latest 5 orders on main screen
                .addSnapshotListener((queryDocumentSnapshots, e) -> {
                    if (e != null) {
                        Log.e(TAG, "Error listening for orders", e);
                        return;
                    }

                    if (queryDocumentSnapshots != null) {
                        Log.d(TAG, "📦 Received " + queryDocumentSnapshots.size() + " orders");
                        updateIncomingOrdersDisplay(queryDocumentSnapshots.getDocuments());
                    }
                });
    }

    private void updateIncomingOrdersDisplay(List<DocumentSnapshot> orders) {
        if (llIncomingOrders == null) {
            Log.w(TAG, "Cannot update orders display - container not found");
            return;
        }

        runOnUiThread(() -> {
            try {
                // Clear existing views
                llIncomingOrders.removeAllViews();

                if (orders.isEmpty()) {
                    addNoOrdersView();
                    return;
                }

                // Add each order
                for (DocumentSnapshot orderDoc : orders) {
                    addOrderItemView(orderDoc);
                }

                Log.d(TAG, "✅ Updated orders display with " + orders.size() + " items");

            } catch (Exception e) {
                Log.e(TAG, "Error updating orders display", e);
            }
        });
    }

    private void addOrderItemView(DocumentSnapshot orderDoc) {
        try {
            // Create order item view
            View orderView = LayoutInflater.from(this).inflate(R.layout.item_owner_order, llIncomingOrders, false);

            TextView tvOrderId = orderView.findViewById(R.id.tv_order_id);
            TextView tvOrderItems = orderView.findViewById(R.id.tv_order_items);
            TextView tvOrderTime = orderView.findViewById(R.id.tv_order_time);
            TextView tvCustomerName = orderView.findViewById(R.id.tv_customer_name);
            Button btnAccept = orderView.findViewById(R.id.btn_accept);
            Button btnReject = orderView.findViewById(R.id.btn_reject);

            // Get order data
            String orderId = orderDoc.getString("orderId");
            String customerName = orderDoc.getString("customerName");
            String status = orderDoc.getString("status");
            Long orderTime = orderDoc.getLong("orderTime");
            List<Map<String, Object>> items = (List<Map<String, Object>>) orderDoc.get("items");
            Double totalAmount = orderDoc.getDouble("totalAmount");

            // Format and display order data
            populateOrderView(orderView, orderId, customerName, status, orderTime, items, totalAmount);

            // Set button actions
            btnAccept.setOnClickListener(v -> acceptOrder(orderDoc));
            btnReject.setOnClickListener(v -> rejectOrder(orderDoc));

            // Hide buttons if already processed
            if ("confirmed".equals(status) || "preparing".equals(status)) {
                btnAccept.setVisibility(View.GONE);
                btnReject.setVisibility(View.GONE);
            }

            llIncomingOrders.addView(orderView);

        } catch (Exception e) {
            Log.e(TAG, "Error adding order item view", e);
        }
    }

    private void populateOrderView(View orderView, String orderId, String customerName,
                                   String status, Long orderTime, List<Map<String, Object>> items, Double totalAmount) {

        TextView tvOrderId = orderView.findViewById(R.id.tv_order_id);
        TextView tvOrderItems = orderView.findViewById(R.id.tv_order_items);
        TextView tvOrderTime = orderView.findViewById(R.id.tv_order_time);
        TextView tvCustomerName = orderView.findViewById(R.id.tv_customer_name);

        // Format order ID
        if (orderId != null && orderId.length() >= 8) {
            tvOrderId.setText("Order #" + orderId.substring(0, 8).toUpperCase());
        }

        // Format customer name
        if (customerName != null) {
            tvCustomerName.setText(customerName);
        }

        // Format order time
        if (orderTime != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            tvOrderTime.setText(sdf.format(new Date(orderTime)));
        }

        // Format order items
        if (items != null && !items.isEmpty()) {
            StringBuilder itemsText = new StringBuilder();
            for (int i = 0; i < items.size(); i++) {
                Map<String, Object> item = items.get(i);
                Object quantityObj = item.get("quantity");
                String name = (String) item.get("name");

                if (quantityObj != null && name != null) {
                    int quantity = quantityObj instanceof Long ?
                            ((Long) quantityObj).intValue() : (Integer) quantityObj;

                    itemsText.append(quantity).append("x ").append(name);
                    if (i < items.size() - 1) {
                        itemsText.append(", ");
                    }
                }
            }
            tvOrderItems.setText(itemsText.toString());
        }
    }

    private void addNoOrdersView() {
        try {
            View noOrdersView = LayoutInflater.from(this).inflate(R.layout.item_no_orders, llIncomingOrders, false);
            llIncomingOrders.addView(noOrdersView);
        } catch (Exception e) {
            Log.e(TAG, "Error adding no orders view", e);
        }
    }

    private void acceptOrder(DocumentSnapshot orderDoc) {
        String orderId = orderDoc.getString("orderId");
        String customerId = orderDoc.getString("customerId");

        Log.d(TAG, "Accepting order: " + orderId);
        updateOrderStatus(orderId, customerId, "confirmed", "Order accepted! Preparing your food...");
    }

    private void rejectOrder(DocumentSnapshot orderDoc) {
        String orderId = orderDoc.getString("orderId");
        String customerId = orderDoc.getString("customerId");

        Log.d(TAG, "Rejecting order: " + orderId);
        updateOrderStatus(orderId, customerId, "cancelled", "Order cancelled.");
    }

    private void updateOrderStatus(String orderId, String customerId, String newStatus, String message) {
        if (orderId == null) return;

        // Update in truck's incoming orders
        db.collection("trucks").document(truckId)
                .collection("incomingOrders").document(orderId)
                .update("status", newStatus, "lastUpdated", System.currentTimeMillis())
                .addOnSuccessListener(aVoid -> {
                    // Also update in main orders collection
                    db.collection("orders").document(orderId)
                            .update("status", newStatus, "lastUpdated", System.currentTimeMillis());

                    // Also update in customer's orders
                    if (customerId != null) {
                        db.collection("users").document(customerId)
                                .collection("orders").document(orderId)
                                .update("status", newStatus, "lastUpdated", System.currentTimeMillis());
                    }

                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                    Log.d(TAG, "✅ Order status updated to: " + newStatus);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "❌ Failed to update order status", e);
                    Toast.makeText(this, "Failed to update order", Toast.LENGTH_SHORT).show();
                });
    }

    private void loadTodaysStatistics() {
        if (truckId == null) return;

        // Load today's orders count and revenue
        long todayStart = getTodayStartMillis();
        long todayEnd = todayStart + 24 * 60 * 60 * 1000; // 24 hours later

        db.collection("trucks").document(truckId)
                .collection("incomingOrders")
                .whereGreaterThanOrEqualTo("orderTime", todayStart)
                .whereLessThan("orderTime", todayEnd)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int todaysOrderCount = queryDocumentSnapshots.size();
                    double todaysRevenue = 0.0;

                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Double amount = doc.getDouble("totalAmount");
                        if (amount != null) {
                            todaysRevenue += amount;
                        }
                    }

                    updateStatisticsDisplay(todaysOrderCount, todaysRevenue);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error loading today's statistics", e);
                });
    }

    private void updateStatisticsDisplay(int ordersCount, double revenue) {
        runOnUiThread(() -> {
            if (tvOrdersCount != null) {
                tvOrdersCount.setText(String.valueOf(ordersCount));
            }
            if (tvTodaysRevenue != null) {
                tvTodaysRevenue.setText(String.format("$%.2f", revenue));
            }
        });
    }

    private long getTodayStartMillis() {
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0);
        calendar.set(java.util.Calendar.MINUTE, 0);
        calendar.set(java.util.Calendar.SECOND, 0);
        calendar.set(java.util.Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    // Public method to handle "View All Orders" click from fragment
    public void onViewAllOrdersClick(View view) {
        // Navigate to full IncomingOrdersFragment or Activity
        // You can implement this based on your navigation structure
        Toast.makeText(this, "Opening all orders...", Toast.LENGTH_SHORT).show();

        // Example navigation (adjust based on your setup):
        // NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        // navController.navigate(R.id.action_home_to_orders);
    }

    // Show confirmation before logout
    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out?")
                .setIcon(R.drawable.ic_logout)
                .setPositiveButton("Log Out", (dialog, which) -> performLogout())
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Firebase logout
    private void performLogout() {
        // Clean up listeners before logout
        if (ordersListener != null) {
            ordersListener.remove();
        }

        FirebaseAuth.getInstance().signOut();
        getSharedPreferences("loginPrefs", MODE_PRIVATE).edit().clear().apply();
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.putExtra("logout", true);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    // Setup ActionBar menu
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    // Handle Up navigation
    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Clean up Firebase listeners
        if (ordersListener != null) {
            ordersListener.remove();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh statistics when returning to activity
        if (truckId != null) {
            loadTodaysStatistics();
        }
    }
}