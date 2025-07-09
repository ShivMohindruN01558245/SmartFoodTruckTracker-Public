package ca.streeteats.innovators.smartfoodtrucktracker.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;
import ca.streeteats.innovators.smartfoodtrucktracker.R;


import androidx.appcompat.app.AppCompatActivity;

public class PaymentActivity extends AppCompatActivity {

    private EditText nameEditText, cardNumberEditText, expiryEditText, cvvEditText;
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
}
