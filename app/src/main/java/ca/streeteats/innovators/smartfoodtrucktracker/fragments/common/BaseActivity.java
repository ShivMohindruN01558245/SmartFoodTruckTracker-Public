package ca.streeteats.innovators.smartfoodtrucktracker.fragments.common;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class BaseActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "AppSettingsPrefs";
    private static final String PREF_FONT_SIZE = "FontSize";

    @Override
    protected void attachBaseContext(Context newBase) {
        SharedPreferences prefs = newBase.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        int fontSizeIndex = prefs.getInt(PREF_FONT_SIZE, 1); // 0 = Small, 1 = Medium, 2 = Large

        float scale;
        switch (fontSizeIndex) {
            case 0: scale = 0.85f; break;
            case 1: scale = 1.0f;  break;
            case 2: scale = 1.15f; break;
            default: scale = 1.0f;
        }

        Configuration config = new Configuration(newBase.getResources().getConfiguration());
        config.fontScale = scale;

        Context context = newBase.createConfigurationContext(config);
        super.attachBaseContext(context);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }
}
