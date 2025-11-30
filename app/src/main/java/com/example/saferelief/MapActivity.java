package com.example.saferelief;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class MapActivity extends AppCompatActivity {

    private static final String TAG = "MapActivity";

    private GraphView graphView;
    private Button markUserBtn, markDangerBtn, backButton;
    private Button findSafePathBtn, needHelpBtn, setDestinationBtn, clearDangerBtn;
    private TextView pathInfoText;
    private String district;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setContentView(R.layout.activity_map);
            Log.d(TAG, "Layout set successfully");

            district = getIntent().getStringExtra("district");
            Log.d(TAG, "District: " + district);

            // Initialize views
            initializeViews();

            // Setup map - only Bagerhat
            if (graphView != null) {
                graphView.setupBagerhatMap();
                Log.d(TAG, "Map setup complete");
            } else {
                Log.e(TAG, "GraphView is null!");
                Toast.makeText(this, "Error: GraphView not found", Toast.LENGTH_LONG).show();
                finish();
                return;
            }

            // Setup button listeners
            setupButtonListeners();

        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate: " + e.getMessage());
            e.printStackTrace();
            Toast.makeText(this, "Error loading map: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void initializeViews() {
        try {
            graphView = findViewById(R.id.graphView);
            markUserBtn = findViewById(R.id.markUserBtn);
            setDestinationBtn = findViewById(R.id.setDestinationBtn);
            markDangerBtn = findViewById(R.id.markDangerBtn);
            clearDangerBtn = findViewById(R.id.clearDangerBtn);
            backButton = findViewById(R.id.backButton);
            findSafePathBtn = findViewById(R.id.findSafePathBtn);
            needHelpBtn = findViewById(R.id.needHelpBtn);
            pathInfoText = findViewById(R.id.pathInfoText);

            Log.d(TAG, "All views initialized");
        } catch (Exception e) {
            Log.e(TAG, "Error initializing views: " + e.getMessage());
            throw e;
        }
    }

    private void setupButtonListeners() {
        markUserBtn.setOnClickListener(v -> showLocationDialog("Select Your Location", "USER"));

        setDestinationBtn.setOnClickListener(v -> showLocationDialog("Select Destination", "DESTINATION"));

        markDangerBtn.setOnClickListener(v -> showLocationDialog("Mark Danger Zone", "DANGER"));

        clearDangerBtn.setOnClickListener(v -> {
            graphView.clearDangerZones();
            Toast.makeText(this, "All danger zones cleared", Toast.LENGTH_SHORT).show();
        });

        findSafePathBtn.setOnClickListener(v -> {
            if (graphView.getUserLocation() == null) {
                Toast.makeText(this, "Please mark your location first!", Toast.LENGTH_LONG).show();
                return;
            }
            if (graphView.getDestination() == null) {
                Toast.makeText(this, "Please select a destination!", Toast.LENGTH_LONG).show();
                return;
            }

            graphView.calculateAndShowSafePath();
            displayPathInfo();
        });

        needHelpBtn.setOnClickListener(v -> showNeedHelpDialog());

        backButton.setOnClickListener(v -> finish());
    }

    private void showLocationDialog(String title, String action) {
        try {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle(title);

            String[] locations = new String[graphView.getNodes().size()];
            for (int i = 0; i < graphView.getNodes().size(); i++) {
                GraphView.Node node = graphView.getNodes().get(i);
                String label = node.name;
                if (node.type == GraphView.NodeType.SHELTER) {
                    label += " 🏠 (Shelter)";
                } else if (node.type == GraphView.NodeType.HOSPITAL) {
                    label += " 🏥 (Hospital)";
                }
                locations[i] = label;
            }

            builder.setItems(locations, (dialog, which) -> {
                String selectedLocation = graphView.getNodes().get(which).name;

                switch (action) {
                    case "USER":
                        graphView.setUserLocation(selectedLocation);
                        Toast.makeText(this, "✓ Your location: " + selectedLocation,
                                Toast.LENGTH_SHORT).show();
                        break;
                    case "DESTINATION":
                        graphView.setDestination(selectedLocation);
                        Toast.makeText(this, "✓ Destination: " + selectedLocation,
                                Toast.LENGTH_SHORT).show();
                        break;
                    case "DANGER":
                        graphView.markDangerZone(selectedLocation);
                        Toast.makeText(this, "⚠️ Danger zone: " + selectedLocation,
                                Toast.LENGTH_SHORT).show();
                        break;
                }
            });

            builder.show();
        } catch (Exception e) {
            Log.e(TAG, "Error showing location dialog: " + e.getMessage());
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void displayPathInfo() {
        try {
            GraphView.PathResult pathResult = graphView.getSafePath();

            if (pathResult == null || pathResult.path.isEmpty()) {
                pathInfoText.setText("❌ No safe path found! Try removing some danger zones or choose different destination.");
                pathInfoText.setVisibility(View.VISIBLE);
                pathInfoText.setBackgroundColor(0xFFFFCDD2);
                return;
            }

            StringBuilder info = new StringBuilder();
            info.append("✅ SAFE ROUTE FOUND\n\n");

            info.append("📍 From: ").append(graphView.getUserLocation().name).append("\n");
            info.append("🎯 To: ").append(graphView.getDestination().name).append("\n\n");

            info.append(String.format("📏 Total Distance: %.1f km\n", pathResult.totalDistance));

            if (pathResult.nearestShelter != null) {
                info.append(String.format("🏠 Nearest Shelter: %s (%.1f km)\n\n",
                        pathResult.nearestShelter.name, pathResult.distanceToShelter));
            }

            info.append("🛣️ Route: ");
            for (int i = 0; i < pathResult.path.size(); i++) {
                info.append(pathResult.path.get(i).name);
                if (i < pathResult.path.size() - 1) {
                    info.append(" → ");
                }
            }

            pathInfoText.setText(info.toString());
            pathInfoText.setVisibility(View.VISIBLE);
            pathInfoText.setBackgroundColor(0xFFC8E6C9);

            Toast.makeText(this, "✓ Follow the blue line on map!", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Log.e(TAG, "Error displaying path info: " + e.getMessage());
            Toast.makeText(this, "Error displaying path", Toast.LENGTH_SHORT).show();
        }
    }

    private void showNeedHelpDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("🆘 Need Help?");

        String[] options = {
                "📞 Send Emergency SOS",
                "📦 Request Supplies",
                "👥 Contact Volunteers"
        };

        builder.setItems(options, (dialog, which) -> {
            switch (which) {
                case 0:
                    sendEmergencySOS();
                    break;
                case 1:
                    showSupplyRequestDialog();
                    break;
                case 2:
                    connectToVolunteers();
                    break;
            }
        });

        builder.show();
    }

    private void sendEmergencySOS() {
        try {
            GraphView.Node userLoc = graphView.getUserLocation();
            GraphView.PathResult pathResult = graphView.getSafePath();

            String location = userLoc != null ? userLoc.name : "Unknown";
            String shelter = "Unknown";
            String shelterDistance = "N/A";

            if (pathResult != null && pathResult.nearestShelter != null) {
                shelter = pathResult.nearestShelter.name;
                shelterDistance = String.format("%.1f km", pathResult.distanceToShelter);
            }

            String message = "🆘 EMERGENCY ALERT 🆘\n\n";
            message += "📍 Location: " + location + "\n";
            message += "🗺️ District: Bagerhat\n";
            message += "🏠 Nearest Shelter: " + shelter + "\n";
            message += "📏 Distance: " + shelterDistance + "\n\n";
            message += "⚠️ IMMEDIATE ASSISTANCE REQUIRED!\n";
            message += "Please send help as soon as possible.";

            // Launch SMS Activity
            Intent intent = new Intent(this, SMSMessageActivity.class);
            intent.putExtra("message", message);
            intent.putExtra("messageType", "SOS");
            intent.putExtra("userLocation", location);
            intent.putExtra("nearestShelter", shelter);
            intent.putExtra("district", "Bagerhat");
            startActivity(intent);

        } catch (Exception e) {
            Log.e(TAG, "Error sending SOS: " + e.getMessage());
            Toast.makeText(this, "Error sending SOS", Toast.LENGTH_SHORT).show();
        }
    }

    private void showSupplyRequestDialog() {
        final String[] supplies = {
                "🍞 Food", "💧 Water", "💊 Medicine", "👕 Clothing",
                "🛏️ Blankets", "🏥 First Aid Kit", "🔦 Flashlight", "🔋 Batteries",
                "📱 Phone Charger", "🧼 Hygiene Items"
        };

        final boolean[] checkedItems = new boolean[supplies.length];

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("📦 Request Supplies");

        builder.setMultiChoiceItems(supplies, checkedItems,
                (dialog, which, isChecked) -> checkedItems[which] = isChecked);

        builder.setPositiveButton("Send Request", (dialog, id) -> {
            try {
                StringBuilder requestedSupplies = new StringBuilder();
                requestedSupplies.append("📦 SUPPLY REQUEST 📦\n\n");

                GraphView.Node userLoc = graphView.getUserLocation();
                String location = userLoc != null ? userLoc.name : "Unknown";

                requestedSupplies.append("📍 Location: ").append(location).append("\n");
                requestedSupplies.append("🗺️ District: Bagerhat\n\n");
                requestedSupplies.append("Requested Items:\n");

                int count = 0;
                for (int i = 0; i < supplies.length; i++) {
                    if (checkedItems[i]) {
                        count++;
                        requestedSupplies.append("✓ ").append(supplies[i]).append("\n");
                    }
                }

                if (count == 0) {
                    Toast.makeText(this, "Please select at least one item", Toast.LENGTH_SHORT).show();
                    return;
                }

                requestedSupplies.append("\n⚠️ Please deliver as soon as possible.");

                // Get nearest shelter info
                GraphView.PathResult pathResult = graphView.getSafePath();
                String shelter = "Unknown";
                if (pathResult != null && pathResult.nearestShelter != null) {
                    shelter = pathResult.nearestShelter.name;
                }

                // Launch SMS Activity
                Intent intent = new Intent(this, SMSMessageActivity.class);
                intent.putExtra("message", requestedSupplies.toString());
                intent.putExtra("messageType", "SUPPLY_REQUEST");
                intent.putExtra("userLocation", location);
                intent.putExtra("nearestShelter", shelter);
                intent.putExtra("district", "Bagerhat");
                startActivity(intent);

            } catch (Exception e) {
                Log.e(TAG, "Error sending supply request: " + e.getMessage());
                Toast.makeText(this, "Error sending request", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void connectToVolunteers() {
        try {
            GraphView.Node userLoc = graphView.getUserLocation();
            String location = userLoc != null ? userLoc.name : "Unknown";

            // Get nearest shelter info
            GraphView.PathResult pathResult = graphView.getSafePath();
            String shelter = "Unknown";
            if (pathResult != null && pathResult.nearestShelter != null) {
                shelter = pathResult.nearestShelter.name;
            }

            String message = "👥 VOLUNTEER CONNECTION REQUEST\n\n";
            message += "📍 Location: " + location + "\n";
            message += "🗺️ District: Bagerhat\n";
            message += "🏠 Nearest Shelter: " + shelter + "\n\n";
            message += "Looking for volunteer assistance.\n";
            message += "Please respond if available.";

            // Launch SMS Activity
            Intent intent = new Intent(this, SMSMessageActivity.class);
            intent.putExtra("message", message);
            intent.putExtra("messageType", "VOLUNTEER_CONNECT");
            intent.putExtra("userLocation", location);
            intent.putExtra("nearestShelter", shelter);
            intent.putExtra("district", "Bagerhat");
            startActivity(intent);

        } catch (Exception e) {
            Log.e(TAG, "Error connecting to volunteers: " + e.getMessage());
            Toast.makeText(this, "Error connecting to volunteers", Toast.LENGTH_SHORT).show();
        }
    }
}