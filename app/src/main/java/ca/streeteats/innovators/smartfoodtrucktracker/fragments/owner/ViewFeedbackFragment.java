package ca.streeteats.innovators.smartfoodtrucktracker.fragments.owner;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.*;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.*;

import com.google.firebase.firestore.*;

import java.util.*;

import ca.streeteats.innovators.smartfoodtrucktracker.R;
import ca.streeteats.innovators.smartfoodtrucktracker.adapters.FeedbackAdapter;
import ca.streeteats.innovators.smartfoodtrucktracker.models.Feedback;

public class ViewFeedbackFragment extends Fragment {

    private RecyclerView recyclerView;
    private EditText searchInput;
    private FeedbackAdapter adapter;
    private List<Feedback> feedbackList = new ArrayList<>();

    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_view_feedback, container, false);

        recyclerView = view.findViewById(R.id.recyclerFeedback);
        searchInput = view.findViewById(R.id.searchBar);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new FeedbackAdapter(feedbackList);
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        fetchFeedback();

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterFeedback(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        return view;
    }

    private void fetchFeedback() {
        db.collection("feedbacks")  // ✅ updated to match the correct collection name
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    feedbackList.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Feedback feedback = doc.toObject(Feedback.class);
                        if (feedback != null) {
                            feedbackList.add(feedback);
                        }
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), "Error fetching feedback: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }

    private void filterFeedback(String query) {
        List<Feedback> filteredList = new ArrayList<>();
        for (Feedback item : feedbackList) {
            // Match by truck name, comment, or email for better filtering
            if ((item.getTruckName() != null && item.getTruckName().toLowerCase().contains(query.toLowerCase())) ||
                    (item.getComment() != null && item.getComment().toLowerCase().contains(query.toLowerCase())) ||
                    (item.getEmail() != null && item.getEmail().toLowerCase().contains(query.toLowerCase()))) {
                filteredList.add(item);
            }
        }
        adapter.updateList(filteredList);
    }
}
