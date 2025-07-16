package ca.streeteats.innovators.smartfoodtrucktracker.activities;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;
import ca.streeteats.innovators.smartfoodtrucktracker.R;
import ca.streeteats.innovators.smartfoodtrucktracker.fragments.common.ProfileActivity;
import ca.streeteats.innovators.smartfoodtrucktracker.fragments.common.SettingActivity;


import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class PaymentActivity extends AppCompatActivity {

    private EditText nameEditText, cardNumberEditText, expiryEditText, cvvEditText;
    private static final String PREFS_NAME = "AppSettingsPrefs";
    private CheckBox saveCardCheckBox;
    private Button doneButton;
    private ImageButton backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        // Initialize Views
        backButton = findViewById(R.id.btn_back_payment);
        nameEditText = findViewById(R.id.nameEditText);
        cardNumberEditText = findViewById(R.id.cardNumberEditText);
        expiryEditText = findViewById(R.id.expiryEditText);
        cvvEditText = findViewById(R.id.cvvEditText);
        saveCardCheckBox = findViewById(R.id.saveCardCheckBox);
        doneButton = findViewById(R.id.doneButton);

        // Handle back navigation
        backButton.setOnClickListener(v -> finish());

        // Handle done button click
        doneButton.setOnClickListener(v -> {
            String name = nameEditText.getText().toString().trim();
            String cardNumber = cardNumberEditText.getText().toString().trim();
            String expiry = expiryEditText.getText().toString().trim();
            String cvv = cvvEditText.getText().toString().trim();

            if (name.isEmpty() || cardNumber.isEmpty() || expiry.isEmpty() || cvv.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            } else {
                // Here you could process payment or save details
                Toast.makeText(this, "Payment Info Submitted", Toast.LENGTH_SHORT).show();
                finish(); // Optionally close activity
            }
        });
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
