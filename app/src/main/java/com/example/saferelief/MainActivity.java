package com.example.saferelief;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Button goToMapButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        goToMapButton = findViewById(R.id.goToMapButton);

        // Navigate to MapActivity on button click
        goToMapButton.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, DistrictSelectionActivity.class);
            startActivity(intent);
        });

    }

}
