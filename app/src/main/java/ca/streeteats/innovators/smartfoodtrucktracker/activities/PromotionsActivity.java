package ca.streeteats.innovators.smartfoodtrucktracker.activities;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import ca.streeteats.innovators.smartfoodtrucktracker.R;
import ca.streeteats.innovators.smartfoodtrucktracker.fragments.common.ProfileActivity;
import ca.streeteats.innovators.smartfoodtrucktracker.fragments.common.SettingActivity;

public class PromotionsActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private LinearLayout promoCard1, promoCard2, promoCard3;
    private TextView tvPromoTitle1, tvPromoDesc1, tvPromoCode1;
    private TextView tvPromoTitle2, tvPromoDesc2, tvPromoCode2;
    private TextView tvPromoTitle3, tvPromoDesc3, tvPromoCode3;
    private static final String PREFS_NAME = "AppSettingsPrefs";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_promotions);

        initializeViews();
        setupClickListeners();
        loadPromotions();
    }

    private void initializeViews() {
        btnBack = findViewById(R.id.btn_back);

        promoCard1 = findViewById(R.id.promo_card_1);
        promoCard2 = findViewById(R.id.promo_card_2);
        promoCard3 = findViewById(R.id.promo_card_3);

        tvPromoTitle1 = findViewById(R.id.tv_promo_title_1);
        tvPromoDesc1 = findViewById(R.id.tv_promo_desc_1);
        tvPromoCode1 = findViewById(R.id.tv_promo_code_1);

        tvPromoTitle2 = findViewById(R.id.tv_promo_title_2);
        tvPromoDesc2 = findViewById(R.id.tv_promo_desc_2);
        tvPromoCode2 = findViewById(R.id.tv_promo_code_2);

        tvPromoTitle3 = findViewById(R.id.tv_promo_title_3);
        tvPromoDesc3 = findViewById(R.id.tv_promo_desc_3);
        tvPromoCode3 = findViewById(R.id.tv_promo_code_3);
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());

        promoCard1.setOnClickListener(v -> {
            Toast.makeText(this, "Promo code copied: SAVE20", Toast.LENGTH_SHORT).show();
        });

        promoCard2.setOnClickListener(v -> {
            Toast.makeText(this, "Promo code copied: FOODIE15", Toast.LENGTH_SHORT).show();
        });

        promoCard3.setOnClickListener(v -> {
            Toast.makeText(this, "Promo code copied: WELCOME10", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadPromotions() {
        // Load first promotion
        tvPromoTitle1.setText("Save 20% on Your Next Order");
        tvPromoDesc1.setText("Get 20% off your next food truck order. Valid until end of month.");
        tvPromoCode1.setText("SAVE20");

        // Load second promotion
        tvPromoTitle2.setText("Foodie Special");
        tvPromoDesc2.setText("15% discount for food enthusiasts. Try something new today!");
        tvPromoCode2.setText("FOODIE15");

        // Load third promotion
        tvPromoTitle3.setText("Welcome Bonus");
        tvPromoDesc3.setText("New customer? Get 10% off your first three orders!");
        tvPromoCode3.setText("WELCOME10");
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

        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}