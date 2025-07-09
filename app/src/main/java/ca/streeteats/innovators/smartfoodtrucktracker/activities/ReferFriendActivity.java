package ca.streeteats.innovators.smartfoodtrucktracker.activities;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import ca.streeteats.innovators.smartfoodtrucktracker.R;

public class ReferFriendActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private TextView tvReferralCode;
    private LinearLayout btnCopyCode;
    private LinearLayout btnShareMessenger, btnShareWhatsApp, btnShareGmail, btnShareSkype;
    private TextView tvFriendsInvited, tvBusinessesInvited;

    private String referralCode = "HFDKJF FDKJ 4345"; // Example referral code

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_refer_friend);

        initializeViews();
        setupClickListeners();
        loadReferralData();
    }

    private void initializeViews() {
        btnBack = findViewById(R.id.btn_back);
        tvReferralCode = findViewById(R.id.tv_referral_code);
        btnCopyCode = findViewById(R.id.btn_copy_code);

        btnShareMessenger = findViewById(R.id.btn_share_messenger);
        btnShareWhatsApp = findViewById(R.id.btn_share_whatsapp);
        btnShareGmail = findViewById(R.id.btn_share_gmail);
        btnShareSkype = findViewById(R.id.btn_share_skype);

        tvFriendsInvited = findViewById(R.id.tv_friends_invited);
        tvBusinessesInvited = findViewById(R.id.tv_businesses_invited);
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnCopyCode.setOnClickListener(v -> copyReferralCode());

        btnShareMessenger.setOnClickListener(v -> shareViaApp("com.facebook.orca", "Messenger"));
        btnShareWhatsApp.setOnClickListener(v -> shareViaApp("com.whatsapp", "WhatsApp"));
        btnShareGmail.setOnClickListener(v -> shareViaEmail());
        btnShareSkype.setOnClickListener(v -> shareViaApp("com.skype.raider", "Skype"));
    }

    private void loadReferralData() {
        tvReferralCode.setText(referralCode);
        tvFriendsInvited.setText("43");
        tvBusinessesInvited.setText("12");
    }

    private void copyReferralCode() {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Referral Code", referralCode);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Referral code copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareViaApp(String packageName, String appName) {
        String shareText = "Join me on SmartFoodTruckTracker and get $10 off! Use my referral code: " + referralCode;

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
        shareIntent.setPackage(packageName);

        try {
            startActivity(shareIntent);
        } catch (Exception e) {
            // If app not installed, use generic share
            Intent genericIntent = new Intent(Intent.ACTION_SEND);
            genericIntent.setType("text/plain");
            genericIntent.putExtra(Intent.EXTRA_TEXT, shareText);
            startActivity(Intent.createChooser(genericIntent, "Share via " + appName));
        }
    }

    private void shareViaEmail() {
        String subject = "Join SmartFoodTruckTracker - Get $10 Off!";
        String body = "Hey! I've been using SmartFoodTruckTracker to find amazing food trucks near me. " +
                "Join me and get $10 off your first order!\n\n" +
                "Use my referral code: " + referralCode + "\n\n" +
                "Download the app and start discovering great food!";

        Intent emailIntent = new Intent(Intent.ACTION_SEND);
        emailIntent.setType("message/rfc822");
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
        emailIntent.putExtra(Intent.EXTRA_TEXT, body);

        try {
            startActivity(Intent.createChooser(emailIntent, "Send Email"));
        } catch (Exception e) {
            Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show();
        }
    }
}