package ca.streeteats.innovators.smartfoodtrucktracker.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import ca.streeteats.innovators.smartfoodtrucktracker.R;
import ca.streeteats.innovators.smartfoodtrucktracker.models.Feedback;

public class FeedbackAdapter extends RecyclerView.Adapter<FeedbackAdapter.FeedbackViewHolder> {

    private List<Feedback> feedbackList;

    public FeedbackAdapter(List<Feedback> feedbackList) {
        this.feedbackList = feedbackList;
    }

    @NonNull
    @Override
    public FeedbackViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_feedback_card, parent, false);
        return new FeedbackViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FeedbackViewHolder holder, int position) {
        Feedback feedback = feedbackList.get(position);

        // Set the comment
        if (feedback.getComment() != null && !feedback.getComment().isEmpty()) {
            holder.tvComment.setText(feedback.getComment());
        } else {
            holder.tvComment.setText("No comment provided");
        }

        // Set customer name
        if (feedback.getName() != null && !feedback.getName().isEmpty()) {
            holder.tvName.setText(feedback.getName());
        } else {
            holder.tvName.setText("Anonymous Customer");
        }

        // Set truck name (displayed as subtitle in the design)
        if (feedback.getTruckName() != null && !feedback.getTruckName().isEmpty()) {
            holder.tvTruckName.setText("Reviewed: " + feedback.getTruckName());
        } else {
            holder.tvTruckName.setText("Food Truck Customer");
        }

        // Set rating
        if (feedback.getRating() > 0) {
            holder.ratingBar.setRating(feedback.getRating());
        } else {
            holder.ratingBar.setRating(5.0f); // Default to 5 stars if no rating
        }

        // Store email and phone in hidden fields for search functionality
        holder.tvEmail.setText(feedback.getEmail() != null ? feedback.getEmail() : "");
        holder.tvPhone.setText(feedback.getPhone() != null ? feedback.getPhone() : "");
    }

    @Override
    public int getItemCount() {
        return feedbackList.size();
    }

    public void updateList(List<Feedback> newList) {
        this.feedbackList = newList;
        notifyDataSetChanged();
    }

    public static class FeedbackViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvEmail, tvPhone, tvTruckName, tvComment;
        RatingBar ratingBar;

        public FeedbackViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            tvPhone = itemView.findViewById(R.id.tvPhone);
            tvTruckName = itemView.findViewById(R.id.tvTruckName);
            tvComment = itemView.findViewById(R.id.tvComment);
            ratingBar = itemView.findViewById(R.id.ratingBar);
        }
    }
}
