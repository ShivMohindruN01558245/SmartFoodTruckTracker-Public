package ca.streeteats.innovators.smartfoodtrucktracker.adapters;

import android.view.*;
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
        holder.tvName.setText(feedback.getName());
        holder.tvEmail.setText(feedback.getEmail());
        holder.tvPhone.setText(feedback.getPhone());
        holder.tvComment.setText(feedback.getComment());
        holder.tvTruckName.setText("Truck: " + feedback.getTruckName());
        holder.ratingBar.setRating(feedback.getRating());
    }

    @Override
    public int getItemCount() {
        return feedbackList.size();
    }

    public void updateList(List<Feedback> filteredList) {
        this.feedbackList = filteredList;
        notifyDataSetChanged();
    }

    static class FeedbackViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvEmail, tvPhone, tvComment, tvTruckName;
        RatingBar ratingBar;

        public FeedbackViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            tvPhone = itemView.findViewById(R.id.tvPhone);
            tvComment = itemView.findViewById(R.id.tvComment);
            tvTruckName = itemView.findViewById(R.id.tvTruckName);
            ratingBar = itemView.findViewById(R.id.ratingBar);
        }
    }
}
