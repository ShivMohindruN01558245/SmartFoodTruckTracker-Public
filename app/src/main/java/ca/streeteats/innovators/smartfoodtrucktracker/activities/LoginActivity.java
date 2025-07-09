package ca.streeteats.innovators.smartfoodtrucktracker.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Patterns;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.*;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.*;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

import ca.streeteats.innovators.smartfoodtrucktracker.R;

public class LoginActivity extends AppCompatActivity {

    private static final int RC_SIGN_IN = 9001;

    private EditText emailInput, passwordInput;
    private Button loginButton, googleSignInButton;
    private CheckBox rememberCheckbox;
    private ImageView showPasswordIcon;
    private TextView signupLink;
    private boolean passwordVisible = false;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private GoogleSignInClient mGoogleSignInClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        emailInput = findViewById(R.id.input_email);
        passwordInput = findViewById(R.id.input_password);
        loginButton = findViewById(R.id.button_login);
        googleSignInButton = findViewById(R.id.button_google);
        rememberCheckbox = findViewById(R.id.checkbox_remember);
        showPasswordIcon = findViewById(R.id.show_password);
        signupLink = findViewById(R.id.signup_link);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();

        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        SharedPreferences prefs = getSharedPreferences("loginPrefs", MODE_PRIVATE);
        String savedEmail = prefs.getString("email", "");
        String savedPassword = prefs.getString("password", "");
        if (!savedEmail.isEmpty()) {
            emailInput.setText(savedEmail);
            passwordInput.setText(savedPassword);
            rememberCheckbox.setChecked(true);
        }

        loginButton.setOnClickListener(v -> {
            String email = emailInput.getText().toString().trim();
            String password = passwordInput.getText().toString().trim();

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                emailInput.setError("Invalid email format");
                return;
            }
            if (password.length() < 6) {
                passwordInput.setError("Password must be at least 6 characters");
                return;
            }

            mAuth.signInWithEmailAndPassword(email, password)
                    .addOnSuccessListener(authResult -> {
                        String uid = mAuth.getCurrentUser().getUid();
                        db.collection("users").document(uid)
                                .get()
                                .addOnSuccessListener(documentSnapshot ->
                                        handleLoginSuccess(documentSnapshot, prefs, email, password))
                                .addOnFailureListener(e ->
                                        Toast.makeText(this, "Error reading user role: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Login failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });

        googleSignInButton.setOnClickListener(v -> {
            Intent signInIntent = mGoogleSignInClient.getSignInIntent();
            startActivityForResult(signInIntent, RC_SIGN_IN);
        });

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

        signupLink.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                firebaseAuthWithGoogle(account);
            } catch (ApiException e) {
                Toast.makeText(this, "Google sign-in failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void firebaseAuthWithGoogle(GoogleSignInAccount acct) {
        AuthCredential credential = GoogleAuthProvider.getCredential(acct.getIdToken(), null);
        mAuth.signInWithCredential(credential)
                .addOnSuccessListener(authResult -> {
                    String uid = mAuth.getCurrentUser().getUid();
                    db.collection("users").document(uid)
                            .get()
                            .addOnSuccessListener(documentSnapshot -> {
                                if (documentSnapshot.exists()) {
                                    handleLoginSuccess(documentSnapshot, null, null, null);
                                } else {
                                    // First-time Google user: add to Firestore
                                    Map<String, Object> userData = new HashMap<>();
                                    userData.put("email", acct.getEmail());
                                    userData.put("role", "customer");

                                    db.collection("users").document(uid).set(userData)
                                            .addOnSuccessListener(unused -> {
                                                Toast.makeText(this, "New Google user created", Toast.LENGTH_SHORT).show();
                                                startActivity(new Intent(this, CustomerMainActivity.class));
                                                finish();
                                            })
                                            .addOnFailureListener(e ->
                                                    Toast.makeText(this, "Error saving user: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                                }
                            });
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Firebase auth failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void handleLoginSuccess(DocumentSnapshot documentSnapshot, SharedPreferences prefs, String email, String password) {
        String role = documentSnapshot.getString("role");

        if (prefs != null && rememberCheckbox.isChecked()) {
            prefs.edit().putString("email", email).putString("password", password).apply();
        } else if (prefs != null) {
            prefs.edit().clear().apply();
        }

        Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show();

        if ("owner".equalsIgnoreCase(role)) {
            startActivity(new Intent(this, OwnerMainActivity.class));
        } else if ("customer".equalsIgnoreCase(role)) {
            startActivity(new Intent(this, CustomerMainActivity.class));
        } else {
            Toast.makeText(this, "Unknown role: " + role, Toast.LENGTH_SHORT).show();
        }

        finish();
    }
}
