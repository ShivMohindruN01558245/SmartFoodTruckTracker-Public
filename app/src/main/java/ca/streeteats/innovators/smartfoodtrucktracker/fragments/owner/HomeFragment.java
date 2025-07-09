package ca.streeteats.innovators.smartfoodtrucktracker.fragments.owner;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.switchmaterial.SwitchMaterial;

import ca.streeteats.innovators.smartfoodtrucktracker.R;

public class HomeFragment extends Fragment {

    private TextView tvOwnerName, tvStatusText, tvTodayRevenue, tvTodayOrders, tvViewAllOrders;
    private SwitchMaterial switchStatus;
    private LinearLayout activeOrdersContainer;
    private MaterialCardView cardMenuManagement, cardAnalytics, cardLocation, cardReviews;

    private static final String STATUS_OPEN = "OPEN";
    private static final String STATUS_CLOSED = "CLOSED";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        initializeViews(view);
        setupClickListeners();
        loadDashboardData();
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
        cardMenuManagement = view.findViewById(R.id.cardMenuManagement);
        cardAnalytics = view.findViewById(R.id.cardAnalytics);
        cardLocation = view.findViewById(R.id.cardLocation);
        cardReviews = view.findViewById(R.id.cardReviews);
    }

    private void setupClickListeners() {
        // Status Toggle Switch
        switchStatus.setOnCheckedChangeListener((buttonView, isChecked) -> {
            setStatusUI(isChecked);
            updateTruckStatus(isChecked);
        });

        tvViewAllOrders.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Navigate to Orders", Toast.LENGTH_SHORT).show();
            // TODO: Replace with actual navigation
        });

        cardMenuManagement.setOnClickListener(v ->
                Toast.makeText(getContext(), "Opening Menu Management", Toast.LENGTH_SHORT).show());

        cardAnalytics.setOnClickListener(v ->
                Toast.makeText(getContext(), "Opening Analytics", Toast.LENGTH_SHORT).show());

        cardLocation.setOnClickListener(v ->
                Toast.makeText(getContext(), "Opening Location Settings", Toast.LENGTH_SHORT).show());

        cardReviews.setOnClickListener(v ->
                Toast.makeText(getContext(), "Opening Reviews", Toast.LENGTH_SHORT).show());

        View sampleOrderCard = activeOrdersContainer.getChildAt(0);
        if (sampleOrderCard != null) {
            View acceptButton = sampleOrderCard.findViewById(R.id.btnAcceptOrder);
            if (acceptButton != null) {
                acceptButton.setOnClickListener(v ->
                        Toast.makeText(getContext(), "Order Accepted!", Toast.LENGTH_SHORT).show());
            }
        }
    }

    private void loadDashboardData() {
        // Replace this with real Firebase data fetch
        tvOwnerName.setText("John's Tacos");
        tvTodayRevenue.setText("$1,234");
        tvTodayOrders.setText("45");

        // Sample default toggle
        boolean truckOpen = true;
        switchStatus.setChecked(truckOpen);
        setStatusUI(truckOpen);

        loadActiveOrders();
    }

    private void setStatusUI(boolean isOpen) {
        if (isOpen) {
            tvStatusText.setText(STATUS_OPEN);
            tvStatusText.setTextColor(getResources().getColor(R.color.green, null));
            Toast.makeText(getContext(), "Your food truck is now OPEN", Toast.LENGTH_SHORT).show();
        } else {
            tvStatusText.setText(STATUS_CLOSED);
            tvStatusText.setTextColor(getResources().getColor(R.color.red, null));
            Toast.makeText(getContext(), "Your food truck is now CLOSED", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateTruckStatus(boolean isOpen) {
        // TODO: Update this status in Firestore or Firebase Realtime Database
        // Example:
        // db.collection("trucks").document(uid).update("open", isOpen);
    }

    private void loadActiveOrders() {
        // TODO: Fetch from database and dynamically populate
    }

    @Override
    public void onResume() {
        super.onResume();
        loadDashboardData(); // Refresh data
    }
}
