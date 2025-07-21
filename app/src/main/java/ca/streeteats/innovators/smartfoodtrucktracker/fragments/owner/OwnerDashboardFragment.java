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
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import androidx.navigation.Navigation;


import java.util.HashMap;
import java.util.Map;

import ca.streeteats.innovators.smartfoodtrucktracker.R;
import ca.streeteats.innovators.smartfoodtrucktracker.models.FoodTruck;

public class OwnerDashboardFragment extends Fragment {

    private TextView tvOwnerName, tvStatusText, tvTodayRevenue, tvTodayOrders, tvViewAllOrders;
    private SwitchMaterial switchStatus;
    private LinearLayout activeOrdersContainer;
    private MaterialCardView cardMenuManagement, cardAnalytics, cardLocation, cardReviews;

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
    }

    private void setupClickListeners() {
        switchStatus.setOnCheckedChangeListener((buttonView, isChecked) -> {
            setStatusUI(isChecked);
            updateTruckStatus(isChecked);
        });

//        tvViewAllOrders.setOnClickListener(v -> Toast.makeText(getContext(), "Navigate to Orders", Toast.LENGTH_SHORT).show());

        // Navigate to Menu Management (temporary toast)
        cardMenuManagement.setOnClickListener(v -> {
            Log.d("OwnerDashboard", "Menu Management card clicked");
            Toast.makeText(getContext(), "Menu Management - Coming Soon!", Toast.LENGTH_SHORT).show();
            Navigation.findNavController(v).navigate(R.id.nav_menu_management);
        });

//        cardMenuManagement.setOnClickListener(v -> {
//            Log.d("OwnerDashboard", "Truck Info card clicked");
//            showTruckInfoDialog();
//        });

        cardAnalytics.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.nav_analytics));
        cardLocation.setOnClickListener(v -> Toast.makeText(getContext(), "Opening Location Settings", Toast.LENGTH_SHORT).show());
        cardReviews.setOnClickListener(v -> Toast.makeText(getContext(), "Opening Reviews", Toast.LENGTH_SHORT).show());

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
                        // ✅ Corrected constructor call (removed uid from arguments, added 0.0f distance)
                        FoodTruck truck = new FoodTruck(
                                "My Food Truck",   // name
                                "Fast Food",        // foodType
                                0.0,                // latitude
                                0.0,                // longitude
                                true,               // isOpen
                                4.0f,               // rating
                                0.0f                // distance
                        );

                        db.collection("trucks").document(uid).set(truck)
                                .addOnSuccessListener(unused -> {
                                    Log.d("OwnerDashboard", "Truck created");
                                    loadDashboardData(truck);  // Load newly created truck
                                })
                                .addOnFailureListener(e -> Log.e("OwnerDashboard", "Truck creation failed", e));
                    } else {
                        Log.d("OwnerDashboard", "Truck already exists");
                        FoodTruck truck = document.toObject(FoodTruck.class);
                        if (truck != null) {
                            loadDashboardData(truck);
                        }
                    }
                })
                .addOnFailureListener(e -> Log.e("OwnerDashboard", "Failed to check truck", e));
    }

    private void loadDashboardData(FoodTruck truck) {
        tvOwnerName.setText(truck.getName());
        tvTodayRevenue.setText("$1,234"); // Placeholder
        tvTodayOrders.setText("45");      // Placeholder

        boolean isOpen = truck.isOpen();
        switchStatus.setChecked(isOpen);
        setStatusUI(isOpen);

        loadActiveOrders();
    }

    private void setStatusUI(boolean isOpen) {
        tvStatusText.setText(isOpen ? STATUS_OPEN : STATUS_CLOSED);
        tvStatusText.setTextColor(getResources().getColor(isOpen ? R.color.green : R.color.red, null));
        Toast.makeText(getContext(), isOpen ? "Your food truck is now OPEN" : "Your food truck is now CLOSED", Toast.LENGTH_SHORT).show();
    }

    private void updateTruckStatus(boolean isOpen) {
        if (uid != null) {
            db.collection("trucks").document(uid)
                    .update("open", isOpen)
                    .addOnSuccessListener(unused -> Log.d("OwnerDashboard", "Truck status updated"))
                    .addOnFailureListener(e -> Log.e("OwnerDashboard", "Failed to update status", e));
        }
    }

    private void loadActiveOrders() {
        // 🔜 Implement this to show real-time order list from Firestore
    }
}