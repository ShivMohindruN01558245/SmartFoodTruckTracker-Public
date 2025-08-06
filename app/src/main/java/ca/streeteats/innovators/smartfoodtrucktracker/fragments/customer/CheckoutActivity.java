package ca.streeteats.innovators.smartfoodtrucktracker.fragments.customer;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;
import com.google.firebase.Timestamp;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import ca.streeteats.innovators.smartfoodtrucktracker.R;
import ca.streeteats.innovators.smartfoodtrucktracker.models.CartItem;

public class CheckoutActivity extends AppCompatActivity {

    private static final String TAG = "CheckoutActivity";

    private TextView tvOrderTotal;
    private EditText etCustomerNotes, etCustomerName, etCustomerPhone;
    private RadioGroup rgPaymentMethod;
    private Button btnPlaceOrder, btnCancel;
    private ProgressBar progressBar;
    private LinearLayout layoutCheckoutForm;
    private ImageButton btnBackCheckout;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private List<CartItem> cartItems;
    private String truckId;
    private String truckName;
    private double totalAmount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.d(TAG, "🏁 CheckoutActivity starting...");
        super.onCreate(savedInstanceState);

        try {
            setContentView(R.layout.activity_checkout);
            Log.d(TAG, "✅ Layout set successfully");

            // Get data from intent
            truckId = getIntent().getStringExtra("truckId");
            truckName = getIntent().getStringExtra("truckName");
            totalAmount = getIntent().getDoubleExtra("totalAmount", 0.0);

            Log.d(TAG, "Intent data - Truck: " + truckName + ", Total: $" + totalAmount);

            // Initialize Firebase first
            try {
                db = FirebaseFirestore.getInstance();
                auth = FirebaseAuth.getInstance();
                Log.d(TAG, "✅ Firebase initialized");

                // Check if user is logged in
                if (auth.getCurrentUser() == null) {
                    Log.e(TAG, "❌ User not logged in");
                    Toast.makeText(this, "Please log in first", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
                Log.d(TAG, "✅ User is logged in: " + auth.getCurrentUser().getUid());

            } catch (Exception e) {
                Log.e(TAG, "❌ Firebase initialization failed", e);
                Toast.makeText(this, "Firebase error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                finish();
                return;
            }

            initializeViews();
            Log.d(TAG, "✅ Views initialized");

            setupClickListeners();
            Log.d(TAG, "✅ Click listeners set");

            cartItems = new ArrayList<>();
            Log.d(TAG, "✅ Cart items list initialized");

            // Load cart items after everything else is set up
            loadCartItems();
            Log.d(TAG, "✅ LoadCartItems called");

            Log.d(TAG, "🎉 CheckoutActivity setup completed successfully");

        } catch (Exception e) {
            Log.e(TAG, "💥 Critical error in CheckoutActivity onCreate", e);
            Toast.makeText(this, "Checkout Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void initializeViews() {
        try {
            tvOrderTotal = findViewById(R.id.tv_order_total);
            etCustomerNotes = findViewById(R.id.et_customer_notes);
            etCustomerName = findViewById(R.id.et_customer_name);
            etCustomerPhone = findViewById(R.id.et_customer_phone);
            rgPaymentMethod = findViewById(R.id.rg_payment_method);
            btnPlaceOrder = findViewById(R.id.btn_place_order);
            btnCancel = findViewById(R.id.btn_cancel);
            progressBar = findViewById(R.id.progress_bar);
            layoutCheckoutForm = findViewById(R.id.layout_checkout_form);
            btnBackCheckout = findViewById(R.id.btn_back_checkout);

            // Set total amount
            if (tvOrderTotal != null) {
                tvOrderTotal.setText(String.format("$%.2f", totalAmount));
                Log.d(TAG, "✅ Total amount set to: $" + totalAmount);
            }

            // Pre-fill user info if available
            prefillUserInfo();

        } catch (Exception e) {
            Log.e(TAG, "❌ Error in initializeViews", e);
            throw e;
        }
    }

    private void setupClickListeners() {
        try {
            if (btnPlaceOrder != null) {
                btnPlaceOrder.setOnClickListener(v -> processCheckout());
            }
            if (btnCancel != null) {
                btnCancel.setOnClickListener(v -> finish());
            }
            if (btnBackCheckout != null) {
                btnBackCheckout.setOnClickListener(v -> finish());
            }
            Log.d(TAG, "✅ Click listeners set successfully");

        } catch (Exception e) {
            Log.e(TAG, "❌ Error setting click listeners", e);
            throw e;
        }
    }

    private void prefillUserInfo() {
        try {
            if (auth == null || auth.getCurrentUser() == null) {
                Log.w(TAG, "⚠️ Cannot prefill user info - user not authenticated");
                return;
            }

            String userId = auth.getCurrentUser().getUid();
            Log.d(TAG, "Prefilling user info for: " + userId);

            db.collection("users").document(userId)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        try {
                            if (documentSnapshot.exists()) {
                                String name = documentSnapshot.getString("name");
                                String phone = documentSnapshot.getString("phone");

                                if (name != null && etCustomerName != null) {
                                    etCustomerName.setText(name);
                                    Log.d(TAG, "✅ Prefilled name: " + name);
                                }
                                if (phone != null && etCustomerPhone != null) {
                                    etCustomerPhone.setText(phone);
                                    Log.d(TAG, "✅ Prefilled phone: " + phone);
                                }
                            } else {
                                Log.d(TAG, "No user document found, skipping prefill");
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "Error processing user document", e);
                        }
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Failed to load user info for prefill", e);
                        // Don't show error to user, just log it
                    });

        } catch (Exception e) {
            Log.e(TAG, "Error in prefillUserInfo", e);
        }
    }

    private void loadCartItems() {
        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        db.collection("users").document(userId)
                .collection("cart")
                .whereEqualTo("truckId", truckId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    cartItems.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        CartItem item = doc.toObject(CartItem.class);
                        if (item != null) {
                            item.setDocumentId(doc.getId());
                            cartItems.add(item);
                        }
                    }
                    Log.d(TAG, "Loaded " + cartItems.size() + " cart items");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to load cart items", e);
                    Toast.makeText(this, "Failed to load cart items", Toast.LENGTH_SHORT).show();
                });
    }

