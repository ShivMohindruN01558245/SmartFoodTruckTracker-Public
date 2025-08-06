package ca.streeteats.innovators.smartfoodtrucktracker.fragments.owner;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Switch;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.*;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

import ca.streeteats.innovators.smartfoodtrucktracker.R;
import ca.streeteats.innovators.smartfoodtrucktracker.models.DirectionsFetcher;

public class LocationFragment extends Fragment implements OnMapReadyCallback {

    private MapView mapView;
    private GoogleMap googleMap;
    private FusedLocationProviderClient fusedLocationClient;
    private LatLng currentLatLng;
    private Marker truckMarker;

    private static final String MAP_VIEW_BUNDLE_KEY = "MapViewBundleKey";
    private static final long SIMULATION_INTERVAL = 2250;

    private FirebaseFirestore db;
    private String uid;

    private List<LatLng> roadPath = new ArrayList<>();
    private int roadIndex = 0;

    private boolean simulateMovement = false;
    private Handler handler = new Handler(Looper.getMainLooper());

    private Switch simulateSwitch;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_owner_location, container, false);

        mapView = view.findViewById(R.id.mapView);
        Button btnUpdate = view.findViewById(R.id.btnUpdateLocation);
        simulateSwitch = view.findViewById(R.id.switchSimulate); // Must be added to XML layout

        Bundle mapViewBundle = (savedInstanceState != null) ? savedInstanceState.getBundle(MAP_VIEW_BUNDLE_KEY) : null;
        mapView.onCreate(mapViewBundle);
        mapView.getMapAsync(this);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());
        db = FirebaseFirestore.getInstance();
        uid = FirebaseAuth.getInstance().getUid();

        btnUpdate.setOnClickListener(v -> {
            simulateMovement = false;
            simulateSwitch.setChecked(false);
            if (currentLatLng != null) {
                db.collection("trucks").document(uid)
                        .update("latitude", currentLatLng.latitude, "longitude", currentLatLng.longitude)
                        .addOnSuccessListener(unused -> Toast.makeText(getContext(), "Location updated!", Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to update: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });

        simulateSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (currentLatLng == null) {
                simulateSwitch.setChecked(false);
                Toast.makeText(getContext(), "Location not loaded yet!", Toast.LENGTH_SHORT).show();
                return;
            }

            simulateMovement = isChecked;

            if (simulateMovement) {
                LatLng endPoint = new LatLng(currentLatLng.latitude + 0.005, currentLatLng.longitude + 0.005); // Customize
                generateRoadPath(currentLatLng, endPoint);
            } else {
                handler.removeCallbacksAndMessages(null); // Stop simulation if switch turned OFF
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

        generateRoadPath();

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

    private void generateRoadPath() {
    }

    private void placeDraggableMarker(LatLng latLng) {
        if (googleMap == null) return;

        googleMap.clear();
        truckMarker = googleMap.addMarker(new MarkerOptions()
                .position(latLng)
                .title("Truck Location")
                .draggable(true));

        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 16));

        googleMap.setOnMarkerDragListener(new GoogleMap.OnMarkerDragListener() {
            @Override public void onMarkerDragStart(@NonNull Marker marker) {}
            @Override public void onMarkerDrag(@NonNull Marker marker) {}
            @Override
            public void onMarkerDragEnd(@NonNull Marker marker) {
                currentLatLng = marker.getPosition();
                simulateMovement = false;
                simulateSwitch.setChecked(false);
                Toast.makeText(getContext(), "New location selected", Toast.LENGTH_SHORT).show();
            }

        }
        );
    }

    private void startSimulation() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!simulateMovement || googleMap == null || roadPath.isEmpty()) return;

                currentLatLng = roadPath.get(roadIndex);
                truckMarker.setPosition(currentLatLng);
                googleMap.animateCamera(CameraUpdateFactory.newLatLng(currentLatLng));

                db.collection("trucks").document(uid)
                        .update("latitude", currentLatLng.latitude, "longitude", currentLatLng.longitude);

                roadIndex = (roadIndex + 1) % roadPath.size();
                handler.postDelayed(this, SIMULATION_INTERVAL);
            }
        }, SIMULATION_INTERVAL);
    }


    private void generateRoadPath(LatLng start, LatLng end) {
        new Thread(() -> {
            List<LatLng> path = DirectionsFetcher.getDirectionsPath(start, end, getString(R.string.google_maps_key));
            requireActivity().runOnUiThread(() -> {
                if (!path.isEmpty()) {
                    roadPath.clear();
                    roadPath.addAll(path);
                    roadIndex = 0;
                    startSimulation(); // Only if simulateMovement is true
                } else {
                    Toast.makeText(getContext(), "Failed to load directions", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }


    @Override public void onResume() { super.onResume(); mapView.onResume(); }
    @Override public void onPause() { super.onPause(); mapView.onPause(); handler.removeCallbacksAndMessages(null); }
    @Override public void onDestroy() { super.onDestroy(); mapView.onDestroy(); handler.removeCallbacksAndMessages(null); }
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
