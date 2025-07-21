package ca.streeteats.innovators.smartfoodtrucktracker.fragments.owner;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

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

    private static final String MAP_VIEW_BUNDLE_KEY = "MapViewBundleKey";

    private FirebaseFirestore db;
    private String uid;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_owner_location, container, false);
        mapView = view.findViewById(R.id.mapView);
        Button btnUpdate = view.findViewById(R.id.btnUpdateLocation);

        // MapView setup
        Bundle mapViewBundle = (savedInstanceState != null) ? savedInstanceState.getBundle(MAP_VIEW_BUNDLE_KEY) : null;
        mapView.onCreate(mapViewBundle);
        mapView.getMapAsync(this);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());
        db = FirebaseFirestore.getInstance();
        uid = FirebaseAuth.getInstance().getUid();

        btnUpdate.setOnClickListener(v -> {
            if (currentLatLng != null) {
                db.collection("trucks").document(uid)
                        .update("latitude", currentLatLng.latitude,
                                "longitude", currentLatLng.longitude)
                        .addOnSuccessListener(unused -> Toast.makeText(getContext(), "Location updated!", Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to update: " + e.getMessage(), Toast.LENGTH_SHORT).show());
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
                        // fallback to current device location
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

        googleMap.clear(); // Remove any existing marker
        truckMarker = googleMap.addMarker(new MarkerOptions()
                .position(latLng)
                .title("Drag to update location")
                .draggable(true));

        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15));

        googleMap.setOnMarkerDragListener(new GoogleMap.OnMarkerDragListener() {
            @Override
            public void onMarkerDragStart(@NonNull Marker marker) {}

            @Override
            public void onMarkerDrag(@NonNull Marker marker) {}

            @Override
            public void onMarkerDragEnd(@NonNull Marker marker) {
                currentLatLng = marker.getPosition();
                Toast.makeText(getContext(), "New location selected", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // MapView lifecycle
    @Override public void onResume() { super.onResume(); mapView.onResume(); }
    @Override public void onPause() { super.onPause(); mapView.onPause(); }
    @Override public void onDestroy() { super.onDestroy(); mapView.onDestroy(); }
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
