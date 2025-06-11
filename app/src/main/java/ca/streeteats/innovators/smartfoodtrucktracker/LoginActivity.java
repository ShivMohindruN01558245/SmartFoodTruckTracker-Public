/*
Full Name: Renz Jubran Abdul Baki, Shiv Mohindru, Arya Ketankumar Patel, Newkarin Rai
Student ID: N01556548, N01558245, N01540737, N01558307
Section Number: Group 3
*/

package ca.streeteats.innovators.smartfoodtrucktracker;

import android.content.Intent;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText emailInput, passwordInput;
    private Button loginButton, googleSignInButton;
    private CheckBox rememberCheckbox;
    private ImageView showPasswordIcon;
    private TextView signupLink;
    private boolean passwordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Bind UI components
        emailInput = findViewById(R.id.input_email);
        passwordInput = findViewById(R.id.input_password);
        loginButton = findViewById(R.id.button_login);
        googleSignInButton = findViewById(R.id.button_google);
        rememberCheckbox = findViewById(R.id.checkbox_remember);
        showPasswordIcon = findViewById(R.id.show_password);
        signupLink = findViewById(R.id.signup_link);

        // Button: Login – direct navigation for demo
        loginButton.setOnClickListener(v -> {
            Toast.makeText(this, "Login Successful (Demo)", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(LoginActivity.this, MainPage.class));
            finish();
        });

        // Button: Google Sign-In (demo only)
        googleSignInButton.setOnClickListener(v ->
                Toast.makeText(this, "Google Sign-In Clicked (Demo)", Toast.LENGTH_SHORT).show()
        );

        // Toggle: Password visibility
        showPasswordIcon.setOnClickListener(v -> {
            if (passwordVisible) {
                passwordInput.setTransformationMethod(PasswordTransformationMethod.getInstance());
                showPasswordIcon.setImageResource(R.drawable.ic_visibility);
            } else {
                passwordInput.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                showPasswordIcon.setImageResource(R.drawable.ic_visibility_off);
            }
            passwordVisible = !passwordVisible;
            passwordInput.setSelection(passwordInput.getText().length());
        });

        // Link: Sign Up (demo only)
        signupLink.setOnClickListener(v ->
                Toast.makeText(this, "Sign Up Clicked (Demo)", Toast.LENGTH_SHORT).show()
        );
    }
}
