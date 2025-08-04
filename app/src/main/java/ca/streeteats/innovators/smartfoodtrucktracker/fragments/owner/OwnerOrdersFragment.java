package ca.streeteats.innovators.smartfoodtrucktracker.fragments.owner;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import java.util.*;
import ca.streeteats.innovators.smartfoodtrucktracker.R;
import ca.streeteats.innovators.smartfoodtrucktracker.models.OrderModel;
import ca.streeteats.innovators.smartfoodtrucktracker.adapters.OrderAdapter;

public class OwnerOrdersFragment extends Fragment {

    private RecyclerView rvOrders;
    private FirebaseFirestore db;
    private List<OrderModel> orders = new ArrayList<>();
    private OrderAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_owner_orders, container, false);
        rvOrders = view.findViewById(R.id.rv_orders);
        rvOrders.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new OrderAdapter(orders);
        rvOrders.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        fetchOrders();

        return view;
    }

    private void fetchOrders() {
        String ownerId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        db.collection("orders")
                .whereEqualTo("ownerId", ownerId)
                .get()
                .addOnSuccessListener(query -> {
                    orders.clear();
                    for (DocumentSnapshot doc : query.getDocuments()) {
                        OrderModel order = doc.toObject(OrderModel.class);
                        orders.add(order);
                    }
                    adapter.notifyDataSetChanged();
                });
    }
}
