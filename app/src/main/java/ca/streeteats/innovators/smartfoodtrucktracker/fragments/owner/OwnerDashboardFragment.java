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

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        db = FirebaseFirestore.getInstance();
        uid = FirebaseAuth.getInstance().getUid();

        initializeViews(view);
        setupClickListeners();
        checkAndCreateTruck(); // Also loads dashboard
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
        cardTruckInfo = view.findViewById(R.id.cardTruckInfo); // Add this to your XML
    }

    private void setupClickListeners() {
        switchStatus.setOnCheckedChangeListener((buttonView, isChecked) -> {
            setStatusUI(isChecked);
            updateTruckStatus(isChecked);
        });

        cardMenuManagement.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.nav_menu_management));
        cardAnalytics.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.nav_analytics));
        cardLocation.setOnClickListener(v -> Toast.makeText(getContext(), "Opening Location Settings", Toast.LENGTH_SHORT).show());
        cardReviews.setOnClickListener(v -> Toast.makeText(getContext(), "Opening Reviews", Toast.LENGTH_SHORT).show());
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
                        FoodTruck truck = new FoodTruck("My Food Truck", "Fast Food", 0.0, 0.0, true, 4.0f, 0.0f);
                        db.collection("trucks").document(uid).set(truck)
                                .addOnSuccessListener(unused -> loadDashboardData(truck))
                                .addOnFailureListener(e -> Log.e("OwnerDashboard", "Truck creation failed", e));
                    } else {
                        FoodTruck truck = document.toObject(FoodTruck.class);
                        if (truck != null) loadDashboardData(truck);
                    }
                })
                .addOnFailureListener(e -> Log.e("OwnerDashboard", "Failed to check truck", e));
    }

    private void loadDashboardData(FoodTruck truck) {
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
                    .addOnSuccessListener(unused -> Log.d("OwnerDashboard", "Truck status updated"))
                    .addOnFailureListener(e -> Log.e("OwnerDashboard", "Failed to update status", e));
        }
    }

    private void showTruckInfoDialog() {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_truck_info, null);
        EditText etTruckName = dialogView.findViewById(R.id.etTruckName);
        EditText etFoodType = dialogView.findViewById(R.id.etFoodType);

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

                    Map<String, Object> truckData = new HashMap<>();
                    truckData.put("name", truckName);
                    truckData.put("foodType", foodType);
                    truckData.put("ownerId", uid);
                    truckData.put("latitude", 0.0);
                    truckData.put("longitude", 0.0);
                    truckData.put("open", true);
                    truckData.put("rating", 4.0);
                    truckData.put("distance", 0.0);

                    db.collection("trucks").document(uid).set(truckData)
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(getContext(), "Truck info saved!", Toast.LENGTH_SHORT).show();
                                checkAndCreateTruck();
                            })
                            .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to save truck info", Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void loadActiveOrders() {
        // TODO: Implement order loading from Firestore
    }
}
