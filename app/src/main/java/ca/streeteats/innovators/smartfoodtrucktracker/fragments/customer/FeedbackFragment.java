package ca.streeteats.innovators.smartfoodtrucktracker.fragments.customer;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.*;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.*;

import ca.streeteats.innovators.smartfoodtrucktracker.R;

public class FeedbackFragment extends Fragment {

    private TextInputEditText inputName, inputEmail, inputPhone, inputComment;
    private RatingBar ratingBar;
    private MaterialButton btnSubmit;
    private ProgressBar progressBar;
    private TextView countdownText;

    private FirebaseFirestore db;

    private SharedPreferences sharedPrefs;
    private CountDownTimer countDownTimer;

    private static final String PREF_NAME = "feedback_prefs";
    private static final String LAST_SUBMIT_KEY = "last_submit_time";
    private static final long COOLDOWN_PERIOD = 24 * 60 * 60 * 1000L; // 24 hrs

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_feedback, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {
        inputName = view.findViewById(R.id.input_name);
        inputEmail = view.findViewById(R.id.input_email);
        inputPhone = view.findViewById(R.id.input_phone);
        inputComment = view.findViewById(R.id.input_comment);
        ratingBar = view.findViewById(R.id.ratingBar);
        btnSubmit = view.findViewById(R.id.btn_submit);
        progressBar = view.findViewById(R.id.progress_bar);
        countdownText = view.findViewById(R.id.countdown_text);

        db = FirebaseFirestore.getInstance();
        sharedPrefs = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        btnSubmit.setOnClickListener(v -> validateAndSubmit());

        // Check if within cooldown period
        long lastSubmitTime = sharedPrefs.getLong(LAST_SUBMIT_KEY, 0);
        long now = System.currentTimeMillis();
        long elapsed = now - lastSubmitTime;

        if (elapsed < COOLDOWN_PERIOD) {
            long timeLeft = COOLDOWN_PERIOD - elapsed;
            disableSubmitWithCountdown(timeLeft);
        }
    }

    private void validateAndSubmit() {
        String name = inputName.getText().toString().trim();
        String email = inputEmail.getText().toString().trim();
        String phone = inputPhone.getText().toString().trim();
        String comment = inputComment.getText().toString().trim();
        int rating = (int) ratingBar.getRating();
        String deviceModel = Build.MODEL;

        if (TextUtils.isEmpty(name)) {
            inputName.setError("Full name required");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            inputEmail.setError("Enter a valid email");
            return;
        }
        if (!Patterns.PHONE.matcher(phone).matches() || phone.length() != 10) {
            inputPhone.setError("Enter a valid 10-digit phone number");
            return;
        }
        if (TextUtils.isEmpty(comment)) {
            inputComment.setError("Please add a comment");
            return;
        }
        if (rating == 0) {
            Toast.makeText(getContext(), "Please select a rating", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show progress
        progressBar.setVisibility(View.VISIBLE);
        btnSubmit.setEnabled(false);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Map<String, Object> feedback = new HashMap<>();
            feedback.put("name", name);
            feedback.put("email", email);
            feedback.put("phone", phone);
            feedback.put("comment", comment);
            feedback.put("rating", rating);
            feedback.put("deviceModel", deviceModel);
            feedback.put("timestamp", new Date());

            db.collection("feedbacks")
                    .add(feedback)
                    .addOnSuccessListener(doc -> {
                        Toast.makeText(getContext(), "Thanks for your feedback!", Toast.LENGTH_LONG).show();
                        clearFields();

                        // Save timestamp
                        long now = System.currentTimeMillis();
                        sharedPrefs.edit().putLong(LAST_SUBMIT_KEY, now).apply();
                        disableSubmitWithCountdown(COOLDOWN_PERIOD);
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(getContext(), "Failed to submit: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        btnSubmit.setEnabled(true);
                    })
                    .addOnCompleteListener(task -> progressBar.setVisibility(View.GONE));

        }, 5000); // 5s delay
    }

    private void clearFields() {
        inputName.setText("");
        inputEmail.setText("");
        inputPhone.setText("");
        inputComment.setText("");
        ratingBar.setRating(0);
    }

    private void disableSubmitWithCountdown(long millisUntilFinished) {
        btnSubmit.setEnabled(false);
        btnSubmit.setAlpha(0.5f);
        countdownText.setVisibility(View.VISIBLE);

        if (countDownTimer != null) countDownTimer.cancel();

        countDownTimer = new CountDownTimer(millisUntilFinished, 60 * 1000) {
            @Override
            public void onTick(long millisLeft) {
                long hours = millisLeft / (1000 * 60 * 60);
                long minutes = (millisLeft / (1000 * 60)) % 60;
                countdownText.setText("You can submit again in " + hours + "h " + minutes + "m");
            }

            @Override
            public void onFinish() {
                btnSubmit.setEnabled(true);
                btnSubmit.setAlpha(1f);
                countdownText.setVisibility(View.GONE);
            }
        }.start();
    }
}
