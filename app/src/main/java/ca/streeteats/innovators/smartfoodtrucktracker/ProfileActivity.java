package ca.streeteats.innovators.smartfoodtrucktracker;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    // UI Components
    private ImageButton btnBack;
    private ImageButton btnEdit;
    private TextView tvProfileAvatar;
    private TextView tvName;
    private TextView tvSubtitle;
    private TextView tvPhone;
    private TextView tvEmail;
    private TextView tvWalletAmount;
    private TextView tvOrdersCount;

    // Menu items
    private LinearLayout menuFavorites;
    private LinearLayout menuPayment;
    private LinearLayout menuRefer;
    private LinearLayout menuPromotions;
    private LinearLayout menuSettings;
    private LinearLayout menuLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        initializeViews();
        setupClickListeners();
        loadUserData();
    }

    private void initializeViews() {
        // Header buttons
        btnBack = findViewById(R.id.btn_back);
        btnEdit = findViewById(R.id.btn_edit);

        // Profile info
        tvProfileAvatar = findViewById(R.id.tv_profile_avatar);
        tvName = findViewById(R.id.tv_name);
        tvSubtitle = findViewById(R.id.tv_subtitle);
        tvPhone = findViewById(R.id.tv_phone);
        tvEmail = findViewById(R.id.tv_email);
        tvWalletAmount = findViewById(R.id.tv_wallet_amount);
        tvOrdersCount = findViewById(R.id.tv_orders_count);

        // Menu items
        menuFavorites = findViewById(R.id.menu_favorites);
        menuPayment = findViewById(R.id.menu_payment);
        menuRefer = findViewById(R.id.menu_refer);
        menuPromotions = findViewById(R.id.menu_promotions);
        menuSettings = findViewById(R.id.menu_settings);
        menuLogout = findViewById(R.id.menu_logout);
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Navigate back to MainPage
                Intent intent = new Intent(ProfileActivity.this, MainPage.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            }
        });

        btnEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showToast("Edit Profile");
                // Navigate to edit profile activity
                // Intent intent = new Intent(ProfileActivity.this, EditProfileActivity.class);
                // startActivity(intent);
            }
        });

        menuFavorites.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showToast("Your Favorites");
                // Intent intent = new Intent(ProfileActivity.this, FavoritesActivity.class);
                // startActivity(intent);
            }
        });

        menuPayment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showToast("Payment Methods");
                // Intent intent = new Intent(ProfileActivity.this, PaymentActivity.class);
                // startActivity(intent);
            }
        });

        menuRefer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showToast("Tell Your Friend");
                // Intent intent = new Intent(ProfileActivity.this, ReferralActivity.class);
                // startActivity(intent);
            }
        });

        menuPromotions.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showToast("Promotions");
                // Intent intent = new Intent(ProfileActivity.this, PromotionsActivity.class);
                // startActivity(intent);
            }
        });

        menuSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showToast("Settings");
                // Intent intent = new Intent(ProfileActivity.this, SettingsActivity.class);
                // startActivity(intent);
            }
        });

        menuLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLogoutDialog();
            }
        });
    }

    private void loadUserData() {
        // In a real app, you would load this data from your database/API
        // For now, we'll use the sample data
        tvProfileAvatar.setText(getUserInitials("Emma Phillips"));
        tvName.setText("Emma Phillips");
        tvSubtitle.setText("Food Enthusiast");
        tvPhone.setText("(581) 307-6902");
        tvEmail.setText("emma.phillips@gmail.com");
        tvWalletAmount.setText("$140.00");
        tvOrdersCount.setText("12");
    }

    private String getUserInitials(String fullName) {
        String[] names = fullName.split(" ");
        if (names.length >= 2) {
            return (names[0].charAt(0) + "" + names[1].charAt(0)).toUpperCase();
        } else {
            return names[0].substring(0, Math.min(2, names[0].length())).toUpperCase();
        }
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Log Out")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Log Out", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        logout();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void logout() {
        // Clear user session/preferences
        // For example:
        // SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(this);
        // SharedPreferences.Editor editor = preferences.edit();
        // editor.clear();
        // editor.apply();

        showToast("Logged out successfully");

        // Navigate to login screen
        // Intent intent = new Intent(this, LoginActivity.class);
        // intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        // startActivity(intent);
        // finish();
    }

    // Data class equivalent for user profile (optional - for better data management)
    public static class UserProfile {
        private String name;
        private String subtitle;
        private String phone;
        private String email;
        private String walletAmount;
        private int ordersCount;

        public UserProfile(String name, String subtitle, String phone, String email, String walletAmount, int ordersCount) {
            this.name = name;
            this.subtitle = subtitle;
            this.phone = phone;
            this.email = email;
            this.walletAmount = walletAmount;
            this.ordersCount = ordersCount;
        }

        // Getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getSubtitle() { return subtitle; }
        public void setSubtitle(String subtitle) { this.subtitle = subtitle; }

        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getWalletAmount() { return walletAmount; }
        public void setWalletAmount(String walletAmount) { this.walletAmount = walletAmount; }

        public int getOrdersCount() { return ordersCount; }
        public void setOrdersCount(int ordersCount) { this.ordersCount = ordersCount; }
    }
}