    private void processCheckout() {
        // Validate input
        if (!validateInput()) return;

        showLoading(true);

        // Create order data
        String orderId = db.collection("orders").document().getId();
        Map<String, Object> orderData = createOrderData(orderId);

        // Create batch write for atomic operation
        WriteBatch batch = db.batch();

        // 1. Create order document
        batch.set(db.collection("orders").document(orderId), orderData);

        // 2. Add order to truck owner's incoming orders
        batch.set(db.collection("trucks").document(truckId)
                .collection("incomingOrders").document(orderId), orderData);

        // 3. Add order to customer's order history
        String userId = auth.getCurrentUser().getUid();
        batch.set(db.collection("users").document(userId)
                .collection("orders").document(orderId), orderData);

        // 4. Clear cart items
        for (CartItem item : cartItems) {
            batch.delete(db.collection("users").document(userId)
                    .collection("cart").document(item.getDocumentId()));
        }

        // Execute batch
        batch.commit()
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Order placed successfully: " + orderId);
                    showLoading(false);
                    showOrderSuccess(orderId);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to place order", e);
                    showLoading(false);
                    Toast.makeText(this, "Failed to place order: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private boolean validateInput() {
        String name = etCustomerName.getText().toString().trim();
        String phone = etCustomerPhone.getText().toString().trim();

        if (name.isEmpty()) {
            etCustomerName.setError("Name is required");
            etCustomerName.requestFocus();
            return false;
        }

        if (phone.isEmpty()) {
            etCustomerPhone.setError("Phone number is required");
            etCustomerPhone.requestFocus();
            return false;
        }

        if (rgPaymentMethod.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Please select a payment method", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    // UPDATED METHOD - This is the key fix
    private Map<String, Object> createOrderData(String orderId) {
        Map<String, Object> orderData = new HashMap<>();

        // Basic order info
        orderData.put("orderId", orderId);
        orderData.put("customerId", auth.getCurrentUser().getUid());
        orderData.put("customerName", etCustomerName.getText().toString().trim());
        orderData.put("customerPhone", etCustomerPhone.getText().toString().trim());
        orderData.put("customerEmail", auth.getCurrentUser().getEmail());

        // Truck info
        orderData.put("truckId", truckId);
        orderData.put("truckName", truckName);

        // Order details
        orderData.put("totalAmount", totalAmount);
        orderData.put("status", "pending");
        orderData.put("paymentMethod", getSelectedPaymentMethod());
        orderData.put("customerNotes", etCustomerNotes.getText().toString().trim());

        // Timestamps - ADD THESE NEW FIELDS
        long currentTime = System.currentTimeMillis();
        orderData.put("orderTime", currentTime); // Keep existing field
        orderData.put("createdAt", new Timestamp(new Date())); // NEW - for OwnerDashboard
        orderData.put("estimatedReadyTime", currentTime + (30 * 60 * 1000)); // 30 minutes from now

        // Date field - ADD THIS NEW FIELD
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        orderData.put("date", sdf.format(new Date())); // NEW - for OwnerDashboard queries

        // Create items summary string - ADD THIS NEW FIELD
        StringBuilder itemsSummary = new StringBuilder();
        for (int i = 0; i < cartItems.size(); i++) {
            CartItem item = cartItems.get(i);
            if (i > 0) itemsSummary.append(", ");
            itemsSummary.append(item.getQuantity()).append("x ").append(item.getName());
        }
        orderData.put("items", itemsSummary.toString()); // NEW - for display in OwnerDashboard

        // Order items array (keep existing structure for detailed data)
        List<Map<String, Object>> orderItemsArray = new ArrayList<>();
        for (CartItem item : cartItems) {
            Map<String, Object> orderItem = new HashMap<>();
            orderItem.put("itemId", item.getItemId());
            orderItem.put("name", item.getName());
            orderItem.put("description", item.getDescription());
            orderItem.put("price", item.getPrice());
            orderItem.put("quantity", item.getQuantity());
            orderItem.put("category", item.getCategory());
            orderItem.put("subtotal", item.getPrice() * item.getQuantity());
            orderItemsArray.add(orderItem);
        }
        orderData.put("orderItems", orderItemsArray); // Renamed to avoid conflict with items string
        orderData.put("itemCount", cartItems.size());

        Log.d(TAG, "=== ORDER DATA CREATED ===");
        Log.d(TAG, "Order ID: " + orderId);
        Log.d(TAG, "Truck ID: " + truckId);
        Log.d(TAG, "Date: " + orderData.get("date"));
        Log.d(TAG, "Status: " + orderData.get("status"));
        Log.d(TAG, "Items: " + orderData.get("items"));
        Log.d(TAG, "Total: " + totalAmount);

        return orderData;
    }

    private String getSelectedPaymentMethod() {
        int checkedId = rgPaymentMethod.getCheckedRadioButtonId();
        if (checkedId != -1) {
            RadioButton selectedRadioButton = findViewById(checkedId);
            return selectedRadioButton.getText().toString();
        }
        return "Cash at pickup";
    }

    private void showLoading(boolean show) {
        if (show) {
            progressBar.setVisibility(View.VISIBLE);
            layoutCheckoutForm.setVisibility(View.GONE);
            btnPlaceOrder.setEnabled(false);
        } else {
            progressBar.setVisibility(View.GONE);
            layoutCheckoutForm.setVisibility(View.VISIBLE);
            btnPlaceOrder.setEnabled(true);
        }
    }

    private void showOrderSuccess(String orderId) {
        Toast.makeText(this, "Order placed successfully! Order ID: " + orderId, Toast.LENGTH_LONG).show();

        // Navigate back with success result
        Intent intent = new Intent();
        intent.putExtra("orderId", orderId);
        intent.putExtra("success", true);
        setResult(RESULT_OK, intent);
        finish();
    }
}