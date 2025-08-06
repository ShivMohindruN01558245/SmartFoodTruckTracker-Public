package ca.streeteats.innovators.smartfoodtrucktracker.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.*;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.*;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.*;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import ca.streeteats.innovators.smartfoodtrucktracker.R;
import ca.streeteats.innovators.smartfoodtrucktracker.repositories.AuthRepository;
import ca.streeteats.innovators.smartfoodtrucktracker.repositories.ValidationUtils;

public class LoginActivity extends AppCompatActivity {

    private static final int RC_SIGN_IN = 9001;

    private EditText emailInput, passwordInput;
    private Button loginButton;
    private com.google.android.material.button.MaterialButton googleSignInButton;
    private CheckBox rememberCheckbox;
    private ImageView showPasswordIcon;
    private TextView signupLink;
    private boolean passwordVisible = false;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private GoogleSignInClient mGoogleSignInClient;
    private SharedPreferences sharedPrefs;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        sharedPrefs = getSharedPreferences("loginPrefs", MODE_PRIVATE);

        emailInput = findViewById(R.id.input_email);
        passwordInput = findViewById(R.id.input_password);
        loginButton = findViewById(R.id.button_login);
        googleSignInButton = findViewById(R.id.button_google);
        rememberCheckbox = findViewById(R.id.checkbox_remember);
        showPasswordIcon = findViewById(R.id.show_password);
        signupLink = findViewById(R.id.signup_link);

        if (getIntent().getBooleanExtra("logout", false)) {
            mAuth.signOut();
            sharedPrefs.edit().clear().apply();
        }

        if (mAuth.getCurrentUser() != null) {
            fetchUserRoleAndRedirect(mAuth.getCurrentUser().getUid());
            return;
        }

        if (sharedPrefs.getBoolean("remember", false)) {
            emailInput.setText(sharedPrefs.getString("email", ""));
            passwordInput.setText(sharedPrefs.getString("password", ""));
            rememberCheckbox.setChecked(true);
        }

        showPasswordIcon.setOnClickListener(v -> {
            passwordVisible = !passwordVisible;
            passwordInput.setTransformationMethod(passwordVisible ?
                    HideReturnsTransformationMethod.getInstance() :
                    PasswordTransformationMethod.getInstance());
            passwordInput.setSelection(passwordInput.getText().length());
        });

        loginButton.setOnClickListener(v -> loginUser());
        signupLink.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));

        setupGoogleSignIn();
        googleSignInButton.setOnClickListener(v -> startActivityForResult(mGoogleSignInClient.getSignInIntent(), RC_SIGN_IN));
    }

    private void loginUser() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (!ValidationUtils.isValidEmail(email)) {
            emailInput.setError(getString(R.string.invalid_email));
            return;
        }

        if (!ValidationUtils.isValidPassword(password)) {
            passwordInput.setError(getString(R.string.invalid_password));
            return;
        }

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    saveLoginIfRemembered(email, password);
                    fetchUserRoleAndRedirect(mAuth.getCurrentUser().getUid());
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, getString(R.string.invalid_credentials), Toast.LENGTH_SHORT).show());
    }

    private void fetchUserRoleAndRedirect(String uid) {
        db.collection("users").document(uid).get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists() && snapshot.contains("role")) {
                        String role = snapshot.getString("role");
                        if ("owner".equals(role)) {
                            startActivity(new Intent(this, OwnerMainActivity.class));
                        } else if ("customer".equals(role)) {
                            startActivity(new Intent(this, CustomerMainActivity.class));
                        } else {
                            mAuth.signOut();
                            Toast.makeText(this, getString(R.string.invalid_user_role), Toast.LENGTH_SHORT).show();
                        }
                        finish();
                    } else {
                        Toast.makeText(this, getString(R.string.user_role_not_found), Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, getString(R.string.error_loading_user_role), Toast.LENGTH_SHORT).show());
    }

    private void saveLoginIfRemembered(String email, String password) {
        SharedPreferences.Editor editor = sharedPrefs.edit();
        if (rememberCheckbox.isChecked()) {
            editor.putString("email", email);
            editor.putString("password", password);
            editor.putBoolean("remember", true);
        } else {
            editor.clear();
        }
        editor.apply();
    }

    private void setupGoogleSignIn() {
        GoogleSignInOptions options = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        mGoogleSignInClient = GoogleSignIn.getClient(this, options);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RC_SIGN_IN && data != null) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);

            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                new AuthRepository().signInWithGoogle(account, new AuthRepository.OnAuthCompleteListener() {
                    @Override
                    public void onSuccess(DocumentSnapshot snapshot) {
                        fetchUserRoleAndRedirect(snapshot.getId());
                    }

                    @Override
                    public void onNewUserCreated() {
                        startActivity(new Intent(LoginActivity.this, CustomerMainActivity.class));
                        finish();
                    }

                    @Override
                    public void onFailure(Exception e) {
                        Toast.makeText(LoginActivity.this, getString(R.string.google_signin_failed, e.getMessage()), Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (ApiException e) {
                Toast.makeText(this, getString(R.string.google_signin_error, e.getMessage()), Toast.LENGTH_SHORT).show();
            }
        }
    }
}