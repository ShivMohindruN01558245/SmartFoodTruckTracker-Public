package ca.streeteats.innovators.smartfoodtrucktracker.activities;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

import ca.streeteats.innovators.smartfoodtrucktracker.R;
import ca.streeteats.innovators.smartfoodtrucktracker.fragments.common.ProfileActivity;
import ca.streeteats.innovators.smartfoodtrucktracker.fragments.common.SettingActivity;

public class PaymentActivity extends AppCompatActivity {

    private EditText nameEditText, cardNumberEditText, expiryEditText, cvvEditText;
    private CheckBox saveCardCheckBox;
    private Button doneButton;
    private ImageButton backButton;
    private ProgressBar progressBar;

    private static final String PREFS_NAME = "AppSettingsPrefs";
    private static final String TAG = "PaymentActivity";
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        // Initialize Firebase
        initializeFirebase();

        // Initialize Views
        initializeViews();

        // Setup click listeners
        setupClickListeners();

        // Load saved card details if user opted to save them
        loadSavedCardDetails();
    }

    private void initializeFirebase() {
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        if (auth.getCurrentUser() != null) {
            userId = auth.getCurrentUser().getUid();
            Log.d(TAG, "User authenticated with ID: " + userId);
        } else {
            Log.e(TAG, "User not authenticated");
            Toast.makeText(this, "Please log in to continue", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initializeViews() {
        backButton = findViewById(R.id.btn_back_payment);
        nameEditText = findViewById(R.id.nameEditText);
        cardNumberEditText = findViewById(R.id.cardNumberEditText);
        expiryEditText = findViewById(R.id.expiryEditText);
        cvvEditText = findViewById(R.id.cvvEditText);
        saveCardCheckBox = findViewById(R.id.saveCardCheckBox);
        doneButton = findViewById(R.id.doneButton);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupClickListeners() {
        backButton.setOnClickListener(v -> finish());
        doneButton.setOnClickListener(v -> processPaymentInformation());
    }

    private void processPaymentInformation() {
        String name = nameEditText.getText().toString().trim();
        String cardNumber = cardNumberEditText.getText().toString().trim();
        String expiry = expiryEditText.getText().toString().trim();
        String cvv = cvvEditText.getText().toString().trim();
        boolean saveCard = saveCardCheckBox.isChecked();

        // Validate input
        if (!validateInput(name, cardNumber, expiry, cvv)) {
            return;
        }

        // Show progress
        showLoadingState(true);

        if (saveCard) {
            saveCardToFirebase(name, cardNumber, expiry);
        } else {
            // Process payment without saving
            processPaymentOnly(name, cardNumber, expiry, cvv);
        }
    }

    private boolean validateInput(String name, String cardNumber, String expiry, String cvv) {
        if (name.isEmpty()) {
            nameEditText.setError("Name on card is required");
            nameEditText.requestFocus();
            return false;
        }

        if (cardNumber.isEmpty()) {
            cardNumberEditText.setError("Card number is required");
            cardNumberEditText.requestFocus();
            return false;
        }

        // Basic card number validation (should be 16 digits)
        if (!isValidCardNumber(cardNumber)) {
            cardNumberEditText.setError("Please enter a valid 16-digit card number");
            cardNumberEditText.requestFocus();
            return false;
        }

        if (expiry.isEmpty()) {
            expiryEditText.setError("Expiry date is required");
            expiryEditText.requestFocus();
            return false;
        }

        // Basic expiry validation (MM/YY format)
        if (!isValidExpiry(expiry)) {
            expiryEditText.setError("Please enter expiry in MM/YY format");
            expiryEditText.requestFocus();
            return false;
        }

        if (cvv.isEmpty()) {
            cvvEditText.setError("CVV is required");
            cvvEditText.requestFocus();
            return false;
        }

        // Basic CVV validation (3 or 4 digits)
        if (!isValidCVV(cvv)) {
            cvvEditText.setError("Please enter a valid 3 or 4 digit CVV");
            cvvEditText.requestFocus();
            return false;
        }

        return true;
    }

    private boolean isValidCardNumber(String cardNumber) {
        // Remove spaces and check if it's 16 digits
        String cleanNumber = cardNumber.replaceAll("\\s+", "");
        return cleanNumber.length() == 16 && cleanNumber.matches("\\d+");
    }

    private boolean isValidExpiry(String expiry) {
        // Check MM/YY format
        Pattern pattern = Pattern.compile("^(0[1-9]|1[0-2])/([0-9]{2})$");
        return pattern.matcher(expiry).matches();
    }

    private boolean isValidCVV(String cvv) {
        return cvv.length() >= 3 && cvv.length() <= 4 && cvv.matches("\\d+");
    }

    private void saveCardToFirebase(String name, String cardNumber, String expiry) {
        if (userId == null) {
            showLoadingState(false);
            Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create card data map - NEVER store CVV or full card numbers in production!
        Map<String, Object> cardData = new HashMap<>();
        cardData.put("cardHolderName", name);
        cardData.put("cardNumber", maskCardNumber(cardNumber)); // Store masked version only
        cardData.put("expiryDate", expiry);
        cardData.put("lastFourDigits", getLastFourDigits(cardNumber));
        cardData.put("cardType", getCardType(cardNumber));
        cardData.put("timestamp", new Date());
        cardData.put("isDefault", true);

        // First, remove any existing default cards
        db.collection("users").document(userId).collection("paymentMethods")
                .whereEqualTo("isDefault", true)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    // Update existing default cards to false
                    for (int i = 0; i < queryDocumentSnapshots.size(); i++) {
                        queryDocumentSnapshots.getDocuments().get(i).getReference()
                                .update("isDefault", false);
                    }

                    // Now add the new card
                    db.collection("users").document(userId).collection("paymentMethods")
                            .add(cardData)
                            .addOnSuccessListener(documentReference -> {
                                Log.d(TAG, "Card saved with ID: " + documentReference.getId());
                                showLoadingState(false);
                                Toast.makeText(this, "Payment method saved successfully!", Toast.LENGTH_SHORT).show();
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                Log.e(TAG, "Error saving card", e);
                                showLoadingState(false);
                                handleFirebaseError(e);
                            });
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error checking existing cards", e);
                    showLoadingState(false);
                    handleFirebaseError(e);
                });
    }

    private void handleFirebaseError(Exception e) {
        String errorMessage = "Failed to save payment method";

        if (e.getMessage() != null) {
            if (e.getMessage().contains("PERMISSION_DENIED")) {
                errorMessage = "Permission denied. Please check your Firebase security rules.";
            } else if (e.getMessage().contains("UNAUTHENTICATED")) {
                errorMessage = "Please log in again to continue.";
                // Optionally redirect to login
                // startActivity(new Intent(this, LoginActivity.class));
                // finish();
            }
        }

        Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
    }

    private void processPaymentOnly(String name, String cardNumber, String expiry, String cvv) {
        // Simulate payment processing
        // In a real app, this would integrate with a payment processor like Stripe, PayPal, etc.

        new android.os.Handler().postDelayed(() -> {
            showLoadingState(false);
            Toast.makeText(this, "Payment processed successfully!", Toast.LENGTH_SHORT).show();
            finish();
        }, 2000); // Simulate 2-second processing time
    }

    private void loadSavedCardDetails() {
        if (userId == null) {
            Log.w(TAG, "Cannot load saved cards - user not authenticated");
            return;
        }

        db.collection("users").document(userId).collection("paymentMethods")
                .whereEqualTo("isDefault", true)
                .limit(1)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        // Load the default card
                        Map<String, Object> cardData = queryDocumentSnapshots.getDocuments().get(0).getData();
                        if (cardData != null) {
                            nameEditText.setText((String) cardData.get("cardHolderName"));
                            cardNumberEditText.setText((String) cardData.get("cardNumber"));
                            expiryEditText.setText((String) cardData.get("expiryDate"));
                            saveCardCheckBox.setChecked(true);

                            Log.d(TAG, "Loaded saved card details");
                        }
                    } else {
                        Log.d(TAG, "No saved payment methods found");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error loading saved card", e);
                    // Don't show error to user for loading saved cards, just log it
                });
    }

    private String maskCardNumber(String cardNumber) {
        if (cardNumber.length() < 4) return cardNumber;
        String lastFour = cardNumber.substring(cardNumber.length() - 4);
        return "**** **** **** " + lastFour;
    }

    private String getLastFourDigits(String cardNumber) {
        if (cardNumber.length() < 4) return cardNumber;
        return cardNumber.substring(cardNumber.length() - 4);
    }

    private String getCardType(String cardNumber) {
        // Basic card type detection
        String cleanNumber = cardNumber.replaceAll("\\s+", "");
        if (cleanNumber.startsWith("4")) {
            return "Visa";
        } else if (cleanNumber.startsWith("5") || cleanNumber.startsWith("2")) {
            return "Mastercard";
        } else if (cleanNumber.startsWith("3")) {
            return "American Express";
        } else if (cleanNumber.startsWith("6")) {
            return "Discover";
        } else {
            return "Unknown";
        }
    }

    private void showLoadingState(boolean isLoading) {
        if (isLoading) {
            progressBar.setVisibility(View.VISIBLE);
            doneButton.setEnabled(false);
            doneButton.setAlpha(0.5f);
        } else {
            progressBar.setVisibility(View.GONE);
            doneButton.setEnabled(true);
            doneButton.setAlpha(1.0f);
        }
    }

    // Inflate menu to add logout and profile options in the toolbar
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_logout) {
            confirmLogout();
            return true;
        } else if (id == R.id.user_profile) {
            if (isCurrentActivity("ProfileActivity")) {
                Toast.makeText(this, "You are already in Profile", Toast.LENGTH_SHORT).show();
            } else {
                startActivity(new Intent(this, ProfileActivity.class));
            }
            return true;
        } else if (id == R.id.action_settings) {
            if (isCurrentActivity("SettingActivity")) {
                Toast.makeText(this, "You are already in Settings", Toast.LENGTH_SHORT).show();
            } else {
                startActivity(new Intent(this, SettingActivity.class));
            }
            return true;
        } else if (id == R.id.action_order_history) {
            if (isCurrentActivity("OrderHistoryActivity")) {
                Toast.makeText(this, "You are already in Order History", Toast.LENGTH_SHORT).show();
            } else {
                startActivity(new Intent(this, OrderHistoryActivity.class));
            }
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private boolean isCurrentActivity(String activityName) {
        String currentActivityName = this.getClass().getSimpleName();
        return currentActivityName.equals(activityName);
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Log Out")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Log Out", (dialog, which) -> performLogout())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void performLogout() {
        // Clear preferences or session if any
        SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit();
        editor.clear();
        editor.apply();

        // Sign out from Firebase
        auth.signOut();

        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}