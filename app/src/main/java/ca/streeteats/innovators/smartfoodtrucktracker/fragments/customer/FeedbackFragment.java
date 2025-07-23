package ca.streeteats.innovators.smartfoodtrucktracker.fragments.customer;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.*;
import android.text.TextUtils;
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

    private TextInputEditText inputFeedback;
    private RatingBar ratingBar;
    private MaterialButton btnSend;
    private ProgressBar progressBar;
    private TextView countdownText;

    private FirebaseFirestore db;
    private SharedPreferences sharedPrefs;
    private CountDownTimer countDownTimer;

    private static final String PREF_NAME = "feedback_prefs";
    private static final String LAST_SUBMIT_KEY = "last_submit_time";
    private static final long COOLDOWN_PERIOD = 24 * 60 * 60 * 1000L; // 24 hours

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
        initializeViews(view);
        setupFirebase();
        setupClickListeners();
        checkCooldownStatus();
    }

    private void initializeViews(View view) {
        inputFeedback = view.findViewById(R.id.input_feedback);
        ratingBar = view.findViewById(R.id.ratingBar);
        btnSend = view.findViewById(R.id.btn_send);
        progressBar = view.findViewById(R.id.progress_bar);
        countdownText = view.findViewById(R.id.countdown_text);
    }

    private void setupFirebase() {
        db = FirebaseFirestore.getInstance();
        sharedPrefs = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    private void setupClickListeners() {
        btnSend.setOnClickListener(v -> handleFeedbackSubmission());
    }

    private void checkCooldownStatus() {
        long lastSubmitTime = sharedPrefs.getLong(LAST_SUBMIT_KEY, 0);
        long currentTime = System.currentTimeMillis();
        long timeSinceLastSubmit = currentTime - lastSubmitTime;

        if (timeSinceLastSubmit < COOLDOWN_PERIOD) {
            long timeRemaining = COOLDOWN_PERIOD - timeSinceLastSubmit;
            showCooldownMessage(timeRemaining);
        }
    }

    private void handleFeedbackSubmission() {
        // First check if 24 hours have passed since last submission
        if (!isCooldownPeriodPassed()) {
            long timeRemaining = getRemainingCooldownTime();
            showCooldownMessage(timeRemaining);
            return;
        }

        // Validate input
        if (!validateInput()) {
            return;
        }

        // Start submission process
        startFeedbackSubmission();
    }

    private boolean isCooldownPeriodPassed() {
        long lastSubmitTime = sharedPrefs.getLong(LAST_SUBMIT_KEY, 0);
        long currentTime = System.currentTimeMillis();
        return (currentTime - lastSubmitTime) >= COOLDOWN_PERIOD;
    }

    private long getRemainingCooldownTime() {
        long lastSubmitTime = sharedPrefs.getLong(LAST_SUBMIT_KEY, 0);
        long currentTime = System.currentTimeMillis();
        return COOLDOWN_PERIOD - (currentTime - lastSubmitTime);
    }

    private boolean validateInput() {
        String feedbackText = inputFeedback.getText().toString().trim();
        float rating = ratingBar.getRating();

        // Check if rating is provided
        if (rating == 0) {
            Toast.makeText(getContext(), "Please provide a star rating", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Check if feedback message is provided
        if (TextUtils.isEmpty(feedbackText)) {
            inputFeedback.setError("Please provide a feedback message");
            inputFeedback.requestFocus();
            return false;
        }

        return true;
    }

    private void startFeedbackSubmission() {
        String feedbackText = inputFeedback.getText().toString().trim();
        float rating = ratingBar.getRating();

        // Show progress bar and disable send button
        showLoadingState(true);

        // Simulate 5-second delay before saving
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            saveFeedbackToFirebase(feedbackText, rating);
        }, 5000);
    }

    private void saveFeedbackToFirebase(String feedbackText, float rating) {
        Map<String, Object> feedback = new HashMap<>();
        feedback.put("rating", rating);
        feedback.put("comment", feedbackText);
        feedback.put("timestamp", new Date());
        feedback.put("deviceModel", Build.MODEL);

        db.collection("feedbacks")
                .add(feedback)
                .addOnSuccessListener(documentReference -> {
                    onFeedbackSubmissionSuccess();
                })
                .addOnFailureListener(e -> {
                    onFeedbackSubmissionFailure(e.getMessage());
                })
                .addOnCompleteListener(task -> {
                    showLoadingState(false);
                });
    }

    private void onFeedbackSubmissionSuccess() {
        // Reset input fields
        resetInputFields();

        // Update feedback timestamp
        updateLastSubmissionTime();

        // Show success message
        Toast.makeText(getContext(), "Thank you for your feedback!", Toast.LENGTH_LONG).show();

        // Start cooldown period
        showCooldownMessage(COOLDOWN_PERIOD);
    }

    private void onFeedbackSubmissionFailure(String errorMessage) {
        Toast.makeText(getContext(), "Failed to submit feedback: " + errorMessage, Toast.LENGTH_SHORT).show();
        btnSend.setEnabled(true);
    }

    private void resetInputFields() {
        inputFeedback.setText("");
        ratingBar.setRating(0);
    }

    private void updateLastSubmissionTime() {
        long currentTime = System.currentTimeMillis();
        sharedPrefs.edit().putLong(LAST_SUBMIT_KEY, currentTime).apply();
    }

    private void showLoadingState(boolean isLoading) {
        if (isLoading) {
            progressBar.setVisibility(View.VISIBLE);
            btnSend.setEnabled(false);
            btnSend.setAlpha(0.5f);
        } else {
            progressBar.setVisibility(View.GONE);
        }
    }

    private void showCooldownMessage(long timeRemaining) {
        btnSend.setEnabled(false);
        btnSend.setAlpha(0.5f);
        countdownText.setVisibility(View.VISIBLE);

        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        countDownTimer = new CountDownTimer(timeRemaining, 60 * 1000) { // Update every minute
            @Override
            public void onTick(long millisUntilFinished) {
                long hours = millisUntilFinished / (1000 * 60 * 60);
                long minutes = (millisUntilFinished / (1000 * 60)) % 60;

                String message = String.format("You can submit feedback again in %d hours and %d minutes", hours, minutes);
                countdownText.setText(message);
            }

            @Override
            public void onFinish() {
                // Re-enable send button after cooldown period
                btnSend.setEnabled(true);
                btnSend.setAlpha(1.0f);
                countdownText.setVisibility(View.GONE);
            }
        }.start();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}