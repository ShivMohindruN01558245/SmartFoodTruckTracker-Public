/* Full Name: Renz Jubran Abdul Baki, Shiv Mohindru, Arya Ketankumar Patel, Newkarin Rai
   Student ID: n01556548, n01558245, n01540737, n01558307. Section Number: Group 3 */

package ca.streeteats.innovators.smartfoodtrucktracker.fragments.common;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import ca.streeteats.innovators.smartfoodtrucktracker.R;
import ca.streeteats.innovators.smartfoodtrucktracker.activities.CustomerMainActivity;
import ca.streeteats.innovators.smartfoodtrucktracker.fragments.owner.OrderHistoryActivity;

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
    private LinearLayout menuOrderHistory;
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
        menuOrderHistory = findViewById(R.id.menu_order_history);
        menuSettings = findViewById(R.id.menu_settings);
        menuLogout = findViewById(R.id.menu_logout);
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProfileActivity.this, CustomerMainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            }
        });

        btnEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showToast("Edit Profile");
            }
        });

        menuFavorites.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showToast("Your Favorites");
            }
        });

        menuPayment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showToast("Payment Methods");
            }
        });

        menuRefer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showToast("Tell Your Friend");
            }
        });

        menuPromotions.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showToast("Promotions");
            }
        });

        menuOrderHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProfileActivity.this, OrderHistoryActivity.class);
                startActivity(intent);
            }
        });

        menuSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProfileActivity.this, SettingActivity.class);
                startActivity(intent);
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
        showToast("Logged out successfully");
        // Navigate to LoginActivity if needed
        // Intent intent = new Intent(this, LoginActivity.class);
        // intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        // startActivity(intent);
        // finish();
    }

    // Optional UserProfile class
    public static class UserProfile {
        private String name, subtitle, phone, email, walletAmount;
        private int ordersCount;

        public UserProfile(String name, String subtitle, String phone, String email, String walletAmount, int ordersCount) {
            this.name = name;
            this.subtitle = subtitle;
            this.phone = phone;
            this.email = email;
            this.walletAmount = walletAmount;
            this.ordersCount = ordersCount;
        }

        public String getName() { return name; }
        public String getSubtitle() { return subtitle; }
        public String getPhone() { return phone; }
        public String getEmail() { return email; }
        public String getWalletAmount() { return walletAmount; }
        public int getOrdersCount() { return ordersCount; }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.main, menu);
        return true;
    }
}