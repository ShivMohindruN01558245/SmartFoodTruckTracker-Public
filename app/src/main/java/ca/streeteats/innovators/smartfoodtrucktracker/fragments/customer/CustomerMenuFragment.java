package ca.streeteats.innovators.smartfoodtrucktracker.fragments.customer;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

import ca.streeteats.innovators.smartfoodtrucktracker.R;
import ca.streeteats.innovators.smartfoodtrucktracker.adapters.MenuItemAdapter;
import ca.streeteats.innovators.smartfoodtrucktracker.models.MenuItem;

public class CustomerMenuFragment extends Fragment {

    private RecyclerView recyclerViewMenu;
    private LinearLayout llEmptyState;
    private MenuItemAdapter menuAdapter;
    private List<MenuItem> menuItems;
    private FirebaseFirestore db;
    private String truckOwnerUid;

    public static CustomerMenuFragment newInstance(String ownerUid) {
        CustomerMenuFragment fragment = new CustomerMenuFragment();
        Bundle args = new Bundle();
        args.putString("ownerUid", ownerUid);
        fragment.setArguments(args);
        return fragment;
    }

    public CustomerMenuFragment() {
        // Required empty constructor
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            truckOwnerUid = getArguments().getString("ownerUid");
        }
        db = FirebaseFirestore.getInstance();
        menuItems = new ArrayList<>();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_customer_menu, container, false);

        recyclerViewMenu = view.findViewById(R.id.recyclerViewCustomerMenu);
        llEmptyState = view.findViewById(R.id.llCustomerEmptyState);

        menuAdapter = new MenuItemAdapter(menuItems, null, null);
        recyclerViewMenu.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewMenu.setAdapter(menuAdapter);

        if (truckOwnerUid != null && !truckOwnerUid.isEmpty()) {
            loadMenu();
        } else {
            Toast.makeText(getContext(), "No truck selected", Toast.LENGTH_SHORT).show();
        }

        return view;
    }

    private void loadMenu() {
        db.collection("trucks").document(truckOwnerUid).collection("menu")
                .get()
                .addOnSuccessListener(snapshot -> {
                    menuItems.clear();
                    for (QueryDocumentSnapshot doc : snapshot) {
                        MenuItem item = doc.toObject(MenuItem.class);
                        menuItems.add(item);
                    }
                    menuAdapter.notifyDataSetChanged();
                    updateEmptyView();
                })
                .addOnFailureListener(e -> {
                    if (getContext() != null)
                        Toast.makeText(getContext(), "Failed to load menu", Toast.LENGTH_SHORT).show();
                });
    }

    private void updateEmptyView() {
        if (menuItems.isEmpty()) {
            llEmptyState.setVisibility(View.VISIBLE);
            recyclerViewMenu.setVisibility(View.GONE);
        } else {
            llEmptyState.setVisibility(View.GONE);
            recyclerViewMenu.setVisibility(View.VISIBLE);
        }
    }
}
