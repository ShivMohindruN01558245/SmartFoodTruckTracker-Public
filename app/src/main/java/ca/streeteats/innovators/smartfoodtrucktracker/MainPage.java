/*Full Name: Renz Jubran Abdul Baki, Shiv Mohindru, Arya Ketankumar Patel, Newkarin Rai
. student ID: n01556548, n01558245, n01540737, n01558307. Section Number: Group 3 */

package ca.streeteats.innovators.smartfoodtrucktracker;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.chip.Chip;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class MainPage extends AppCompatActivity implements OnMapReadyCallback {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;

    private MapView mapView;
    private GoogleMap googleMap;
    private FusedLocationProviderClient fusedLocationClient;

    // UI Components
    private LinearLayout movablePanel;
    private TextInputEditText searchEditText;
    private RecyclerView recyclerViewTrucks;
    private FoodTruckAdapter adapter;
    private FloatingActionButton fabMyLocation;
    private Chip chipOpenNow, chipNearby, chipFavorites;
    private BottomSheetBehavior<LinearLayout> bottomSheetBehavior;

    // Data
    private List<FoodTruck> foodTrucks;
    private List<FoodTruck> originalFoodTrucks; // Keep original list for filtering
    private List<Marker> truckMarkers;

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

        // Initialize location client
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Initialize data
        initializeFoodTruckData();
    }

    private void initializeComponents() {
        mapView = findViewById(R.id.mapView);
        searchEditText = findViewById(R.id.searchEditText);
        recyclerViewTrucks = findViewById(R.id.recyclerViewTrucks);
        fabMyLocation = findViewById(R.id.fabMyLocation);
        chipOpenNow = findViewById(R.id.chipOpenNow);
        chipNearby = findViewById(R.id.chipNearby);
        chipFavorites = findViewById(R.id.chipFavorites);
        movablePanel = findViewById(R.id.movablePanel);

        // Initialize lists
        foodTrucks = new ArrayList<>();
        originalFoodTrucks = new ArrayList<>();
        truckMarkers = new ArrayList<>();
    }

    private void setupBottomSheet() {
        // Get the BottomSheetBehavior from the bottom sheet view
        bottomSheetBehavior = BottomSheetBehavior.from(movablePanel);

        // Set the initial state
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);

        // Optional: Set the peek height programmatically if needed
        // bottomSheetBehavior.setPeekHeight(220); // in dp

        // Add state change callback
        bottomSheetBehavior.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
            @Override
            public void onStateChanged(@NonNull View bottomSheet, int newState) {
                // Handle state changes
                switch (newState) {
                    case BottomSheetBehavior.STATE_EXPANDED:
                        // Bottom sheet is expanded
                        break;
                    case BottomSheetBehavior.STATE_COLLAPSED:
                        // Bottom sheet is collapsed
                        break;
                    case BottomSheetBehavior.STATE_DRAGGING:
                        // Bottom sheet is being dragged
                        break;
                    case BottomSheetBehavior.STATE_SETTLING:
                        // Bottom sheet is settling
                        break;
                    case BottomSheetBehavior.STATE_HIDDEN:
                        // Bottom sheet is hidden
                        break;
                }
            }

            @Override
            public void onSlide(@NonNull View bottomSheet, float slideOffset) {
                // Handle slide offset changes (0 = collapsed, 1 = expanded)
                // You can use this to animate other views if needed
            }
        });

        // Optional: Add click listener to drag handle for tap-to-expand/collapse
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
                // Move camera to truck location
                if (googleMap != null) {
                    LatLng truckLocation = new LatLng(truck.getLatitude(), truck.getLongitude());
                    googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(truckLocation, 16f));

                    // Collapse bottom sheet to show map
                    bottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
                }
            }

            @Override
            public void onFavoriteClick(FoodTruck truck) {
                truck.setFavorite(!truck.isFavorite());
                adapter.notifyDataSetChanged();
                Toast.makeText(MainPage.this,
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
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterFoodTrucks(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupFilterChips() {
        chipOpenNow.setOnCheckedChangeListener((button, isChecked) -> {
            filterByOpenStatus(isChecked);
        });

        chipNearby.setOnCheckedChangeListener((button, isChecked) -> {
            if (isChecked) {
                sortByDistance();
            } else {
                resetSorting();
            }
        });

        chipFavorites.setOnCheckedChangeListener((button, isChecked) -> {
            filterByFavorites(isChecked);
        });

        // Setup FAB click listener
        fabMyLocation.setOnClickListener(v -> {
            getCurrentLocation();
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;

        // Set default location (San Francisco as example)
        LatLng defaultLocation = new LatLng(37.7749, -122.4194);
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 12f));

        // Customize map style
        googleMap.getUiSettings().setZoomControlsEnabled(false);
        googleMap.getUiSettings().setMyLocationButtonEnabled(false);
        googleMap.getUiSettings().setCompassEnabled(true);

        // Enable location if permission granted
        enableMyLocation();

        // Add food truck markers
        addFoodTruckMarkers();

        // Set up marker click listener
        googleMap.setOnMarkerClickListener(marker -> {
            FoodTruck truck = (FoodTruck) marker.getTag();
            if (truck != null) {
                // Scroll to truck in RecyclerView
                scrollToTruckInList(truck);
                // Show info window
                marker.showInfoWindow();
            }
            return true;
        });
    }

    private void enableMyLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            if (googleMap != null) {
                googleMap.setMyLocationEnabled(true);
            }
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
                    .addOnSuccessListener(this, new OnSuccessListener<Location>() {
                        @Override
                        public void onSuccess(Location location) {
                            if (location != null && googleMap != null) {
                                LatLng currentLocation = new LatLng(location.getLatitude(), location.getLongitude());
                                googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 15f));

                                // Update distances for all trucks
                                updateTruckDistances(location);
                            } else {
                                Toast.makeText(MainPage.this, "Unable to get current location", Toast.LENGTH_SHORT).show();
                            }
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
            float distanceInMiles = distanceInMeters * 0.000621371f; // Convert to miles
            truck.setDistance(distanceInMiles);
        }

        adapter.notifyDataSetChanged();
    }

    private void addFoodTruckMarkers() {
        if (googleMap == null) return;

        // Clear existing markers
        for (Marker marker : truckMarkers) {
            marker.remove();
        }
        truckMarkers.clear();

        // Add new markers for currently displayed trucks
        for (FoodTruck truck : foodTrucks) {
            LatLng position = new LatLng(truck.getLatitude(), truck.getLongitude());

            MarkerOptions markerOptions = new MarkerOptions()
                    .position(position)
                    .title(truck.getName())
                    .snippet(truck.getFoodType() + " • " + (truck.isOpen() ? "Open" : "Closed"))
                    .icon(BitmapDescriptorFactory.defaultMarker(
                            truck.isOpen() ? BitmapDescriptorFactory.HUE_ORANGE : BitmapDescriptorFactory.HUE_RED
                    ));

            Marker marker = googleMap.addMarker(markerOptions);
            if (marker != null) {
                marker.setTag(truck);
                truckMarkers.add(marker);
            }
        }
    }

    private void initializeFoodTruckData() {
        // Sample data - replace with your actual data source
        originalFoodTrucks.add(new FoodTruck("Delicious Tacos", "Mexican • Fast Food",
                37.7849, -122.4094, true, 4.5f, 0.3f));
        originalFoodTrucks.add(new FoodTruck("Pizza Paradise", "Italian • Pizza",
                37.7749, -122.4194, true, 4.2f, 0.7f));
        originalFoodTrucks.add(new FoodTruck("Burger Bonanza", "American • Burgers",
                37.7649, -122.4294, false, 4.8f, 1.2f));
        originalFoodTrucks.add(new FoodTruck("Sushi on Wheels", "Japanese • Sushi",
                37.7549, -122.4394, true, 4.6f, 1.8f));
        originalFoodTrucks.add(new FoodTruck("BBQ Express", "American • BBQ",
                37.7449, -122.4494, true, 4.3f, 2.1f));
        originalFoodTrucks.add(new FoodTruck("Thai Street Food", "Thai • Asian",
                37.7349, -122.4594, true, 4.4f, 2.5f));

        // Copy to display list
        foodTrucks.addAll(originalFoodTrucks);

        adapter.notifyDataSetChanged();
        addFoodTruckMarkers();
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
        if (openOnly) {
            List<FoodTruck> openTrucks = new ArrayList<>();
            for (FoodTruck truck : originalFoodTrucks) {
                if (truck.isOpen()) {
                    openTrucks.add(truck);
                }
            }
            updateDisplayedTrucks(openTrucks);
        } else {
            updateDisplayedTrucks(originalFoodTrucks);
        }
    }

    private void filterByFavorites(boolean favoritesOnly) {
        if (favoritesOnly) {
            List<FoodTruck> favoriteTrucks = new ArrayList<>();
            for (FoodTruck truck : originalFoodTrucks) {
                if (truck.isFavorite()) {
                    favoriteTrucks.add(truck);
                }
            }
            updateDisplayedTrucks(favoriteTrucks);
        } else {
            updateDisplayedTrucks(originalFoodTrucks);
        }
    }

    private void sortByDistance() {
        List<FoodTruck> sortedList = new ArrayList<>(originalFoodTrucks);
        sortedList.sort((t1, t2) -> Float.compare(t1.getDistance(), t2.getDistance()));
        updateDisplayedTrucks(sortedList);
    }

    private void resetSorting() {
        updateDisplayedTrucks(originalFoodTrucks);
    }

    private void updateDisplayedTrucks(List<FoodTruck> newList) {
        foodTrucks.clear();
        foodTrucks.addAll(newList);
        adapter.notifyDataSetChanged();
        addFoodTruckMarkers(); // Update map markers
    }

    private void scrollToTruckInList(FoodTruck truck) {
        int position = foodTrucks.indexOf(truck);
        if (position != -1) {
            recyclerViewTrucks.smoothScrollToPosition(position);

            // Expand bottom sheet to show the list
            bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                enableMyLocation();
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // MapView lifecycle methods
    @Override
    protected void onResume() {
        super.onResume();
        if (mapView != null) {
            mapView.onResume();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mapView != null) {
            mapView.onPause();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mapView != null) {
            mapView.onDestroy();
        }
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        if (mapView != null) {
            mapView.onLowMemory();
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (mapView != null) {
            mapView.onSaveInstanceState(outState);
        }
    }
}