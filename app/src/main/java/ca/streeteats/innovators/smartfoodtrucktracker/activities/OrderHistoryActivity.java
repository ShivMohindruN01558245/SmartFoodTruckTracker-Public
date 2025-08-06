package ca.streeteats.innovators.smartfoodtrucktracker.activities;

import static com.google.android.material.snackbar.BaseTransientBottomBar.BaseCallback.DISMISS_EVENT_TIMEOUT;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ca.streeteats.innovators.smartfoodtrucktracker.R;
import ca.streeteats.innovators.smartfoodtrucktracker.adapters.OrderHistoryAdapter;
import ca.streeteats.innovators.smartfoodtrucktracker.fragments.common.ProfileActivity;
import ca.streeteats.innovators.smartfoodtrucktracker.fragments.common.SettingActivity;
import ca.streeteats.innovators.smartfoodtrucktracker.models.Order;
import ca.streeteats.innovators.smartfoodtrucktracker.models.OrderItem;

public class OrderHistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerViewOrders;
    private static final String PREFS_NAME = "AppSettingsPrefs";
    private OrderHistoryAdapter adapter;
    private TabLayout tabLayout;
    private LinearLayout emptyState;

    private List<Order> activeOrders;
    private List<Order> completedOrders;
    private List<Order> currentOrders;

    @Override

    protected void onCreate(Bundle savedInstanceState) {
        // Log the current Firebase user BEFORE any activity setup
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        Log.d("DEBUG_USER", "CurrentUser: " + (user != null ? user.getEmail() : "null"));

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

        initializeViews();
        setupTabLayout();
        setupRecyclerView();  // MUST come before loadOrders()
        loadOrders();         // MUST come after setupRecyclerView()
    }


    private void initializeViews() {
        recyclerViewOrders = findViewById(R.id.recyclerViewOrders);
        tabLayout = findViewById(R.id.tabLayout);
        emptyState = findViewById(R.id.emptyState);

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        activeOrders = new ArrayList<>();
        completedOrders = new ArrayList<>();
        currentOrders = new ArrayList<>();
    }

    private void setupTabLayout() {
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                switch (tab.getPosition()) {
                    case 0: // Active orders
                        showActiveOrders();
                        break;
                    case 1: // Completed orders
                        showCompletedOrders();
                        break;
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void setupRecyclerView() {
        adapter = new OrderHistoryAdapter(currentOrders, new OrderHistoryAdapter.OnOrderClickListener() {
            @Override
            public void onTrackOrder(Order order) {
                // TODO: Implement order tracking
                Toast.makeText(OrderHistoryActivity.this,
                        "Tracking order #" + order.getOrderNumber(), Toast.LENGTH_SHORT).show();
            }


            @Override
            public void onContactTruck(Order order) {
                View rootView = findViewById(android.R.id.content); // required for Snackbar to anchor properly

                Snackbar.make(rootView, "Contact " + order.getTruckName() + "?", Snackbar.LENGTH_LONG)
                        .setAction("Yes", v -> {
                            // TODO: Replace with actual contact logic (call, chat, etc.)
                            Toast.makeText(OrderHistoryActivity.this,
                                    "Contacting " + order.getTruckName(), Toast.LENGTH_SHORT).show();
                        })
                        .setActionTextColor(getResources().getColor(R.color.teal_200)) // Optional: style "Yes"
                        .addCallback(new Snackbar.Callback() {
                            @Override
                            public void onDismissed(Snackbar snackbar, int event) {
                                if (event == DISMISS_EVENT_TIMEOUT) {
                                    Toast.makeText(OrderHistoryActivity.this,
                                            "Contact cancelled", Toast.LENGTH_SHORT).show();
                                }
                            }
                        })
                        .show();
            }


            @Override
            public void onReorder(Order order) {
                // TODO: Implement reorder functionality
                Toast.makeText(OrderHistoryActivity.this,
                        "Reordering from " + order.getTruckName(), Toast.LENGTH_SHORT).show();
            }
        });

        recyclerViewOrders.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewOrders.setAdapter(adapter);
    }

    private void loadOrders() {
        List<Map<String, Object>> items1 = new ArrayList<>();
        items1.add(createItemMap("Beef Tacos", 2, 12.00));
        items1.add(createItemMap("Chips & Salsa", 1, 5.00));
        activeOrders.add(new Order("1234", "Delicious Tacos", "Today, 2:30 PM",
                Order.OrderStatus.PREPARING, items1, 29.00));

        List<Map<String, Object>> items2 = new ArrayList<>();
        items2.add(createItemMap("Margherita Pizza", 1, 15.00));
        items2.add(createItemMap("Garlic Bread", 1, 6.00));
        activeOrders.add(new Order("1235", "Pizza Paradise", "Today, 1:45 PM",
                Order.OrderStatus.READY, items2, 21.00));

        List<Map<String, Object>> items3 = new ArrayList<>();
        items3.add(createItemMap("Classic Burger", 2, 10.00));
        items3.add(createItemMap("French Fries", 2, 4.00));
        items3.add(createItemMap("Milkshake", 2, 6.00));
        completedOrders.add(new Order("1230", "Burger Bonanza", "Yesterday, 6:30 PM",
                Order.OrderStatus.DELIVERED, items3, 40.00));

        List<Map<String, Object>> items4 = new ArrayList<>();
        items4.add(createItemMap("California Roll", 2, 12.00));
        items4.add(createItemMap("Miso Soup", 2, 4.00));
        completedOrders.add(new Order("1229", "Sushi on Wheels", "Dec 15, 7:00 PM",
                Order.OrderStatus.DELIVERED, items4, 32.00));

        showActiveOrders();
    }


    private void showActiveOrders() {
        currentOrders.clear();
        currentOrders.addAll(activeOrders);
        adapter.notifyDataSetChanged();

        if (activeOrders.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
            recyclerViewOrders.setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            recyclerViewOrders.setVisibility(View.VISIBLE);
        }
    }

    private void showCompletedOrders() {
        currentOrders.clear();
        currentOrders.addAll(completedOrders);
        adapter.notifyDataSetChanged();

        if (completedOrders.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
            recyclerViewOrders.setVisibility(View.GONE);
        } else {
            emptyState.setVisibility(View.GONE);
            recyclerViewOrders.setVisibility(View.VISIBLE);
        }
    }
    // Inflate menu to add logout and profile options in the toolbar
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_logout) {
            confirmLogout();
            return true;
        } else if (id == R.id.user_profile) {
            if (isCurrentActivity("ProfileActivity")) {
                Toast.makeText(this, "You are already in Profile", Toast.LENGTH_SHORT).show();
            } else {
                startActivity(new Intent(this, ProfileActivity.class));
            }
            return true;
        } else if (id == R.id.action_settings) {
            if (isCurrentActivity("SettingActivity")) {
                Toast.makeText(this, "You are already in Settings", Toast.LENGTH_SHORT).show();
            } else {
                startActivity(new Intent(this, SettingActivity.class));
            }
            return true;
        } else if (id == R.id.action_order_history) {
            if (isCurrentActivity("OrderHistoryActivity")) {
                Toast.makeText(this, "You are already in Order History", Toast.LENGTH_SHORT).show();
            } else {
                startActivity(new Intent(this, OrderHistoryActivity.class));
            }
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private boolean isCurrentActivity(String activityName) {
        String currentActivityName = this.getClass().getSimpleName();
        return currentActivityName.equals(activityName);
    }


    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Log Out")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Log Out", (dialog, which) -> performLogout())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void performLogout() {
        // Clear preferences or session if any
        SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit();
        editor.clear();
        editor.apply();

        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    private Map<String, Object> createItemMap(String name, int quantity, double price) {
        Map<String, Object> map = new HashMap<>();
        map.put("name", name);
        map.put("quantity", quantity);
        map.put("price", price);
        return map;
    }

}