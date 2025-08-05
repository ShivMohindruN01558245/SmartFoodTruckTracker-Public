package ca.streeteats.innovators.smartfoodtrucktracker.fragments.common;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import ca.streeteats.innovators.smartfoodtrucktracker.R;
import ca.streeteats.innovators.smartfoodtrucktracker.activities.FeedbackActivity;
import ca.streeteats.innovators.smartfoodtrucktracker.activities.LoginActivity;
import ca.streeteats.innovators.smartfoodtrucktracker.activities.OrderHistoryActivity;
import ca.streeteats.innovators.smartfoodtrucktracker.activities.OwnerMainActivity;
import ca.streeteats.innovators.smartfoodtrucktracker.activities.PaymentActivity;
import ca.streeteats.innovators.smartfoodtrucktracker.activities.PromotionsActivity;
import ca.streeteats.innovators.smartfoodtrucktracker.activities.ReferFriendActivity;
import ca.streeteats.innovators.smartfoodtrucktracker.fragments.common.SettingActivity;
import ca.streeteats.innovators.smartfoodtrucktracker.fragments.customer.FeedbackFragment;

public class ProfileActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private TextView tvProfileAvatar, tvName, tvSubtitle, tvPhone, tvEmail, tvWalletAmount, tvOrdersCount;
    private LinearLayout menuFeedback, menuPayment, menuRefer, menuPromotions, menuOrderHistory, menuSettings, menuLogout;
    private LinearLayout menuSwitchToOwner;

    private static final String PREFS_NAME = "AppSettingsPrefs";

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initializeViews();
        setupClickListeners();
        loadCurrentUserData();
    }

    private void initializeViews() {
        btnBack = findViewById(R.id.btn_back);
        tvProfileAvatar = findViewById(R.id.tv_profile_avatar);
        tvName = findViewById(R.id.tv_name);
        tvSubtitle = findViewById(R.id.tv_subtitle);
        tvPhone = findViewById(R.id.tv_phone);
        tvEmail = findViewById(R.id.tv_email);
        tvWalletAmount = findViewById(R.id.tv_wallet_amount);
        tvOrdersCount = findViewById(R.id.tv_orders_count);

        menuFeedback = findViewById(R.id.menu_feedback);
        menuPayment = findViewById(R.id.menu_payment);
        menuRefer = findViewById(R.id.menu_refer);
        menuPromotions = findViewById(R.id.menu_promotions);
        menuOrderHistory = findViewById(R.id.menu_order_history);
        menuSettings = findViewById(R.id.menu_settings);
        menuLogout = findViewById(R.id.menu_logout);
        menuSwitchToOwner = findViewById(R.id.menu_switch_to_owner);
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());

        menuFeedback.setOnClickListener(v -> startActivity(new Intent(this, FeedbackActivity.class)));

        menuPayment.setOnClickListener(v -> startActivity(new Intent(this, PaymentActivity.class)));

        menuRefer.setOnClickListener(v -> startActivity(new Intent(this, ReferFriendActivity.class)));

        menuPromotions.setOnClickListener(v -> startActivity(new Intent(this, PromotionsActivity.class)));

        menuOrderHistory.setOnClickListener(v -> startActivity(new Intent(this, OrderHistoryActivity.class)));

        menuSettings.setOnClickListener(v -> startActivity(new Intent(this, SettingActivity.class)));

        menuLogout.setOnClickListener(v -> confirmLogout());

        menuSwitchToOwner.setOnClickListener(v -> switchToOwner());
    }

    private void loadCurrentUserData() {
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            // No user logged in, redirect to login
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        String uid = currentUser.getUid();

        // Get user data from Firestore
        db.collection("users").document(uid).get()
                .addOnSuccessListener(this::displayUserData)
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error loading user data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    // Use basic Firebase Auth data as fallback
                    displayFallbackUserData(currentUser);
                });
    }

    @SuppressLint("SetTextI18n")
    private void displayUserData(DocumentSnapshot document) {
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (document.exists()) {
            // Get data from Firestore document
            String name = document.getString("name");
            String phone = document.getString("phone");
            String email = document.getString("email");

            // Set name and avatar
            if (name != null && !name.isEmpty()) {
                tvName.setText(name);
                tvProfileAvatar.setText(getUserInitials(name));
            } else if (currentUser != null && currentUser.getDisplayName() != null) {
                tvName.setText(currentUser.getDisplayName());
                tvProfileAvatar.setText(getUserInitials(currentUser.getDisplayName()));
            } else {
                // Extract name from email if no name available
                String emailName = extractNameFromEmail(email != null ? email : currentUser.getEmail());
                tvName.setText(emailName);
                tvProfileAvatar.setText(getUserInitials(emailName));
            }

            // Set email
            if (email != null && !email.isEmpty()) {
                tvEmail.setText(email);
            } else if (currentUser != null && currentUser.getEmail() != null) {
                tvEmail.setText(currentUser.getEmail());
            }

            // Set phone
            if (phone != null && !phone.isEmpty()) {
                tvPhone.setText(formatPhoneNumber(phone));
            } else {
                tvPhone.setText("Phone not provided");
            }

            // Set subtitle based on email domain or name
            String subtitle = generateSubtitle(email != null ? email : currentUser.getEmail());
            tvSubtitle.setText(subtitle);

        } else {
            // Document doesn't exist, use Firebase Auth data
            displayFallbackUserData(currentUser);
        }

        // Set default wallet and orders (you can load these from database later)
        tvWalletAmount.setText("$0.00");
        tvOrdersCount.setText("0");

        // TODO: Load actual wallet balance and order count from database
        loadUserStats(currentUser.getUid());
    }

    @SuppressLint("SetTextI18n")
    private void displayFallbackUserData(FirebaseUser user) {
        if (user != null) {
            String displayName = user.getDisplayName();
            String email = user.getEmail();

            if (displayName != null && !displayName.isEmpty()) {
                tvName.setText(displayName);
                tvProfileAvatar.setText(getUserInitials(displayName));
            } else {
                // Extract name from email
                String emailName = extractNameFromEmail(email);
                tvName.setText(emailName);
                tvProfileAvatar.setText(getUserInitials(emailName));
            }

            tvEmail.setText(email != null ? email : "Email not available");
            tvPhone.setText("Phone not provided");

            String subtitle = generateSubtitle(email);
            tvSubtitle.setText(subtitle);
        }
    }

    private String extractNameFromEmail(String email) {
        if (email == null || email.isEmpty()) {
            return "User";
        }

        // Extract the part before @ and clean it up
        String localPart = email.split("@")[0];

        // Replace common separators with spaces and capitalize
        String cleanName = localPart.replaceAll("[._-]", " ");

        // Capitalize each word
        String[] words = cleanName.split(" ");
        StringBuilder result = new StringBuilder();

        for (String word : words) {
            if (word.length() > 0) {
                result.append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1).toLowerCase())
                        .append(" ");
            }
        }

        return result.toString().trim();
    }

    private String generateSubtitle(String email) {
        if (email == null || email.isEmpty()) {
            return "Food Enthusiast";
        }

        // Extract username for a personalized subtitle
        String username = email.split("@")[0];

        // Create different subtitles based on username patterns
        if (username.toLowerCase().contains("admin")) {
            return "Admin User";
        } else if (username.toLowerCase().contains("owner")) {
            return "Business Owner";
        } else if (username.toLowerCase().contains("chef")) {
            return "Culinary Expert";
        } else {
            // Create a fun subtitle from the username
            return username.replaceAll("[._-]", " ") + " the Foodie";
        }
    }

    private String formatPhoneNumber(String phone) {
        // Remove all non-digits
        String digitsOnly = phone.replaceAll("[^\\d]", "");

        if (digitsOnly.length() == 10) {
            // Format as (XXX) XXX-XXXX
            return String.format("(%s) %s-%s",
                    digitsOnly.substring(0, 3),
                    digitsOnly.substring(3, 6),
                    digitsOnly.substring(6, 10));
        } else if (digitsOnly.length() == 11 && digitsOnly.startsWith("1")) {
            // Format as +1 (XXX) XXX-XXXX
            return String.format("+1 (%s) %s-%s",
                    digitsOnly.substring(1, 4),
                    digitsOnly.substring(4, 7),
                    digitsOnly.substring(7, 11));
        }

        return phone; // Return as-is if format is unexpected
    }

    private void loadUserStats(String uid) {
        // TODO: Implement loading user wallet balance and order count from database
        // For now, using default values

        // Example implementation:
        /*
        db.collection("users").document(uid).collection("orders")
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                tvOrdersCount.setText(String.valueOf(queryDocumentSnapshots.size()));
            });

        db.collection("users").document(uid)
            .get()
            .addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists() && documentSnapshot.contains("walletBalance")) {
                    Double balance = documentSnapshot.getDouble("walletBalance");
                    tvWalletAmount.setText(String.format("$%.2f", balance != null ? balance : 0.0));
                }
            });
        */
    }

    private void switchToOwner() {
        SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.putString(getString(R.string.activerole), getString(R.string.owner));
        editor.apply();

        Intent intent = new Intent(ProfileActivity.this, OwnerMainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private String getUserInitials(String fullName) {
        if (fullName == null || fullName.isEmpty()) {
            return "U";
        }

        String[] names = fullName.trim().split("\\s+");
        if (names.length >= 2) {
            return (names[0].charAt(0) + "" + names[1].charAt(0)).toUpperCase();
        } else {
            return names[0].substring(0, Math.min(2, names[0].length())).toUpperCase();
        }
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.log_out1)
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Log Out", (dialog, which) -> performLogout())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void performLogout() {
        // Firebase sign out
        FirebaseAuth.getInstance().signOut();

        // Google Sign-Out (optional, only if Google Sign-In is used)
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();

        GoogleSignIn.getClient(this, gso).signOut();

        // Clear shared preferences
        SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.clear();
        editor.apply();

        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();

        // Go to Login screen and clear back stack
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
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

}