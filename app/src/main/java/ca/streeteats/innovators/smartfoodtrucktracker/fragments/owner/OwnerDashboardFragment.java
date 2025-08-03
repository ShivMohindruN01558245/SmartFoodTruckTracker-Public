package ca.streeteats.innovators.smartfoodtrucktracker.fragments.owner;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;
import androidx.navigation.Navigation;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import ca.streeteats.innovators.smartfoodtrucktracker.R;
import ca.streeteats.innovators.smartfoodtrucktracker.models.FoodTruck;

public class OwnerDashboardFragment extends Fragment {

    private TextView tvOwnerName, tvStatusText, tvTodayRevenue, tvTodayOrders, tvViewAllOrders;
    private SwitchMaterial switchStatus;
    private LinearLayout activeOrdersContainer;
    private MaterialCardView cardMenuManagement, cardAnalytics, cardLocation, cardReviews, cardTruckInfo;

    private static final String STATUS_OPEN = "OPEN";
    private static final String STATUS_CLOSED = "CLOSED";

    private FirebaseFirestore db;
    private String uid;
    private FoodTruck currentTruck;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        db = FirebaseFirestore.getInstance();
        uid = FirebaseAuth.getInstance().getUid();

        initializeViews(view);
        setupClickListeners();
        checkAndCreateTruck();
        return view;
    }

    private void initializeViews(View view) {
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
    }

    private void setupClickListeners() {
        switchStatus.setOnCheckedChangeListener((buttonView, isChecked) -> {
            setStatusUI(isChecked);
            updateTruckStatus(isChecked);
        });

        cardMenuManagement.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.nav_menu_management));
        cardAnalytics.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.nav_analytics));
        cardLocation.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.nav_owner_location));
        cardReviews.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.nav_owner_feedback));
        cardTruckInfo.setOnClickListener(v -> showTruckInfoDialog());

        View sampleOrderCard = activeOrdersContainer.getChildAt(0);
        if (sampleOrderCard != null) {
            View acceptButton = sampleOrderCard.findViewById(R.id.btnAcceptOrder);
            if (acceptButton != null) {
                acceptButton.setOnClickListener(v -> Toast.makeText(getContext(), "Order Accepted!", Toast.LENGTH_SHORT).show());
            }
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
                        truckData.put("latitude", 43.7315);  // Default Brampton coordinates
                        truckData.put("longitude", -79.7627);
                        truckData.put("open", true);  // Note: Firebase uses "open" not "isOpen"
                        truckData.put("rating", 4.0f);
                        truckData.put("distance", 0.0f);
                        truckData.put("ownerId", uid);
                        truckData.put("description", "Welcome to our food truck!");
                        truckData.put("phoneNumber", "");
                        truckData.put("createdAt", new Date());

                        db.collection("trucks").document(uid).set(truckData)
                                .addOnSuccessListener(unused -> {
                                    Log.d("OwnerDashboard", "Truck created successfully");
                                    // Load the truck data
                                    FoodTruck truck = new FoodTruck();
                                    truck.setName("My Food Truck");
                                    truck.setFoodType("Fast Food");
                                    truck.setOpen(true);
                                    loadDashboardData(truck);
                                })
                                .addOnFailureListener(e -> {
                                    Log.e("OwnerDashboard", "Truck creation failed", e);
                                    Toast.makeText(getContext(), "Failed to create truck", Toast.LENGTH_SHORT).show();
                                });
                    } else {
                        // Truck exists, load it
                        currentTruck = document.toObject(FoodTruck.class);
                        if (currentTruck != null) {
                            loadDashboardData(currentTruck);
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("OwnerDashboard", "Failed to check truck", e);
                    Toast.makeText(getContext(), "Failed to load truck data", Toast.LENGTH_SHORT).show();
                });
    }

    private void loadDashboardData(FoodTruck truck) {
        currentTruck = truck;
        tvOwnerName.setText(truck.getName());
        tvTodayRevenue.setText("$1,234");
        tvTodayOrders.setText("45");

        boolean isOpen = truck.isOpen();
        switchStatus.setChecked(isOpen);
        setStatusUI(isOpen);

        loadActiveOrders();
    }

    private void setStatusUI(boolean isOpen) {
        tvStatusText.setText(isOpen ? STATUS_OPEN : STATUS_CLOSED);
        tvStatusText.setTextColor(getResources().getColor(isOpen ? R.color.green : R.color.red, null));
    }

    private void updateTruckStatus(boolean isOpen) {
        if (uid != null) {
            db.collection("trucks").document(uid)
                    .update("open", isOpen)
                    .addOnSuccessListener(unused -> {
                        Log.d("OwnerDashboard", "Truck status updated to: " + isOpen);
                        if (currentTruck != null) {
                            currentTruck.setOpen(isOpen);
                        }
                    })
                    .addOnFailureListener(e -> {
                        Log.e("OwnerDashboard", "Failed to update status", e);
                        Toast.makeText(getContext(), "Failed to update status", Toast.LENGTH_SHORT).show();
                        // Revert switch if update failed
                        switchStatus.setChecked(!isOpen);
                    });
        }
    }

    private void showTruckInfoDialog() {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_truck_info, null);
        EditText etTruckName = dialogView.findViewById(R.id.etTruckName);
        EditText etFoodType = dialogView.findViewById(R.id.etFoodType);

        // Pre-fill with current data if available
        if (currentTruck != null) {
            etTruckName.setText(currentTruck.getName());
            etFoodType.setText(currentTruck.getFoodType());
        }

        new AlertDialog.Builder(getContext())
                .setTitle("Update Truck Info")
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    String truckName = etTruckName.getText().toString().trim();
                    String foodType = etFoodType.getText().toString().trim();

                    if (truckName.isEmpty() || foodType.isEmpty()) {
                        Toast.makeText(getContext(), "All fields are required", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Update only the fields that changed
                    Map<String, Object> updates = new HashMap<>();
                    updates.put("name", truckName);
                    updates.put("foodType", foodType);
                    updates.put("latitude", 43.7315);
                    updates.put("longitude", -79.7627);
                    updates.put("lastUpdated", new Date());

                    db.collection("trucks").document(uid).update(updates)
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(getContext(), "Truck info updated!", Toast.LENGTH_SHORT).show();
                                // Update local data
                                if (currentTruck != null) {
                                    currentTruck.setName(truckName);
                                    currentTruck.setFoodType(foodType);
                                    loadDashboardData(currentTruck);
                                }
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(getContext(), "Failed to update truck info", Toast.LENGTH_SHORT).show();
                                Log.e("OwnerDashboard", "Update failed", e);
                            });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void loadActiveOrders() {
        // TODO: Implement order loading from Firestore
    }
}