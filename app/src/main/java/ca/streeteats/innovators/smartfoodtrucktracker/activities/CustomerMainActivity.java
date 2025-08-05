// Student Info Header (as provided)
package ca.streeteats.innovators.smartfoodtrucktracker.activities;


import ca.streeteats.innovators.smartfoodtrucktracker.fragments.customer.FoodTruckDetailsFragment;
import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.*;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.chip.Chip;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.*;

import java.util.*;

import ca.streeteats.innovators.smartfoodtrucktracker.adapters.FoodTruckAdapter;
import ca.streeteats.innovators.smartfoodtrucktracker.fragments.common.ProfileActivity;
import ca.streeteats.innovators.smartfoodtrucktracker.fragments.customer.CustomerMenuFragment;
import ca.streeteats.innovators.smartfoodtrucktracker.models.FoodTruck;
import ca.streeteats.innovators.smartfoodtrucktracker.R;

public class CustomerMainActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;

    private MapView mapView;
    private GoogleMap googleMap;
    private FusedLocationProviderClient fusedLocationClient;

    private LinearLayout movablePanel;
    private TextInputEditText searchEditText;
    private RecyclerView recyclerViewTrucks;
    private FoodTruckAdapter adapter;
    private FloatingActionButton fabMyLocation, fabMenu;
    private Chip chipOpenNow, chipNearby, chipFavorites;
    private BottomSheetBehavior<LinearLayout> bottomSheetBehavior;

    private List<FoodTruck> foodTrucks = new ArrayList<>();
    private List<FoodTruck> originalFoodTrucks = new ArrayList<>();
    private List<Marker> truckMarkers = new ArrayList<>();

    private FoodTruck lastClickedTruck = null;
    private long lastClickTime = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main_page);

        initializeComponents();
        setupBottomSheet();
        setupRecyclerView();
        setupMapView(savedInstanceState);
        setupSearchFunctionality();
        setupFilterChips();

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        initializeFoodTruckData();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                showConfirmationDialog("Exit App", "Are you sure you want to exit?", () -> {
                    finishAffinity();
                });
            }
        });

    }

    private void initializeComponents() {
        mapView = findViewById(R.id.mapView);
        searchEditText = findViewById(R.id.searchEditText);
        recyclerViewTrucks = findViewById(R.id.recyclerViewTrucks);
        fabMyLocation = findViewById(R.id.fabMyLocation);
        fabMenu = findViewById(R.id.fabMenu);
        chipOpenNow = findViewById(R.id.chipOpenNow);
        chipNearby = findViewById(R.id.chipNearby);
        chipFavorites = findViewById(R.id.chipFavorites);
        movablePanel = findViewById(R.id.movablePanel);

        fabMenu.setOnClickListener(v -> {
            Intent intent = new Intent(CustomerMainActivity.this, ProfileActivity.class);
            startActivity(intent);
        });
    }

    private void showConfirmationDialog (String title, String message, Runnable onConfirm) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setIcon(R.drawable.ic_arrow_back)
                .setPositiveButton("Yes", (dialog, which) -> onConfirm.run())
                .setNegativeButton("No", null)
                .show();
    }


    private void setupBottomSheet() {
        bottomSheetBehavior = BottomSheetBehavior.from(movablePanel);
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
        View dragHandle = movablePanel.findViewById(R.id.dragHandle);
        if (dragHandle != null) {
            dragHandle.setOnClickListener(v -> {
                if (bottomSheetBehavior.getState() == BottomSheetBehavior.STATE_COLLAPSED) {
                    bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                } else {
                    bottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
                }
            });
        }
    }

    private void setupRecyclerView() {
        adapter = new FoodTruckAdapter(foodTrucks, new FoodTruckAdapter.OnTruckClickListener() {
            @Override
            public void onTruckClick(FoodTruck truck) {
                long now = System.currentTimeMillis();
                boolean isSameTruck = lastClickedTruck != null && truck.equals(lastClickedTruck);
                long timeDiff = now - lastClickTime;

                if (isSameTruck && (timeDiff < 3000)) {
                    // Double click - open details screen
                    FoodTruckDetailsFragment detailsFragment = FoodTruckDetailsFragment.newInstance(
                            truck.getOwnerUid(),
                            truck.getName(),
                            truck.getFoodType(),
                            truck.isOpen(),
                            truck.getRating(),
                            truck.getDistance(),
                            truck.getLatitude(),
                            truck.getLongitude()
                    );

                    FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
                    ft.replace(android.R.id.content, detailsFragment);
                    ft.addToBackStack(null);
                    ft.commit();
                } else {
                    // Single click - zoom to location
                    if (googleMap != null) {
                        LatLng truckLocation = new LatLng(truck.getLatitude(), truck.getLongitude());
                        googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(truckLocation, 16f));
                    }
                    bottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
                }

                lastClickedTruck = truck;
                lastClickTime = now;
            }


            @Override
            public void onFavoriteClick(FoodTruck truck) {
                truck.setFavorite(!truck.isFavorite());
                adapter.notifyDataSetChanged();
                Toast.makeText(CustomerMainActivity.this,
                        truck.isFavorite() ? "Added to favorites" : "Removed from favorites",
                        Toast.LENGTH_SHORT).show();
            }
        });

        recyclerViewTrucks.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewTrucks.setAdapter(adapter);
    }

    private void setupMapView(Bundle savedInstanceState) {
        mapView.onCreate(savedInstanceState);
        mapView.getMapAsync(this);
    }

    private void setupSearchFunctionality() {
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterFoodTrucks(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void setupFilterChips() {
        chipOpenNow.setOnCheckedChangeListener((button, isChecked) -> filterByOpenStatus(isChecked));
        chipNearby.setOnCheckedChangeListener((button, isChecked) -> {
            if (isChecked) sortByDistance(); else resetSorting();
        });
        chipFavorites.setOnCheckedChangeListener((button, isChecked) -> filterByFavorites(isChecked));
        fabMyLocation.setOnClickListener(v -> getCurrentLocation());
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;
        LatLng defaultLocation = new LatLng(37.7749, -122.4194);
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 12f));
        googleMap.getUiSettings().setZoomControlsEnabled(false);
        googleMap.getUiSettings().setMyLocationButtonEnabled(false);
        googleMap.getUiSettings().setCompassEnabled(true);
        enableMyLocation();
        addFoodTruckMarkers();

        googleMap.setOnMarkerClickListener(marker -> {
            FoodTruck truck = (FoodTruck) marker.getTag();
            if (truck != null) {
                scrollToTruckInList(truck);
                marker.showInfoWindow();
            }
            return true;
        });
    }

    private void enableMyLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            if (googleMap != null) googleMap.setMyLocationEnabled(true);
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        }
    }

    private void getCurrentLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.getLastLocation()
                    .addOnSuccessListener(this, location -> {
                        if (location != null && googleMap != null) {
                            LatLng currentLocation = new LatLng(location.getLatitude(), location.getLongitude());
                            googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 15f));
                            updateTruckDistances(location);
                        } else {
                            Toast.makeText(this, "Unable to get current location", Toast.LENGTH_SHORT).show();
                        }
                    });
        } else {
            Toast.makeText(this, "Location permission not granted", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateTruckDistances(Location userLocation) {
        for (FoodTruck truck : originalFoodTrucks) {
            Location truckLocation = new Location("");
            truckLocation.setLatitude(truck.getLatitude());
            truckLocation.setLongitude(truck.getLongitude());
            float distanceInMeters = userLocation.distanceTo(truckLocation);
            truck.setDistance(distanceInMeters * 0.000621371f);
        }
        adapter.notifyDataSetChanged();
    }

    private void addFoodTruckMarkers() {
        if (googleMap == null) return;
        for (Marker marker : truckMarkers) marker.remove();
        truckMarkers.clear();

        for (FoodTruck truck : foodTrucks) {
            LatLng position = new LatLng(truck.getLatitude(), truck.getLongitude());
            MarkerOptions markerOptions = new MarkerOptions()
                    .position(position)
                    .title(truck.getName())
                    .snippet(truck.getFoodType() + " • " + (truck.isOpen() ? "Open" : "Closed"))
                    .icon(BitmapDescriptorFactory.defaultMarker(
                            truck.isOpen() ? BitmapDescriptorFactory.HUE_ORANGE : BitmapDescriptorFactory.HUE_RED));

            Marker marker = googleMap.addMarker(markerOptions);
            if (marker != null) {
                marker.setTag(truck);
                truckMarkers.add(marker);
            }
        }
    }

    private void initializeFoodTruckData() {
        FirebaseFirestore.getInstance().collection("trucks")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    originalFoodTrucks.clear();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        String name = doc.getString("name");
                        String foodType = doc.getString("foodType");
                        Double latitude = doc.getDouble("latitude");
                        Double longitude = doc.getDouble("longitude");
                        Boolean openValue = doc.getBoolean("open");
                        boolean isOpen = openValue != null && openValue;
                        float rating = doc.getDouble("rating") != null ? doc.getDouble("rating").floatValue() : 4.0f;

                        if (latitude == null || longitude == null || (latitude == 0 && longitude == 0)) continue;

                        FoodTruck truck = new FoodTruck(name, foodType, latitude, longitude, isOpen, rating, 0.0f);
                        truck.setOwnerUid(doc.getId());
                        originalFoodTrucks.add(truck);
                    }
                    foodTrucks.clear();
                    foodTrucks.addAll(originalFoodTrucks);
                    adapter.notifyDataSetChanged();
                    addFoodTruckMarkers();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load trucks", Toast.LENGTH_SHORT).show();
                });
    }

    private void filterFoodTrucks(String query) {
        List<FoodTruck> filteredList = new ArrayList<>();
        if (query.isEmpty()) {
            filteredList.addAll(originalFoodTrucks);
        } else {
            for (FoodTruck truck : originalFoodTrucks) {
                if (truck.getName().toLowerCase().contains(query.toLowerCase()) ||
                        truck.getFoodType().toLowerCase().contains(query.toLowerCase())) {
                    filteredList.add(truck);
                }
            }
        }
        updateDisplayedTrucks(filteredList);
    }

    private void filterByOpenStatus(boolean openOnly) {
        List<FoodTruck> filtered = new ArrayList<>();
        for (FoodTruck t : originalFoodTrucks) if (!openOnly || t.isOpen()) filtered.add(t);
        updateDisplayedTrucks(filtered);
    }

    private void filterByFavorites(boolean onlyFav) {
        List<FoodTruck> filtered = new ArrayList<>();
        for (FoodTruck t : originalFoodTrucks) if (!onlyFav || t.isFavorite()) filtered.add(t);
        updateDisplayedTrucks(filtered);
    }

    private void sortByDistance() {
        List<FoodTruck> sorted = new ArrayList<>(originalFoodTrucks);
        sorted.sort(Comparator.comparing(FoodTruck::getDistance));
        updateDisplayedTrucks(sorted);
    }

    private void resetSorting() {
        updateDisplayedTrucks(originalFoodTrucks);
    }

    private void updateDisplayedTrucks(List<FoodTruck> newList) {
        foodTrucks.clear();
        foodTrucks.addAll(newList);
        adapter.notifyDataSetChanged();
        addFoodTruckMarkers();
    }

    private void scrollToTruckInList(FoodTruck truck) {
        int position = foodTrucks.indexOf(truck);
        if (position != -1) {
            recyclerViewTrucks.smoothScrollToPosition(position);
            bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        }
    }

    @Override public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE && grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            enableMyLocation();
        }
    }

    @Override protected void onResume() { super.onResume(); if (mapView != null) mapView.onResume(); }
    @Override protected void onPause() { super.onPause(); if (mapView != null) mapView.onPause(); }
    @Override protected void onDestroy() { super.onDestroy(); if (mapView != null) mapView.onDestroy(); }
    @Override public void onLowMemory() { super.onLowMemory(); if (mapView != null) mapView.onLowMemory(); }
    @Override protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState); if (mapView != null) mapView.onSaveInstanceState(outState);
    }
}
