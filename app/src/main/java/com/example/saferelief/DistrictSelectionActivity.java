package com.example.saferelief;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

public class DistrictSelectionActivity extends AppCompatActivity {

    private Button bagerhatButton;
    private Button backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_district_selection);

        bagerhatButton = findViewById(R.id.bagerhatButton);
        backButton = findViewById(R.id.backButton);

        // Only Bagerhat button works - goes directly to map
        bagerhatButton.setOnClickListener(v -> {
            Intent intent = new Intent(DistrictSelectionActivity.this, MapActivity.class);
            intent.putExtra("district", "Bagerhat");
            startActivity(intent);
        });

        // Back button
        if (backButton != null) {
            backButton.setOnClickListener(v -> finish());
        }
    }
}