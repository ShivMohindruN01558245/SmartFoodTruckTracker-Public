/* Full Name: Renz Jubran Abdul Baki, Shiv Mohindru, Arya Ketankumar Patel, Newkarin Rai
   Student ID: n01556548, n01558245, n01540737, n01558307. Section Number: Group 3 */

package ca.streeteats.innovators.smartfoodtrucktracker.fragments.common;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.Switch;

import androidx.appcompat.app.AppCompatActivity;

import ca.streeteats.innovators.smartfoodtrucktracker.R;

public class SettingActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private Switch switchLockPortrait;

    private static final String PREFS_NAME = "AppSettingsPrefs";
    private static final String PREF_LOCK_PORTRAIT = "LockPortrait";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Load saved preference
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        boolean isPortraitLocked = sharedPreferences.getBoolean(PREF_LOCK_PORTRAIT, false);

        // Lock orientation if preference is true
        if (isPortraitLocked) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        }

        setContentView(R.layout.activity_setting);

        btnBack = findViewById(R.id.btn_back);
        switchLockPortrait = findViewById(R.id.switchLockPortrait);

        // Set switch state based on saved preference
        switchLockPortrait.setChecked(isPortraitLocked);

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Go back to the profile screen
            }
        });

        switchLockPortrait.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean(PREF_LOCK_PORTRAIT, isChecked);
            editor.apply();

            if (isChecked) {
                setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
            } else {
                setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.main, menu);
        return true;
    }
}
