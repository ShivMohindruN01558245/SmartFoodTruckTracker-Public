package ca.streeteats.innovators.smartfoodtrucktracker.fragments.owner;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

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
        // Text Views
        tvOwnerName = view.findViewById(R.id.tvOwnerName);
        tvStatusText = view.findViewById(R.id.tvStatusText);
        tvTodayRevenue = view.findViewById(R.id.tvTodayRevenue);
        tvTodayOrders = view.findViewById(R.id.tvTodayOrders);
        tvViewAllOrders = view.findViewById(R.id.tvViewAllOrders);

        // Switch
        switchStatus = view.findViewById(R.id.switchStatus);

        // Containers
        activeOrdersContainer = view.findViewById(R.id.activeOrdersContainer);

        // Quick Action Cards
        cardMenuManagement = view.findViewById(R.id.cardMenuManagement);
        cardAnalytics = view.findViewById(R.id.cardAnalytics);
        cardLocation = view.findViewById(R.id.cardLocation);
        cardReviews = view.findViewById(R.id.cardReviews);
    }

    private void setupClickListeners() {
        // Status Switch
        switchStatus.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                tvStatusText.setText("OPEN");
                tvStatusText.setTextColor(getResources().getColor(R.color.green));
                Toast.makeText(getContext(), "Your food truck is now OPEN", Toast.LENGTH_SHORT).show();
            } else {
                tvStatusText.setText("CLOSED");
                tvStatusText.setTextColor(getResources().getColor(R.color.red));
                Toast.makeText(getContext(), "Your food truck is now CLOSED", Toast.LENGTH_SHORT).show();
            }
            updateTruckStatus(isChecked);
        });

        // View All Orders
        tvViewAllOrders.setOnClickListener(v -> {
            // Navigate to Orders Fragment
            Toast.makeText(getContext(), "Navigate to Orders", Toast.LENGTH_SHORT).show();
            // TODO: Implement navigation to orders fragment
        });

        // Quick Action Cards
        cardMenuManagement.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Opening Menu Management", Toast.LENGTH_SHORT).show();
            // TODO: Navigate to Menu Management
        });

        cardAnalytics.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Opening Analytics", Toast.LENGTH_SHORT).show();
            // TODO: Navigate to Analytics
        });

        cardLocation.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Opening Location Settings", Toast.LENGTH_SHORT).show();
            // TODO: Navigate to Location/Map
        });

        cardReviews.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Opening Reviews", Toast.LENGTH_SHORT).show();
            // TODO: Navigate to Reviews
        });

        // Sample Accept Order Button
        View sampleOrderCard = activeOrdersContainer.getChildAt(0);
        if (sampleOrderCard != null) {
            View acceptButton = sampleOrderCard.findViewById(R.id.btnAcceptOrder);
            if (acceptButton != null) {
                acceptButton.setOnClickListener(v -> {
                    Toast.makeText(getContext(), "Order Accepted!", Toast.LENGTH_SHORT).show();
                    // TODO: Implement order acceptance logic
                });
            }
        }
    }

    private void loadDashboardData() {
        // TODO: Load actual data from backend/database

        // Set sample data
        tvOwnerName.setText("John's Tacos");
        tvTodayRevenue.setText("$1,234");
        tvTodayOrders.setText("45");

        // Load active orders
        loadActiveOrders();
    }

    private void loadActiveOrders() {
        // TODO: Load actual active orders from backend
        // For now, the sample order is already in the layout

        // You would typically:
        // 1. Clear activeOrdersContainer
        // 2. Fetch orders from API/Database
        // 3. Inflate order cards dynamically
        // 4. Add them to activeOrdersContainer
    }

    private void updateTruckStatus(boolean isOpen) {
        // TODO: Update truck status in backend/database
        // This would typically make an API call to update the truck's status
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh dashboard data when fragment resumes
        loadDashboardData();
    }
}