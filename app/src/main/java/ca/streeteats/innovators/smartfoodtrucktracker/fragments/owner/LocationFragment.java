package ca.streeteats.innovators.smartfoodtrucktracker.fragments.owner;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.*;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;

import ca.streeteats.innovators.smartfoodtrucktracker.R;

public class LocationFragment extends Fragment implements OnMapReadyCallback {

    private MapView mapView;
    private GoogleMap googleMap;
    private FusedLocationProviderClient fusedLocationClient;
    private LatLng currentLatLng;
    private Marker truckMarker;

    private Switch simulateSwitch;
    private boolean isSimulating = false;
    private Handler simulationHandler = new Handler();
    private Runnable simulationRunnable;

    private static final String MAP_VIEW_BUNDLE_KEY = "MapViewBundleKey";

    private FirebaseFirestore db;
    private String uid;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_owner_location, container, false);

        mapView = view.findViewById(R.id.mapView);
        Button btnUpdate = view.findViewById(R.id.btnUpdateLocation);
        simulateSwitch = view.findViewById(R.id.switch_simulate);

        // MapView setup
        Bundle mapViewBundle = (savedInstanceState != null) ? savedInstanceState.getBundle(MAP_VIEW_BUNDLE_KEY) : null;
        mapView.onCreate(mapViewBundle);
        mapView.getMapAsync(this);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());
        db = FirebaseFirestore.getInstance();
        uid = FirebaseAuth.getInstance().getUid();

        // Manual update
        btnUpdate.setOnClickListener(v -> {
            if (currentLatLng != null) {
                updateLocationInFirestore(currentLatLng);
            }
        });

        // Toggle simulation
        simulateSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            isSimulating = isChecked;
            if (isChecked) {
                startSimulation();
                Toast.makeText(getContext(), "Simulation started", Toast.LENGTH_SHORT).show();
            } else {
                stopSimulation();
                Toast.makeText(getContext(), "Simulation stopped", Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }

    @Override
    public void onMapReady(@NonNull GoogleMap gMap) {
        googleMap = gMap;

        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(requireActivity(), new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
            return;
        }

        googleMap.setMyLocationEnabled(true);

        // Load truck location from Firestore
        db.collection("trucks").document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        double lat = doc.getDouble("latitude");
                        double lng = doc.getDouble("longitude");
                        currentLatLng = new LatLng(lat, lng);
                        placeDraggableMarker(currentLatLng);
                    } else {
                        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
                            if (location != null) {
                                currentLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                                placeDraggableMarker(currentLatLng);
                            }
                        });
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to load truck location", Toast.LENGTH_SHORT).show());
    }

    private void placeDraggableMarker(LatLng latLng) {
        if (googleMap == null) return;

        googleMap.clear();
        truckMarker = googleMap.addMarker(new MarkerOptions()
                .position(latLng)
                .title("Drag to update location")
                .draggable(true));

        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15));

        googleMap.setOnMarkerDragListener(new GoogleMap.OnMarkerDragListener() {
            @Override public void onMarkerDragStart(@NonNull Marker marker) {}
            @Override public void onMarkerDrag(@NonNull Marker marker) {}

            @Override
            public void onMarkerDragEnd(@NonNull Marker marker) {
                currentLatLng = marker.getPosition();
                Toast.makeText(getContext(), "New location selected", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateLocationInFirestore(LatLng latLng) {
        db.collection("trucks").document(uid)
                .update("latitude", latLng.latitude,
                        "longitude", latLng.longitude)
                .addOnSuccessListener(unused -> Toast.makeText(getContext(), "Location updated!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to update: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void startSimulation() {
        simulationRunnable = new Runnable() {
            @Override
            public void run() {
                if (truckMarker != null && isSimulating) {
                    LatLng oldPos = truckMarker.getPosition();
                    LatLng newPos = new LatLng(oldPos.latitude + 0.0001, oldPos.longitude + 0.0001);
                    truckMarker.setPosition(newPos);
                    googleMap.animateCamera(CameraUpdateFactory.newLatLng(newPos));
                    currentLatLng = newPos;
                    updateLocationInFirestore(newPos);
                    simulationHandler.postDelayed(this, 3000); // every 3 seconds
                }
            }
        };
        simulationHandler.post(simulationRunnable);
    }

    private void stopSimulation() {
        simulationHandler.removeCallbacks(simulationRunnable);
    }

    // MapView lifecycle
    @Override public void onResume() { super.onResume(); mapView.onResume(); }
    @Override public void onPause() { super.onPause(); mapView.onPause(); stopSimulation(); }
    @Override public void onDestroy() { super.onDestroy(); mapView.onDestroy(); stopSimulation(); }
    @Override public void onLowMemory() { super.onLowMemory(); mapView.onLowMemory(); }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        Bundle mapViewBundle = outState.getBundle(MAP_VIEW_BUNDLE_KEY);
        if (mapViewBundle == null) {
            mapViewBundle = new Bundle();
            outState.putBundle(MAP_VIEW_BUNDLE_KEY, mapViewBundle);
        }
        mapView.onSaveInstanceState(mapViewBundle);
    }
}
