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

    private static final String PREF_NAME = "feedback_prefs";
    private static final String LAST_SUBMIT_KEY = "last_submit_time";
    private static final long COOLDOWN_PERIOD = 24 * 60 * 60 * 1000L; // 24 hours

    private TextInputEditText inputFeedback;
    private RatingBar ratingBar;
    private MaterialButton btnSend;
    private ProgressBar progressBar;
    private TextView countdownText;
    private ImageButton btnBack;

    private FirebaseFirestore db;
    private SharedPreferences sharedPrefs;
    private CountDownTimer countDownTimer;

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
        initializeFirebase();
        setupClickListeners();
        checkCooldownStatus();
    }

    private void initializeViews(View view) {
        btnBack = view.findViewById(R.id.btn_back);
        inputFeedback = view.findViewById(R.id.input_feedback);
        ratingBar = view.findViewById(R.id.ratingBar);
        btnSend = view.findViewById(R.id.btn_send);
        progressBar = view.findViewById(R.id.progress_bar);
        countdownText = view.findViewById(R.id.countdown_text);
    }

    private void initializeFirebase() {
        db = FirebaseFirestore.getInstance();
        sharedPrefs = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().onBackPressed();
            }
        });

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
        if (!isCooldownPeriodPassed()) {
            showCooldownMessage(getRemainingCooldownTime());
            return;
        }

        if (!validateInput()) {
            return;
        }

        startFeedbackSubmission();
    }

    private boolean isCooldownPeriodPassed() {
        long lastSubmitTime = sharedPrefs.getLong(LAST_SUBMIT_KEY, 0);
        return System.currentTimeMillis() - lastSubmitTime >= COOLDOWN_PERIOD;
    }

    private long getRemainingCooldownTime() {
        long lastSubmitTime = sharedPrefs.getLong(LAST_SUBMIT_KEY, 0);
        return COOLDOWN_PERIOD - (System.currentTimeMillis() - lastSubmitTime);
    }

    private boolean validateInput() {
        String feedbackText = inputFeedback.getText().toString().trim();
        float rating = ratingBar.getRating();

        if (rating == 0) {
            Toast.makeText(getContext(), "Please provide a star rating", Toast.LENGTH_SHORT).show();
            return false;
        }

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

        showLoadingState(true);

        new Handler(Looper.getMainLooper()).postDelayed(() ->
                        saveFeedbackToFirebase(feedbackText, rating),
                5000
        );
    }

    private void saveFeedbackToFirebase(String feedbackText, float rating) {
        Map<String, Object> feedback = new HashMap<>();
        feedback.put("rating", rating);
        feedback.put("comment", feedbackText);
        feedback.put("timestamp", new Date());
        feedback.put("deviceModel", Build.MODEL);

        db.collection("feedbacks")
                .add(feedback)
                .addOnSuccessListener(docRef -> onFeedbackSubmissionSuccess())
                .addOnFailureListener(e -> onFeedbackSubmissionFailure(e.getMessage()))
                .addOnCompleteListener(task -> showLoadingState(false));
    }

    private void onFeedbackSubmissionSuccess() {
        resetInputFields();
        updateLastSubmissionTime();

        Toast.makeText(getContext(), "Thank you for your feedback!", Toast.LENGTH_LONG).show();

        showCooldownMessage(COOLDOWN_PERIOD);
    }

    private void onFeedbackSubmissionFailure(String errorMessage) {
        Toast.makeText(getContext(), "Failed to submit feedback: " + errorMessage, Toast.LENGTH_SHORT).show();
        btnSend.setEnabled(true);
        btnSend.setAlpha(1f);
    }

    private void resetInputFields() {
        inputFeedback.setText("");
        ratingBar.setRating(0);
    }

    private void updateLastSubmissionTime() {
        sharedPrefs.edit().putLong(LAST_SUBMIT_KEY, System.currentTimeMillis()).apply();
    }

    private void showLoadingState(boolean isLoading) {
        if (isLoading) {
            progressBar.setVisibility(View.VISIBLE);
            btnSend.setEnabled(false);
            btnSend.setAlpha(0.5f);
        } else {
            progressBar.setVisibility(View.GONE);
            btnSend.setEnabled(true);
            btnSend.setAlpha(1f);
        }
    }

    private void showCooldownMessage(long timeRemaining) {
        btnSend.setEnabled(false);
        btnSend.setAlpha(0.5f);
        countdownText.setVisibility(View.VISIBLE);

        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        countDownTimer = new CountDownTimer(timeRemaining, 60 * 1000) { // tick every minute
            @Override
            public void onTick(long millisUntilFinished) {
                long hours = millisUntilFinished / (1000 * 60 * 60);
                long minutes = (millisUntilFinished / (1000 * 60)) % 60;

                String message = String.format("You can submit feedback again in %d hours and %d minutes", hours, minutes);
                countdownText.setText(message);
            }

            @Override
            public void onFinish() {
                btnSend.setEnabled(true);
                btnSend.setAlpha(1f);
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
