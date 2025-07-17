/*Full Name: Renz Jubran Abdul Baki, Shiv Mohindru, Arya Ketankumar Patel, Newkarin Rai
. student ID: n01556548, n01558245, n01540737, n01558307. Section Number: Group 3 */

package ca.streeteats.innovators.smartfoodtrucktracker.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import ca.streeteats.innovators.smartfoodtrucktracker.models.FoodTruck;
import ca.streeteats.innovators.smartfoodtrucktracker.R;

public class FoodTruckAdapter extends RecyclerView.Adapter<FoodTruckAdapter.FoodTruckViewHolder> {

    private List<FoodTruck> foodTrucks;
    private OnTruckClickListener listener;

    public interface OnTruckClickListener {
        void onTruckClick(FoodTruck truck);
        void onFavoriteClick(FoodTruck truck);
    }

    public FoodTruckAdapter(List<FoodTruck> foodTrucks, OnTruckClickListener listener) {
        this.foodTrucks = foodTrucks;
        this.listener = listener;
    }

    @NonNull
    @Override
    public FoodTruckViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_food_truck, parent, false);
        return new FoodTruckViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FoodTruckViewHolder holder, int position) {
        FoodTruck truck = foodTrucks.get(position);
        holder.bind(truck, listener);
    }

    @Override
    public int getItemCount() {
        return foodTrucks.size();
    }

    public void updateList(List<FoodTruck> newList) {
        this.foodTrucks = newList;
        notifyDataSetChanged();
    }

    static class FoodTruckViewHolder extends RecyclerView.ViewHolder {
        private TextView tvTruckName;
        private TextView tvFoodType;
        private TextView tvDistance;
        private TextView tvRating;
        private ImageView ivTruckImage;
        private ImageButton btnFavorite;
        private View statusIndicator;

        public FoodTruckViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTruckName = itemView.findViewById(R.id.tvTruckName);
            tvFoodType = itemView.findViewById(R.id.tvFoodType);
            tvDistance = itemView.findViewById(R.id.tvDistance);
            tvRating = itemView.findViewById(R.id.tvRating);
            ivTruckImage = itemView.findViewById(R.id.ivTruckImage);
            btnFavorite = itemView.findViewById(R.id.btnFavorite);
            statusIndicator = itemView.findViewById(R.id.statusIndicator);
        }

        public void bind(FoodTruck truck, OnTruckClickListener listener) {
            tvTruckName.setText(truck.getName());
            tvFoodType.setText(truck.getFoodType());
            tvDistance.setText(truck.getDistanceString());
            tvRating.setText(truck.getRatingString());

            // Set status indicator color
            if (truck.isOpen()) {
                statusIndicator.setBackgroundResource(R.drawable.status_open);
            } else {
                statusIndicator.setBackgroundResource(R.drawable.filter_button_background);
            }

            // Set favorite button state
            if (truck.isFavorite()) {
                btnFavorite.setImageResource(R.drawable.ic_favorite);
            } else {
                btnFavorite.setImageResource(R.drawable.ic_favorite_border);
            }

            // Set click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onTruckClick(truck);
                }
            });

            btnFavorite.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onFavoriteClick(truck);
                }
            });
        }
    }
}