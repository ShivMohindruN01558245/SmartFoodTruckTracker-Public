package ca.streeteats.innovators.smartfoodtrucktracker.fragments.customer;

import android.os.Build;
import android.os.Bundle;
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

    private FirebaseFirestore db;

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

        db = FirebaseFirestore.getInstance();

        btnSubmit.setOnClickListener(v -> validateAndSubmit());
    }

    private void validateAndSubmit() {
        String name = inputName.getText().toString().trim();
        String email = inputEmail.getText().toString().trim();
        String phone = inputPhone.getText().toString().trim();
        String comment = inputComment.getText().toString().trim();
        int rating = (int) ratingBar.getRating();
        String deviceModel = Build.MODEL;

        // Validation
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

        // Prepare data
        Map<String, Object> feedback = new HashMap<>();
        feedback.put("name", name);
        feedback.put("email", email);
        feedback.put("phone", phone);
        feedback.put("comment", comment);
        feedback.put("rating", rating);
        feedback.put("deviceModel", deviceModel);
        feedback.put("timestamp", new Date());

        // Upload to Firestore
        db.collection("feedbacks")
                .add(feedback)
                .addOnSuccessListener(doc -> {
                    Toast.makeText(getContext(), "Thanks for your feedback!", Toast.LENGTH_LONG).show();
                    clearFields();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Failed to submit: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void clearFields() {
        inputName.setText("");
        inputEmail.setText("");
        inputPhone.setText("");
        inputComment.setText("");
        ratingBar.setRating(0);
    }
}
