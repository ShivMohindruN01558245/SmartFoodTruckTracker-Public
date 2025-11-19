package ca.streeteats.innovators.smartfoodtrucktracker.fragments.owner;

import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

import ca.streeteats.innovators.smartfoodtrucktracker.R;

public class TruckReadingsFragment extends Fragment {

    private static final String TAG = "TruckReadings";

    private TextView fingerprintStatus, fingerprintDetail, fingerprintTime;
    private TextView proximityStatus, proximityDetail, proximityTime;
    private TextView lightStatus, lightDetail, lightTime;

    private FirebaseFirestore db;
    private ListenerRegistration readingsListener;
    private ListenerRegistration fingerprintListener;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_truck_readings, container, false);
        Log.d(TAG, "=== TruckReadingsFragment Created ===");
        initializeViews(view);
        setupFirestore();
        return view;
    }

    private void initializeViews(View view) {
        fingerprintStatus = view.findViewById(R.id.fingerprint_status);
        fingerprintDetail = view.findViewById(R.id.fingerprint_detail);
        fingerprintTime   = view.findViewById(R.id.fingerprint_time);

        proximityStatus = view.findViewById(R.id.proximity_status);
        proximityDetail = view.findViewById(R.id.proximity_detail);
        proximityTime   = view.findViewById(R.id.proximity_time);

        lightStatus = view.findViewById(R.id.light_status);
        lightDetail = view.findViewById(R.id.light_detail);
        lightTime   = view.findViewById(R.id.light_time);

        Log.d(TAG, "✅ All views initialized");
    }

    private void setupFirestore() {
        try {
            db = FirebaseFirestore.getInstance();
            Log.d(TAG, "✅ Firestore initialized");

            setupFingerprintListener();
            setupReadingsListener();

        } catch (Exception e) {
            Log.e(TAG, "Error setting up Firestore", e);
            Toast.makeText(getContext(), "Firestore setup failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void setupFingerprintListener() {
        CollectionReference fingerprintRef = db.collection("devices")
                .document("pi-smart-truck")
                .collection("fingerprint-read");

        Log.d(TAG, "Setting up fingerprint listener...");

        // Listen for real-time updates, ordered by timestamp (newest first)
        fingerprintListener = fingerprintRef
                .orderBy("iso", Query.Direction.DESCENDING)
                .limit(1)
                .addSnapshotListener((querySnapshot, error) -> {
                    if (error != null) {
                        Log.e(TAG, "❌ Fingerprint listener error", error);
                        if (getContext() != null) {
                            Toast.makeText(getContext(), "Fingerprint error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                        fingerprintStatus.setText("Error");
                        fingerprintDetail.setText("Failed to load data");
                        return;
                    }

                    if (querySnapshot == null || querySnapshot.isEmpty()) {
                        Log.d(TAG, "No fingerprint data available");
                        setFingerprintEmpty();
                        return;
                    }

                    Log.d(TAG, "🔥 Fingerprint data received: " + querySnapshot.size() + " documents");

                    DocumentSnapshot doc = querySnapshot.getDocuments().get(0);
                    Log.d(TAG, "Latest fingerprint doc ID: " + doc.getId());

                    String type = doc.getString("type");
                    Long fingerId = doc.getLong("finger_id");
                    Long confidence = doc.getLong("confidence");
                    String status = doc.getString("status");
                    String iso = doc.getString("iso");

                    Log.d(TAG, "Fingerprint - type: " + type + ", status: " + status + ", fingerId: " + fingerId);

                    updateFingerprintUI(type, fingerId, confidence, status, iso);
                });
    }

    private void setupReadingsListener() {
        CollectionReference readingsRef = db.collection("devices")
                .document("pi-smart-truck")
                .collection("readings");

        Log.d(TAG, "Setting up readings listener...");

        // Listen for real-time updates, ordered by timestamp (newest first)
        readingsListener = readingsRef
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(1)
                .addSnapshotListener((querySnapshot, error) -> {
                    if (error != null) {
                        Log.e(TAG, "❌ Readings listener error", error);
                        if (getContext() != null) {
                            Toast.makeText(getContext(), "Readings error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                        setProximityError();
                        setLightError();
                        return;
                    }

                    if (querySnapshot == null || querySnapshot.isEmpty()) {
                        Log.d(TAG, "No readings data available");
                        setProximityEmpty();
                        setLightEmpty();
                        return;
                    }

                    Log.d(TAG, "🔥 Readings data received: " + querySnapshot.size() + " documents");

                    DocumentSnapshot doc = querySnapshot.getDocuments().get(0);
                    Log.d(TAG, "Latest reading doc ID: " + doc.getId());

                    String timestamp = doc.getString("timestamp");
                    Log.d(TAG, "Timestamp: " + timestamp);

                    // Get vl6180x sensor data for proximity (range_mm)
                    Map<String, Object> vl6180x = (Map<String, Object>) doc.get("vl6180x");
                    Long rangeMm = null;

                    if (vl6180x != null) {
                        rangeMm = getLongFromMap(vl6180x, "range_mm");
                        Log.d(TAG, "VL6180x range_mm: " + rangeMm);
                    } else {
                        Log.w(TAG, "No vl6180x sensor data");
                    }

                    // Get vcnl4040 sensor data for light
                    Map<String, Object> vcnl4040 = (Map<String, Object>) doc.get("vcnl4040");
                    Long alsLux = null;

                    if (vcnl4040 != null) {
                        alsLux = getLongFromMap(vcnl4040, "als_lux");
                        Log.d(TAG, "VCNL4040 als_lux: " + alsLux);
                    } else {
                        Log.w(TAG, "No vcnl4040 sensor data");
                    }

                    updateProximityUI(rangeMm, timestamp);
                    updateLightUI(alsLux, timestamp);
                });
    }

    // Helper method to safely get Long from Map
    private Long getLongFromMap(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) return null;

        if (value instanceof Long) {
            return (Long) value;
        } else if (value instanceof Number) {
            return ((Number) value).longValue();
        } else if (value instanceof String) {
            try {
                return Long.parseLong((String) value);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    // ---------- UI helpers ----------

    private void updateFingerprintUI(String type, Long fingerId, Long confidence, String status, String iso) {
        Log.d(TAG, "🎨 Updating fingerprint UI...");

        boolean unlocked = "match".equalsIgnoreCase(nullToEmpty(type))
                && "ok".equalsIgnoreCase(nullToEmpty(status));

        if (unlocked) {
            fingerprintStatus.setText("🔓 Unlocked");
            fingerprintStatus.setTextColor(Color.parseColor("#2E7D32"));
        } else {
            fingerprintStatus.setText("🔒 Locked");
            fingerprintStatus.setTextColor(Color.parseColor("#C62828"));
        }

        StringBuilder detail = new StringBuilder();
        if (fingerId != null) detail.append("Finger ID: ").append(fingerId);
        if (confidence != null) {
            if (detail.length() > 0) detail.append(" • ");
            detail.append("Confidence: ").append(confidence);
        }
        fingerprintDetail.setText(detail.length() == 0 ? "No additional data" : detail.toString());

        if (!TextUtils.isEmpty(iso)) {
            fingerprintTime.setText("Last reading: " + formatTimestampFlexible(iso));
        } else {
            fingerprintTime.setText("");
        }

        Log.d(TAG, "✅ Fingerprint UI updated successfully");
    }

    private void updateProximityUI(Long rangeMm, String timestamp) {
        Log.d(TAG, "🎨 Updating proximity UI...");

        if (rangeMm != null) {
            // Lower range_mm values mean closer object (customer present)
            // Typical detection range is 0-255mm
            if (rangeMm < 100) {
                proximityStatus.setText("👤 Customer Present");
                proximityStatus.setTextColor(Color.parseColor("#1D503A"));
            } else {
                proximityStatus.setText("No Customer");
                proximityStatus.setTextColor(Color.parseColor("#666666"));
            }
            proximityDetail.setText("Distance: " + rangeMm + " mm");
        } else {
            proximityStatus.setText("No Data");
            proximityStatus.setTextColor(Color.parseColor("#666666"));
            proximityDetail.setText("Distance: —");
        }

        if (!TextUtils.isEmpty(timestamp)) {
            proximityTime.setText("Last reading: " + formatTimestampFlexible(timestamp));
        } else {
            proximityTime.setText("");
        }

        Log.d(TAG, "✅ Proximity UI updated successfully");
    }

    private void updateLightUI(Long alsLux, String timestamp) {
        Log.d(TAG, "🎨 Updating light UI...");

        if (alsLux != null) {
            if (alsLux > 100) {
                lightStatus.setText("💡 Activity Detected");
                lightStatus.setTextColor(Color.parseColor("#F57C00"));
            } else {
                lightStatus.setText("Low Light");
                lightStatus.setTextColor(Color.parseColor("#666666"));
            }
            lightDetail.setText("Light level: " + alsLux + " lux");
        } else {
            lightStatus.setText("No Data");
            lightStatus.setTextColor(Color.parseColor("#666666"));
            lightDetail.setText("Light level: —");
        }

        if (!TextUtils.isEmpty(timestamp)) {
            lightTime.setText("Last reading: " + formatTimestampFlexible(timestamp));
        } else {
            lightTime.setText("");
        }

        Log.d(TAG, "✅ Light UI updated successfully");
    }

    private void setFingerprintEmpty() {
        fingerprintStatus.setText("—");
        fingerprintStatus.setTextColor(Color.parseColor("#666666"));
        fingerprintDetail.setText("No fingerprint events yet");
        fingerprintTime.setText("");
    }

    private void setProximityEmpty() {
        proximityStatus.setText("—");
        proximityStatus.setTextColor(Color.parseColor("#666666"));
        proximityDetail.setText("No proximity data");
        proximityTime.setText("");
    }

    private void setLightEmpty() {
        lightStatus.setText("—");
        lightStatus.setTextColor(Color.parseColor("#666666"));
        lightDetail.setText("No light data");
        lightTime.setText("");
    }

    private void setProximityError() {
        proximityStatus.setText("Error");
        proximityDetail.setText("Failed to load data");
        proximityTime.setText("");
    }

    private void setLightError() {
        lightStatus.setText("Error");
        lightDetail.setText("Failed to load data");
        lightTime.setText("");
    }

    // ---------- Helper methods ----------

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    private String formatTimestampFlexible(String input) {
        if (TextUtils.isEmpty(input)) return "";

        // Try parsing as epoch timestamp
        if (input.matches("^\\d+$")) {
            try {
                long epoch = Long.parseLong(input);
                if (input.length() <= 10) epoch *= 1000L;
                return outFmt().format(new Date(epoch));
            } catch (Exception e) {
                Log.w(TAG, "Epoch parse failed: " + input, e);
                return input;
            }
        }

        // Try ISO8601: "2025-11-19T17:13:14Z"
        try {
            SimpleDateFormat isoFmt = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
            isoFmt.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date d = isoFmt.parse(input);
            if (d != null) {
                return outFmt().format(d);
            }
        } catch (ParseException ignored) { }

        // Try without Z
        try {
            SimpleDateFormat simpleFmt = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);
            Date d = simpleFmt.parse(input);
            if (d != null) return outFmt().format(d);
        } catch (ParseException ignored) { }

        Log.w(TAG, "Unrecognized timestamp format: " + input);
        return input;
    }

    private SimpleDateFormat outFmt() {
        return new SimpleDateFormat("MMM dd, HH:mm:ss", Locale.getDefault());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        // Remove Firestore listeners
        if (readingsListener != null) {
            readingsListener.remove();
            Log.d(TAG, "Readings listener removed");
        }
        if (fingerprintListener != null) {
            fingerprintListener.remove();
            Log.d(TAG, "Fingerprint listener removed");
        }

        Log.d(TAG, "Fragment destroyed, listeners removed");
    }
}