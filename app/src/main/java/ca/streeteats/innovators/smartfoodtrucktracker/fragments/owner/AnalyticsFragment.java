package ca.streeteats.innovators.smartfoodtrucktracker.fragments.owner;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;

import ca.streeteats.innovators.smartfoodtrucktracker.R;

public class AnalyticsFragment extends Fragment {

    private MaterialButton btnToday, btnWeek, btnMonth;
    private TextView tvTotalRevenue, tvTotalOrders, tvAvgOrder, tvCustomerCount;
    private View revenueChart;

    // Track current selected period
    private String currentPeriod = "today";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_analytics, container, false);

        initializeViews(view);
        setupClickListeners();
        loadAnalyticsData("today");

        return view;
    }

    private void initializeViews(View view) {
        // Period buttons
        btnToday = view.findViewById(R.id.btnToday);
        btnWeek = view.findViewById(R.id.btnWeek);
        btnMonth = view.findViewById(R.id.btnMonth);

        // Stats TextViews
        tvTotalRevenue = view.findViewById(R.id.tvTotalRevenue);
        tvTotalOrders = view.findViewById(R.id.tvTotalOrders);
        tvAvgOrder = view.findViewById(R.id.tvAvgOrder);
        tvCustomerCount = view.findViewById(R.id.tvCustomerCount);

        // Chart placeholder
        revenueChart = view.findViewById(R.id.revenueChart);
    }

    private void setupClickListeners() {
        btnToday.setOnClickListener(v -> {
            selectPeriod("today");
            updateButtonStates(btnToday);
            loadAnalyticsData("today");
        });

        btnWeek.setOnClickListener(v -> {
            selectPeriod("week");
            updateButtonStates(btnWeek);
            loadAnalyticsData("week");
        });

        btnMonth.setOnClickListener(v -> {
            selectPeriod("month");
            updateButtonStates(btnMonth);
            loadAnalyticsData("month");
        });

        // Chart click listener (placeholder)
        revenueChart.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Chart view coming soon!", Toast.LENGTH_SHORT).show();
        });
    }

    private void selectPeriod(String period) {
        currentPeriod = period;
    }

    private void updateButtonStates(MaterialButton selectedButton) {
        // Reset all buttons to unselected state
        btnToday.setBackgroundColor(getResources().getColor(android.R.color.white));
        btnToday.setTextColor(getResources().getColor(R.color.grey_text));
        btnToday.setStrokeColorResource(R.color.grey_light);
        btnToday.setStrokeWidth(1);

        btnWeek.setBackgroundColor(getResources().getColor(android.R.color.white));
        btnWeek.setTextColor(getResources().getColor(R.color.grey_text));
        btnWeek.setStrokeColorResource(R.color.grey_light);
        btnWeek.setStrokeWidth(1);

        btnMonth.setBackgroundColor(getResources().getColor(android.R.color.white));
        btnMonth.setTextColor(getResources().getColor(R.color.grey_text));
        btnMonth.setStrokeColorResource(R.color.grey_light);
        btnMonth.setStrokeWidth(1);

        // Set selected button state
        selectedButton.setBackgroundColor(getResources().getColor(R.color.purple_500));
        selectedButton.setTextColor(getResources().getColor(android.R.color.white));
        selectedButton.setStrokeWidth(0);
    }

    private void loadAnalyticsData(String period) {
        // TODO: Load actual data from backend based on period

        // Sample data - would be replaced with API calls
        switch (period) {
            case "today":
                tvTotalRevenue.setText("$1,234");
                tvTotalOrders.setText("45");
                tvAvgOrder.setText("$27.42");
                tvCustomerCount.setText("38");
                break;

            case "week":
                tvTotalRevenue.setText("$5,234");
                tvTotalOrders.setText("156");
                tvAvgOrder.setText("$33.50");
                tvCustomerCount.setText("89");
                break;

            case "month":
                tvTotalRevenue.setText("$18,567");
                tvTotalOrders.setText("612");
                tvAvgOrder.setText("$30.34");
                tvCustomerCount.setText("287");
                break;
        }

        // Show loading feedback
        Toast.makeText(getContext(),
                "Loading " + period + " analytics...",
                Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh data when fragment resumes
        loadAnalyticsData(currentPeriod);
    }
}