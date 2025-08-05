package ca.streeteats.innovators.smartfoodtrucktracker.fragments.customer;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.firestore.FirebaseFirestore;

import ca.streeteats.innovators.smartfoodtrucktracker.R;
import ca.streeteats.innovators.smartfoodtrucktracker.models.MenuItem;

public class FoodTruckDetailsFragment extends Fragment {

    private static final String ARG_TRUCK_ID = "truck_id";
    private static final String ARG_TRUCK_NAME = "truck_name";
    private static final String ARG_FOOD_TYPE = "food_type";
    private static final String ARG_IS_OPEN = "is_open";
    private static final String ARG_RATING = "rating";
    private static final String ARG_DISTANCE = "distance";
    private static final String ARG_LATITUDE = "latitude";
    private static final String ARG_LONGITUDE = "longitude";

    private String truckId;
    private String truckName;
    private String foodType;
    private boolean isOpen;
    private float rating;
    private float distance;
    private double latitude;
    private double longitude;

    private TextView tvTruckName, tvFoodType, tvStatus, tvRating, tvDistance, tvEmptyMenu;
    private ImageButton btnBack, btnFavorite;
    private MaterialButton btnDirections, btnCall;
    private LinearLayout menuItemsContainer;

    private FirebaseFirestore db;

    public static FoodTruckDetailsFragment newInstance(String truckId, String truckName,
                                                       String foodType, boolean isOpen, float rating, float distance,
                                                       double latitude, double longitude) {
        FoodTruckDetailsFragment fragment = new FoodTruckDetailsFragment();
        Bundle args = new Bundle();
        args.putString(ARG_TRUCK_ID, truckId);
        args.putString(ARG_TRUCK_NAME, truckName);
        args.putString(ARG_FOOD_TYPE, foodType);
        args.putBoolean(ARG_IS_OPEN, isOpen);
        args.putFloat(ARG_RATING, rating);
        args.putFloat(ARG_DISTANCE, distance);
        args.putDouble(ARG_LATITUDE, latitude);
        args.putDouble(ARG_LONGITUDE, longitude);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            truckId = getArguments().getString(ARG_TRUCK_ID);
            truckName = getArguments().getString(ARG_TRUCK_NAME);
            foodType = getArguments().getString(ARG_FOOD_TYPE);
            isOpen = getArguments().getBoolean(ARG_IS_OPEN);
            rating = getArguments().getFloat(ARG_RATING);
            distance = getArguments().getFloat(ARG_DISTANCE);
            latitude = getArguments().getDouble(ARG_LATITUDE);
            longitude = getArguments().getDouble(ARG_LONGITUDE);
        }
        db = FirebaseFirestore.getInstance();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_food_truck_details, container, false);

        initializeViews(view);
        setupClickListeners();
        displayTruckInfo();
        loadMenuItems();

        return view;
    }

    private void initializeViews(View view) {
        tvTruckName = view.findViewById(R.id.tvTruckName);
        tvFoodType = view.findViewById(R.id.tvFoodType);
        tvStatus = view.findViewById(R.id.tvStatus);
        tvRating = view.findViewById(R.id.tvRating);
        tvDistance = view.findViewById(R.id.tvDistance);
        tvEmptyMenu = view.findViewById(R.id.tvEmptyMenu);

        btnBack = view.findViewById(R.id.btnBack);
        btnFavorite = view.findViewById(R.id.btnFavorite);
        btnDirections = view.findViewById(R.id.btnDirections);
        btnCall = view.findViewById(R.id.btnCall);

        menuItemsContainer = view.findViewById(R.id.menuItemsContainer);
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());

        btnDirections.setOnClickListener(v -> openDirections());

        btnCall.setOnClickListener(v -> {
            // TODO: Implement call functionality when phone number is available
            Toast.makeText(getContext(), "Call feature coming soon!", Toast.LENGTH_SHORT).show();
        });

        btnFavorite.setOnClickListener(v -> {
            // TODO: Implement favorite functionality
            Toast.makeText(getContext(), "Added to favorites!", Toast.LENGTH_SHORT).show();
        });
    }

    private void displayTruckInfo() {
        tvTruckName.setText(truckName);
        tvFoodType.setText(foodType);
        tvStatus.setText(isOpen ? "OPEN" : "CLOSED");
        tvStatus.setBackgroundColor(getResources().getColor(isOpen ? R.color.green : R.color.red));
        tvRating.setText(String.valueOf(rating));
        tvDistance.setText(String.format("%.1f miles away", distance));
    }

    private void loadMenuItems() {
        db.collection("trucks").document(truckId)
                .collection("menu")
                .whereEqualTo("available", true)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    menuItemsContainer.removeAllViews();

                    if (queryDocumentSnapshots.isEmpty()) {
                        tvEmptyMenu.setVisibility(View.VISIBLE);
                        menuItemsContainer.setVisibility(View.GONE);
                    } else {
                        tvEmptyMenu.setVisibility(View.GONE);
                        menuItemsContainer.setVisibility(View.VISIBLE);

                        for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots) {
                            MenuItem item = doc.toObject(MenuItem.class);
                            if (item != null) {
                                addMenuItemView(item);
                            }
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Failed to load menu", Toast.LENGTH_SHORT).show();
                    tvEmptyMenu.setVisibility(View.VISIBLE);
                });
    }

    private void addMenuItemView(MenuItem item) {
        View itemView = LayoutInflater.from(getContext())
                .inflate(R.layout.item_menu_customer, menuItemsContainer, false);

        TextView tvName = itemView.findViewById(R.id.tvItemName);
        TextView tvDescription = itemView.findViewById(R.id.tvItemDescription);
        TextView tvPrice = itemView.findViewById(R.id.tvItemPrice);
        TextView tvCategory = itemView.findViewById(R.id.tvItemCategory);

        tvName.setText(item.getName());
        tvDescription.setText(item.getDescription());
        tvPrice.setText(String.format("$%.2f", item.getPrice()));
        tvCategory.setText(item.getCategory());

        menuItemsContainer.addView(itemView);
    }

    private void openDirections() {
        String uri = String.format("google.navigation:q=%f,%f", latitude, longitude);
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
        intent.setPackage("com.google.android.apps.maps");

        if (intent.resolveActivity(getActivity().getPackageManager()) != null) {
            startActivity(intent);
        } else {
            // Fallback to web browser
            String webUri = String.format("https://www.google.com/maps/dir/?api=1&destination=%f,%f",
                    latitude, longitude);
            Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(webUri));
            startActivity(webIntent);
        }
    }
}