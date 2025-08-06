/*Full Name: Renz Jubran Abdul Baki, Shiv Mohindru, Arya Ketankumar Patel, Newkarin Rai
. student ID: n01556548, n01558245, n01540737, n01558307. Section Number: Group 3 */

package ca.streeteats.innovators.smartfoodtrucktracker.fragments.customer;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

import ca.streeteats.innovators.smartfoodtrucktracker.R;
import ca.streeteats.innovators.smartfoodtrucktracker.adapters.CartAdapter;
import ca.streeteats.innovators.smartfoodtrucktracker.models.CartItem;

public class CartActivity extends AppCompatActivity implements CartAdapter.OnCartItemChangeListener {

    private static final int REQUEST_CHECKOUT = 1001;

    private RecyclerView rvCartItems;
    private LinearLayout llEmptyCart, llCheckoutSection;
    private TextView tvTotalPrice, tvRestaurantName, tvRestaurantAddress;
    private MaterialButton btnCheckout, btnAddItems;
    private ImageButton btnBack;

    private CartAdapter cartAdapter;
    private List<CartItem> cartItems;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private String currentTruckId;
    private String currentTruckName;
    private double totalPrice = 0.0;

    // Activity result launcher for checkout
    private ActivityResultLauncher<Intent> checkoutLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    boolean success = result.getData().getBooleanExtra("success", false);
                    String orderId = result.getData().getStringExtra("orderId");

                    if (success) {
                        Toast.makeText(this, "Order placed successfully! Order ID: " + orderId,
                                Toast.LENGTH_LONG).show();
                        // Cart should be empty now, reload to reflect this
                        loadCartItems();
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_cart);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.btn_back), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Get truck info from intent
        currentTruckId = getIntent().getStringExtra("truckId");
        currentTruckName = getIntent().getStringExtra("truckName");

        initializeViews();
        setupFirebase();
        setupClickListeners();
        loadCartItems();
    }

    private void initializeViews() {
        rvCartItems = findViewById(R.id.rv_cart_items);
        llEmptyCart = findViewById(R.id.ll_empty_cart);
        llCheckoutSection = findViewById(R.id.ll_checkout_section);
        tvTotalPrice = findViewById(R.id.tv_total_price);
        tvRestaurantName = findViewById(R.id.tv_restaurant_name);
        tvRestaurantAddress = findViewById(R.id.tv_restaurant_address);
        btnCheckout = findViewById(R.id.btn_checkout);
        btnAddItems = findViewById(R.id.btn_add_items);
        btnBack = findViewById(R.id.btn_back);

        cartItems = new ArrayList<>();
        cartAdapter = new CartAdapter(cartItems, this);
        rvCartItems.setLayoutManager(new LinearLayoutManager(this));
        rvCartItems.setAdapter(cartAdapter);
    }

    private void setupFirebase() {
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnAddItems.setOnClickListener(v -> {
            // Navigate back to food truck details or main screen
            finish();
        });

        btnCheckout.setOnClickListener(v -> {
            if (cartItems.isEmpty()) {
                Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }
            proceedToCheckout();
        });
    }

    private void loadCartItems() {
        String userId = auth.getCurrentUser().getUid();

        db.collection("users").document(userId)
                .collection("cart")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    cartItems.clear();

                    if (queryDocumentSnapshots.isEmpty()) {
                        showEmptyCartState();
                        return;
                    }

                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        CartItem item = doc.toObject(CartItem.class);
                        if (item != null) {
                            item.setDocumentId(doc.getId());
                            cartItems.add(item);

                            // Set current truck ID from first item
                            if (currentTruckId == null) {
                                currentTruckId = item.getTruckId();
                                currentTruckName = item.getTruckName();
                                loadTruckInfo(currentTruckId);
                            }
                        }
                    }

                    cartAdapter.notifyDataSetChanged();
                    updateTotalPrice();
                    showCartWithItems();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load cart items", Toast.LENGTH_SHORT).show();
                    showEmptyCartState();
                });
    }

    private void loadTruckInfo(String truckId) {
        db.collection("trucks").document(truckId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String name = documentSnapshot.getString("name");
                        String address = documentSnapshot.getString("address");

                        tvRestaurantName.setText(name != null ? name : "Food Truck");
                        tvRestaurantAddress.setText(address != null ? address : "Location unavailable");

                        // Update current truck name
                        if (name != null) currentTruckName = name;
                    }
                })
                .addOnFailureListener(e -> {
                    tvRestaurantName.setText("Food Truck");
                    tvRestaurantAddress.setText("Location unavailable");
                });
    }

    private void showEmptyCartState() {
        llEmptyCart.setVisibility(View.VISIBLE);
        rvCartItems.setVisibility(View.GONE);
        llCheckoutSection.setVisibility(View.GONE);
    }

    private void showCartWithItems() {
        llEmptyCart.setVisibility(View.GONE);
        rvCartItems.setVisibility(View.VISIBLE);
        llCheckoutSection.setVisibility(View.VISIBLE);
    }

    private void updateTotalPrice() {
        totalPrice = 0.0;
        for (CartItem item : cartItems) {
            totalPrice += item.getPrice() * item.getQuantity();
        }
        tvTotalPrice.setText(String.format("$%.2f", totalPrice));
    }

    @Override
    public void onQuantityChanged(CartItem item, int newQuantity) {
        if (newQuantity <= 0) {
            removeCartItem(item);
        } else {
            updateCartItemQuantity(item, newQuantity);
        }
    }

    @Override
    public void onItemRemoved(CartItem item) {
        removeCartItem(item);
    }

    private void updateCartItemQuantity(CartItem item, int newQuantity) {
        String userId = auth.getCurrentUser().getUid();

        db.collection("users").document(userId)
                .collection("cart").document(item.getDocumentId())
                .update("quantity", newQuantity)
                .addOnSuccessListener(aVoid -> {
                    item.setQuantity(newQuantity);
                    cartAdapter.notifyDataSetChanged();
                    updateTotalPrice();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to update quantity", Toast.LENGTH_SHORT).show();
                });
    }

    private void removeCartItem(CartItem item) {
        String userId = auth.getCurrentUser().getUid();

        db.collection("users").document(userId)
                .collection("cart").document(item.getDocumentId())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    cartItems.remove(item);
                    cartAdapter.notifyDataSetChanged();
                    updateTotalPrice();

                    if (cartItems.isEmpty()) {
                        showEmptyCartState();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to remove item", Toast.LENGTH_SHORT).show();
                });
    }

    private void proceedToCheckout() {
        // Validate cart has items
        if (cartItems.isEmpty()) {
            Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate we have truck info
        if (currentTruckId == null || currentTruckId.isEmpty()) {
            Toast.makeText(this, "Invalid truck information", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create checkout intent
        Intent checkoutIntent = new Intent(this, CheckoutActivity.class);
        checkoutIntent.putExtra("truckId", currentTruckId);
        checkoutIntent.putExtra("truckName", currentTruckName);
        checkoutIntent.putExtra("totalAmount", totalPrice);

        // Launch checkout activity
        checkoutLauncher.launch(checkoutIntent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload cart items when returning to this activity
        loadCartItems();
    }
}