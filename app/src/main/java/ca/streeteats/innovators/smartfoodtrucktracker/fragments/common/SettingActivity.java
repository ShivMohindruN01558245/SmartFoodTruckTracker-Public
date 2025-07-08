package ca.streeteats.innovators.smartfoodtrucktracker.fragments.common;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.View;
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

public class SettingActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private Switch switchLockPortrait;
    private Switch switchNotifications;
    private LinearLayout themeSelector, fontSizeSelector;

    private static final String PREFS_NAME = "AppSettingsPrefs";
    private static final String PREF_LOCK_PORTRAIT = "LockPortrait";
    private static final String PREF_NOTIFICATIONS_ENABLED = "NotificationsEnabled";
    private static final String PREF_SELECTED_THEME = "SelectedTheme";
    private static final String PREF_FONT_SIZE = "FontSize";

    private final String[] themes = {"Light", "Dark", "System Default"};
    private final String[] fontSizes = {"Small", "Medium", "Large"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        // Apply Theme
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
                break;
        }

        // Apply Font Size
        int fontSize = sharedPreferences.getInt(PREF_FONT_SIZE, 1);
        applyFontSize(fontSize);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting);

        boolean isPortraitLocked = sharedPreferences.getBoolean(PREF_LOCK_PORTRAIT, false);
        boolean isNotificationsEnabled = sharedPreferences.getBoolean(PREF_NOTIFICATIONS_ENABLED, true);

        if (isPortraitLocked) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        }

        btnBack = findViewById(R.id.btn_back);
        switchLockPortrait = findViewById(R.id.switchLockPortrait);
        switchNotifications = findViewById(R.id.switchNotifications);
        themeSelector = findViewById(R.id.themeSelector);
        fontSizeSelector = findViewById(R.id.fontSizeSelector);

        switchLockPortrait.setChecked(isPortraitLocked);
        switchNotifications.setChecked(isNotificationsEnabled);

        btnBack.setOnClickListener(v -> finish());

        switchLockPortrait.setOnCheckedChangeListener((buttonView, isChecked) -> {
            sharedPreferences.edit().putBoolean(PREF_LOCK_PORTRAIT, isChecked).apply();
            if (isChecked) {
                setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
            } else {
                setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
            }
        });

        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            sharedPreferences.edit().putBoolean(PREF_NOTIFICATIONS_ENABLED, isChecked).apply();

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && isChecked) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(this,
                            new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
                }
            }
        });

        themeSelector.setOnClickListener(v -> {
            int selected = sharedPreferences.getInt(PREF_SELECTED_THEME, 2);
            new AlertDialog.Builder(this)
                    .setTitle("Choose Theme")
                    .setSingleChoiceItems(themes, selected, (dialog, which) -> {
                        sharedPreferences.edit().putInt(PREF_SELECTED_THEME, which).apply();
                        Toast.makeText(this, "Theme set to: " + themes[which], Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        recreate(); // reload to apply theme
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        fontSizeSelector.setOnClickListener(v -> {
            int selected = sharedPreferences.getInt(PREF_FONT_SIZE, 1);
            new AlertDialog.Builder(this)
                    .setTitle("Choose Font Size")
                    .setSingleChoiceItems(fontSizes, selected, (dialog, which) -> {
                        sharedPreferences.edit().putInt(PREF_FONT_SIZE, which).apply();
                        Toast.makeText(this, "Font size set to: " + fontSizes[which], Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        recreate(); // reload to apply font
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void applyFontSize(int fontSizeIndex) {
        float scale;
        switch (fontSizeIndex) {
            case 0: scale = 0.85f; break; // Small
            case 1: scale = 1.0f; break;  // Medium (default)
            case 2: scale = 1.15f; break; // Large
            default: scale = 1.0f;
        }

        getResources().getConfiguration().fontScale = scale;
        getResources().updateConfiguration(getResources().getConfiguration(), getResources().getDisplayMetrics());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.main, menu);
        return true;
    }
}
