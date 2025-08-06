package ca.streeteats.innovators.smartfoodtrucktracker.fragments.common;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;


import ca.streeteats.innovators.smartfoodtrucktracker.R;
import ca.streeteats.innovators.smartfoodtrucktracker.activities.LoginActivity;
import ca.streeteats.innovators.smartfoodtrucktracker.activities.OrderHistoryActivity;

public class SettingActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "AppSettingsPrefs";
    private static final String PREF_LOCK_PORTRAIT = "LockPortrait";
    private static final String PREF_NOTIFICATIONS_ENABLED = "NotificationsEnabled";
    private static final String PREF_SELECTED_THEME = "SelectedTheme";
    private static final String PREF_FONT_SIZE = "FontSize";

    private final String[] themes = {"Light", "Dark", "System Default"};
    private final String[] fontSizes = {"Small", "Medium", "Large"};

    private ImageButton btnBack;
    private Switch switchLockPortrait;
    private Switch switchNotifications;
    private LinearLayout themeSelector;
    private LinearLayout fontSizeSelector;

    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        applySavedTheme();
        applyFontSize(sharedPreferences.getInt(PREF_FONT_SIZE, 1));

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting);

        if (sharedPreferences.getBoolean(PREF_LOCK_PORTRAIT, false)) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        }

        initViews();
        setupListeners();
    }

    private void applySavedTheme() {
        int themeMode = sharedPreferences.getInt(PREF_SELECTED_THEME, 2);
        switch (themeMode) {
            case 0:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                break;
            case 1:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                break;
            default:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        }
    }

    private void applyFontSize(int fontSizeIndex) {
        float scale;
        switch (fontSizeIndex) {
            case 0: scale = 0.85f; break;
            case 2: scale = 1.15f; break;
            default: scale = 1.0f;
        }

        getResources().getConfiguration().fontScale = scale;
        getResources().updateConfiguration(
                getResources().getConfiguration(),
                getResources().getDisplayMetrics()
        );
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_back);
        switchLockPortrait = findViewById(R.id.switchLockPortrait);
        switchNotifications = findViewById(R.id.switchNotifications);
        themeSelector = findViewById(R.id.themeSelector);
        fontSizeSelector = findViewById(R.id.fontSizeSelector);

        switchLockPortrait.setChecked(sharedPreferences.getBoolean(PREF_LOCK_PORTRAIT, false));
        switchNotifications.setChecked(sharedPreferences.getBoolean(PREF_NOTIFICATIONS_ENABLED, true));
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        switchLockPortrait.setOnCheckedChangeListener((buttonView, isChecked) -> {
            sharedPreferences.edit().putBoolean(PREF_LOCK_PORTRAIT, isChecked).apply();
            setRequestedOrientation(isChecked
                    ? ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    : ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        });

        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            sharedPreferences.edit().putBoolean(PREF_NOTIFICATIONS_ENABLED, isChecked).apply();
            requestNotificationPermissionIfNeeded(isChecked);
        });

        themeSelector.setOnClickListener(v -> showThemeDialog());
        fontSizeSelector.setOnClickListener(v -> showFontSizeDialog());
    }

    private void requestNotificationPermissionIfNeeded(boolean isChecked) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && isChecked) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        101
                );
            }
        }
    }

    private void showThemeDialog() {
        int selected = sharedPreferences.getInt(PREF_SELECTED_THEME, 2);
        new AlertDialog.Builder(this)
                .setTitle("Choose Theme")
                .setSingleChoiceItems(themes, selected, (dialog, which) -> {
                    sharedPreferences.edit().putInt(PREF_SELECTED_THEME, which).apply();
                    Toast.makeText(this, "Theme set to: " + themes[which], Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    recreate();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showFontSizeDialog() {
        int selected = sharedPreferences.getInt(PREF_FONT_SIZE, 1);
        new AlertDialog.Builder(this)
                .setTitle("Choose Font Size")
                .setSingleChoiceItems(fontSizes, selected, (dialog, which) -> {
                    sharedPreferences.edit().putInt(PREF_FONT_SIZE, which).apply();
                    Toast.makeText(this, getString(R.string.font_size_set_to) + fontSizes[which], Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    recreate();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main, menu);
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

        } else {
            return super.onOptionsItemSelected(item);
        }
    }

    private boolean isCurrentActivity(String activityName) {
        return getClass().getSimpleName().equals(activityName);
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Log Out")
                .setMessage(R.string.are_you_sure_you_want_to_log_out)
                .setPositiveButton("Log Out", (dialog, which) -> performLogout())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void performLogout() {
        sharedPreferences.edit().clear().apply();
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
