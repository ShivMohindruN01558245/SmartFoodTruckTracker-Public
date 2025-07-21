package ca.streeteats.innovators.smartfoodtrucktracker.fragments.owner;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ca.streeteats.innovators.smartfoodtrucktracker.R;
import ca.streeteats.innovators.smartfoodtrucktracker.models.MenuItem;
import ca.streeteats.innovators.smartfoodtrucktracker.adapters.MenuItemAdapter;

public class MenuManagementFragment extends Fragment {

    private RecyclerView recyclerViewMenu;
    private FloatingActionButton fabAddItem;
    private LinearLayout llEmptyState;
    private MenuItemAdapter menuAdapter;
    private List<MenuItem> menuItems;

    private FirebaseFirestore db;
    private String uid;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_menu_management, container, false);

        db = FirebaseFirestore.getInstance();
        uid = FirebaseAuth.getInstance().getUid();

        initializeViews(view);
        setupRecyclerView();
        setupClickListeners();
        loadMenuItems();

        return view;
    }

    private void initializeViews(View view) {
        recyclerViewMenu = view.findViewById(R.id.recyclerViewMenu);
        fabAddItem = view.findViewById(R.id.fabAddItem);
        llEmptyState = view.findViewById(R.id.tvEmptyState);
    }

    private void setupRecyclerView() {
        menuItems = new ArrayList<>();
        menuAdapter = new MenuItemAdapter(menuItems, this::editMenuItem, this::deleteMenuItem);
        recyclerViewMenu.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewMenu.setAdapter(menuAdapter);
    }

    private void setupClickListeners() {
        fabAddItem.setOnClickListener(v -> showAddEditItemDialog(null, -1));
    }

    private void loadMenuItems() {
        if (uid == null) {
            Toast.makeText(getContext(), "User not logged in!", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("trucks").document(uid).collection("menu")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    menuItems.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        MenuItem item = document.toObject(MenuItem.class);
                        item.setId(document.getId());
                        menuItems.add(item);
                    }

                    menuAdapter.notifyDataSetChanged();
                    updateEmptyState();
                })
                .addOnFailureListener(e -> {
                    Log.e("MenuManagement", "Failed to load menu items", e);
                    Toast.makeText(getContext(), "Failed to load menu", Toast.LENGTH_SHORT).show();
                });
    }

    private void updateEmptyState() {
        if (menuItems.isEmpty()) {
            llEmptyState.setVisibility(View.VISIBLE);
            recyclerViewMenu.setVisibility(View.GONE);
        } else {
            llEmptyState.setVisibility(View.GONE);
            recyclerViewMenu.setVisibility(View.VISIBLE);
        }
    }

    private void showAddEditItemDialog(MenuItem existingItem, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        LayoutInflater inflater = LayoutInflater.from(getContext());
        View dialogView = inflater.inflate(R.layout.dialog_add_edit_menu_item, null);

        EditText etItemName = dialogView.findViewById(R.id.etItemName);
        EditText etItemDescription = dialogView.findViewById(R.id.etItemDescription);
        EditText etItemPrice = dialogView.findViewById(R.id.etItemPrice);
        Spinner spinnerCategory = dialogView.findViewById(R.id.spinnerCategory);
        CheckBox cbAvailable = dialogView.findViewById(R.id.cbAvailable);

        // Setup category spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(getContext(),
                R.array.menu_categories, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        // Pre-fill data if editing
        boolean isEditing = existingItem != null;
        if (isEditing) {
            etItemName.setText(existingItem.getName());
            etItemDescription.setText(existingItem.getDescription());
            etItemPrice.setText(String.valueOf(existingItem.getPrice()));
            cbAvailable.setChecked(existingItem.isAvailable());

            // Set spinner selection
            String[] categories = getResources().getStringArray(R.array.menu_categories);
            for (int i = 0; i < categories.length; i++) {
                if (categories[i].equals(existingItem.getCategory())) {
                    spinnerCategory.setSelection(i);
                    break;
                }
            }
        }

        builder.setView(dialogView)
                .setTitle(isEditing ? "Edit Menu Item" : "Add New Item")
                .setPositiveButton(isEditing ? "Update" : "Add", (dialog, which) -> {
                    String name = etItemName.getText().toString().trim();
                    String description = etItemDescription.getText().toString().trim();
                    String priceStr = etItemPrice.getText().toString().trim();
                    String category = spinnerCategory.getSelectedItem().toString();
                    boolean available = cbAvailable.isChecked();

                    if (name.isEmpty() || priceStr.isEmpty()) {
                        Toast.makeText(getContext(), "Please fill in required fields", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    double price;
                    try {
                        price = Double.parseDouble(priceStr);
                    } catch (NumberFormatException e) {
                        Toast.makeText(getContext(), "Invalid price format", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (isEditing) {
                        updateMenuItem(existingItem.getId(), name, description, price, category, available, position);
                    } else {
                        addMenuItem(name, description, price, category, available);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void addMenuItem(String name, String description, double price, String category, boolean available) {
        Log.d("MenuManagement", "Starting addMenuItem - name: " + name + ", price: " + price + ", category: " + category);

        if (uid == null) {
            Log.e("MenuManagement", "UID is null!");
            Toast.makeText(getContext(), "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d("MenuManagement", "UID: " + uid);

        MenuItem newItem = new MenuItem();
        newItem.setName(name);
        newItem.setDescription(description);
        newItem.setPrice(price);
        newItem.setCategory(category);
        newItem.setAvailable(available);

        Log.d("MenuManagement", "Created MenuItem object successfully");

        db.collection("trucks").document(uid).collection("menu")
                .add(newItem)
                .addOnSuccessListener(documentReference -> {
                    Log.d("MenuManagement", "Successfully added to Firestore with ID: " + documentReference.getId());
                    newItem.setId(documentReference.getId());
                    menuItems.add(newItem);
                    menuAdapter.notifyItemInserted(menuItems.size() - 1);
                    updateEmptyState();
                    Toast.makeText(getContext(), "Item added successfully", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Log.e("MenuManagement", "Failed to add item to Firestore", e);
                    Log.e("MenuManagement", "Error message: " + e.getMessage());
                    Toast.makeText(getContext(), "Failed to add item: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void updateMenuItem(String itemId, String name, String description, double price,
                                String category, boolean available, int position) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("name", name);
        updates.put("description", description);
        updates.put("price", price);
        updates.put("category", category);
        updates.put("available", available);

        db.collection("trucks").document(uid).collection("menu").document(itemId)
                .update(updates)
                .addOnSuccessListener(unused -> {
                    MenuItem updatedItem = menuItems.get(position);
                    updatedItem.setName(name);
                    updatedItem.setDescription(description);
                    updatedItem.setPrice(price);
                    updatedItem.setCategory(category);
                    updatedItem.setAvailable(available);

                    menuAdapter.notifyItemChanged(position);
                    Toast.makeText(getContext(), "Item updated successfully", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Log.e("MenuManagement", "Failed to update item", e);
                    Toast.makeText(getContext(), "Failed to update item", Toast.LENGTH_SHORT).show();
                });
    }

    private void editMenuItem(int position) {
        showAddEditItemDialog(menuItems.get(position), position);
    }

    private void deleteMenuItem(int position) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Item")
                .setMessage("Are you sure you want to delete this menu item?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    MenuItem item = menuItems.get(position);

                    db.collection("trucks").document(uid).collection("menu").document(item.getId())
                            .delete()
                            .addOnSuccessListener(unused -> {
                                menuItems.remove(position);
                                menuAdapter.notifyItemRemoved(position);
                                updateEmptyState();
                                Toast.makeText(getContext(), "Item deleted", Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e -> {
                                Log.e("MenuManagement", "Failed to delete item", e);
                                Toast.makeText(getContext(), "Failed to delete item", Toast.LENGTH_SHORT).show();
                            });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}