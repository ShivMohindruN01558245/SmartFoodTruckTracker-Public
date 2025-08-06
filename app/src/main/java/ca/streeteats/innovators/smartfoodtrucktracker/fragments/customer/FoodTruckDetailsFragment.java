package ca.streeteats.innovators.smartfoodtrucktracker.fragments.customer;

//(fixed cart error before because of firebase rules)

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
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
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

import ca.streeteats.innovators.smartfoodtrucktracker.R;
import ca.streeteats.innovators.smartfoodtrucktracker.models.MenuItem;

public class FoodTruckDetailsFragment extends Fragment {

    private static final String TAG = "FoodTruckDetails";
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
    private FloatingActionButton fabViewCart;
    private LinearLayout menuItemsContainer;

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private int cartItemCount = 0;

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
        auth = FirebaseAuth.getInstance();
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
        loadCartItemCount();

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
        fabViewCart = view.findViewById(R.id.fabViewCart);

        menuItemsContainer = view.findViewById(R.id.menuItemsContainer);
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());

        btnDirections.setOnClickListener(v -> openDirections());

        btnCall.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Call feature coming soon!", Toast.LENGTH_SHORT).show();
        });

        btnFavorite.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Added to favorites!", Toast.LENGTH_SHORT).show();
        });

        fabViewCart.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), CartActivity.class);
            intent.putExtra("truckId", truckId);
            intent.putExtra("truckName", truckName);
            startActivity(intent);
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

                        for (DocumentSnapshot doc : queryDocumentSnapshots) {
                            MenuItem item = doc.toObject(MenuItem.class);
                            if (item != null) {
                                item.setId(doc.getId());
                                addMenuItemView(item);
                            }
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to load menu items", e);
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
        MaterialButton btnAddToCart = itemView.findViewById(R.id.btnAddToCart);

        tvName.setText(item.getName());
        tvDescription.setText(item.getDescription());
        tvPrice.setText(String.format("$%.2f", item.getPrice()));
        tvCategory.setText(item.getCategory());

        btnAddToCart.setOnClickListener(v -> addToCart(item, btnAddToCart));

        menuItemsContainer.addView(itemView);
    }

    private void addToCart(MenuItem item, MaterialButton button) {
        // Check authentication first
        if (auth.getCurrentUser() == null) {
            Toast.makeText(getContext(), "Please log in to add items to cart", Toast.LENGTH_SHORT).show();
            return;
        }

        // Update button state
        button.setEnabled(false);
        button.setText("Adding...");

        String userId = auth.getCurrentUser().getUid();
        Log.d(TAG, "Adding item to cart for user: " + userId);

        // Create cart item data
        Map<String, Object> cartItemData = new HashMap<>();
        cartItemData.put("itemId", item.getId());
        cartItemData.put("name", item.getName());
        cartItemData.put("description", item.getDescription());
        cartItemData.put("price", item.getPrice());
        cartItemData.put("category", item.getCategory());
        cartItemData.put("truckId", truckId);
        cartItemData.put("truckName", truckName);
        cartItemData.put("quantity", 1);
        cartItemData.put("timestamp", System.currentTimeMillis());

        // Check if item already exists in cart
        db.collection("users").document(userId)
                .collection("cart")
                .whereEqualTo("itemId", item.getId())
                .whereEqualTo("truckId", truckId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        // Item exists, update quantity
                        DocumentSnapshot existingItem = queryDocumentSnapshots.getDocuments().get(0);
                        Long currentQuantity = existingItem.getLong("quantity");
                        int newQuantity = (currentQuantity != null ? currentQuantity.intValue() : 0) + 1;

                        existingItem.getReference()
                                .update("quantity", newQuantity)
                                .addOnSuccessListener(aVoid -> {
                                    Log.d(TAG, "Updated item quantity to: " + newQuantity);
                                    showAddToCartSuccess(button);
                                    updateCartCount();
                                    Toast.makeText(getContext(), "Item quantity updated in cart", Toast.LENGTH_SHORT).show();
                                })
                                .addOnFailureListener(e -> {
                                    Log.e(TAG, "Failed to update item quantity", e);
                                    showAddToCartError(button, "Failed to update quantity");
                                });
                    } else {
                        // Create new cart item
                        db.collection("users").document(userId)
                                .collection("cart")
                                .add(cartItemData)
                                .addOnSuccessListener(documentReference -> {
                                    Log.d(TAG, "Item added to cart with ID: " + documentReference.getId());
                                    showAddToCartSuccess(button);
                                    updateCartCount();
                                    Toast.makeText(getContext(), "Item added to cart", Toast.LENGTH_SHORT).show();
                                })
                                .addOnFailureListener(e -> {
                                    Log.e(TAG, "Failed to add item to cart", e);
                                    showAddToCartError(button, "Failed to add item to cart");
                                });
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to check existing cart items", e);
                    showAddToCartError(button, "Failed to check cart");
                });
    }

    private void showAddToCartSuccess(MaterialButton button) {
        button.setText("Added!");
        button.setBackgroundTintList(getResources().getColorStateList(R.color.green));

        // Reset button after 1.5 seconds
        button.postDelayed(() -> {
            if (button != null && getContext() != null) {
                button.setText("Add");
                button.setBackgroundTintList(getResources().getColorStateList(R.color.primary_green));
                button.setEnabled(true);
            }
        }, 1500);
    }

    private void showAddToCartError(MaterialButton button, String errorMessage) {
        button.setText("Add");
        button.setEnabled(true);
        Toast.makeText(getContext(), errorMessage, Toast.LENGTH_LONG).show();
    }

    private void loadCartItemCount() {
        if (auth.getCurrentUser() == null) return;

        String userId = auth.getCurrentUser().getUid();
        db.collection("users").document(userId)
                .collection("cart")
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Log.e(TAG, "Error loading cart count", error);
                        return;
                    }

                    if (value != null) {
                        cartItemCount = value.size();
                        updateCartBadge();
                    }
                });
    }

    private void updateCartCount() {
        loadCartItemCount();
    }

    private void updateCartBadge() {
        if (fabViewCart != null) {
            if (cartItemCount > 0) {
                fabViewCart.setVisibility(View.VISIBLE);
                // You can add a badge to show count if needed
            } else {
                fabViewCart.setVisibility(View.GONE);
            }
        }
    }

    private void openDirections() {
        String uri = String.format("google.navigation:q=%f,%f", latitude, longitude);
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
        intent.setPackage("com.google.android.apps.maps");

        if (intent.resolveActivity(getActivity().getPackageManager()) != null) {
            startActivity(intent);
        } else {
            String webUri = String.format("https://www.google.com/maps/dir/?api=1&destination=%f,%f",
                    latitude, longitude);
            Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(webUri));
            startActivity(webIntent);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        updateCartCount();
    }
}