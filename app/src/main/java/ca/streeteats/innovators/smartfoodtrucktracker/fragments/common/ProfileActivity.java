package ca.streeteats.innovators.smartfoodtrucktracker.fragments.common;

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

import ca.streeteats.innovators.smartfoodtrucktracker.R;
import ca.streeteats.innovators.smartfoodtrucktracker.activities.LoginActivity;
import ca.streeteats.innovators.smartfoodtrucktracker.activities.OrderHistoryActivity;
import ca.streeteats.innovators.smartfoodtrucktracker.activities.PromotionsActivity;
import ca.streeteats.innovators.smartfoodtrucktracker.activities.ReferFriendActivity;
import ca.streeteats.innovators.smartfoodtrucktracker.fragments.common.SettingActivity;

public class ProfileActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private TextView tvProfileAvatar, tvName, tvSubtitle, tvPhone, tvEmail, tvWalletAmount, tvOrdersCount;
    private LinearLayout menuFavorites, menuPayment, menuRefer, menuPromotions, menuOrderHistory, menuSettings, menuLogout;

    private static final String PREFS_NAME = "AppSettingsPrefs";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        initializeViews();
        setupClickListeners();
        loadUserData();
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

        menuFavorites = findViewById(R.id.menu_favorites);
        menuPayment = findViewById(R.id.menu_payment);
        menuRefer = findViewById(R.id.menu_refer);
        menuPromotions = findViewById(R.id.menu_promotions);
        menuOrderHistory = findViewById(R.id.menu_order_history);
        menuSettings = findViewById(R.id.menu_settings);
        menuLogout = findViewById(R.id.menu_logout);
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());

        menuFavorites.setOnClickListener(v -> Toast.makeText(this, "Your Favorites", Toast.LENGTH_SHORT).show());
        menuPayment.setOnClickListener(v -> Toast.makeText(this, "Payment Methods", Toast.LENGTH_SHORT).show());
        menuRefer.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, ReferFriendActivity.class);
            startActivity(intent);
        });
        menuPromotions.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, PromotionsActivity.class);
            startActivity(intent);
        });
        menuOrderHistory.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, OrderHistoryActivity.class);
            startActivity(intent);
        });
        menuSettings.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, SettingActivity.class);
            startActivity(intent);
        });
        menuLogout.setOnClickListener(v -> confirmLogout());
    }

    private void loadUserData() {
        String userName = "Emma Phillips"; // example
        tvProfileAvatar.setText(getUserInitials(userName));
        tvName.setText(userName);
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
        SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
        editor.clear();
        editor.apply();

        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    // Inflate menu to add top menu bar options
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.main, menu);
        return true;
    }

    // Handle top menu bar item clicks
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_logout) {
            confirmLogout();
            return true;
        } else if (id == R.id.user_profile) {
            // Already in Profile, maybe just refresh or toast
            Toast.makeText(this, "You are already on Profile", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_settings) {
            Intent intent = new Intent(this, SettingActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_about) {
            Toast.makeText(this, "About selected", Toast.LENGTH_SHORT).show();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}