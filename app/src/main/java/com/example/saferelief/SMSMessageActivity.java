package com.example.saferelief;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import java.util.ArrayList;

public class SMSMessageActivity extends AppCompatActivity {

    private static final int SMS_PERMISSION_CODE = 101;

    private EditText phoneNumberInput;
    private EditText messageInput;
    private Button sendSOSButton;
    private Button backButton;

    private String userLocation;
    private String nearestShelter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sms_message);

        // Initialize views
        phoneNumberInput = findViewById(R.id.phoneNumberInput);
        messageInput = findViewById(R.id.messageInput);
        sendSOSButton = findViewById(R.id.sendSOSButton);
        backButton = findViewById(R.id.backButton);

        // Get data from intent
        userLocation = getIntent().getStringExtra("userLocation");
        nearestShelter = getIntent().getStringExtra("nearestShelter");
        String presetMessage = getIntent().getStringExtra("message");
        String messageType = getIntent().getStringExtra("messageType");

        // Set message - use preset if available, otherwise default
        String defaultMessage;
        if (presetMessage != null && !presetMessage.isEmpty()) {
            defaultMessage = presetMessage;
        } else {
            defaultMessage = "🆘 EMERGENCY SOS 🆘\n\n" +
                    "I need immediate help!\n" +
                    "Current Location: " + (userLocation != null ? userLocation : "Unknown") + "\n" +
                    "Nearest Shelter: " + (nearestShelter != null ? nearestShelter : "Unknown") + "\n\n" +
                    "Please send help urgently!";
        }

        messageInput.setText(defaultMessage);

        // Send SOS button click
        sendSOSButton.setOnClickListener(v -> {
            String phoneNumber = phoneNumberInput.getText().toString().trim();
            String message = messageInput.getText().toString().trim();

            if (phoneNumber.isEmpty()) {
                Toast.makeText(this, "Please enter a phone number", Toast.LENGTH_SHORT).show();
                return;
            }

            if (message.isEmpty()) {
                Toast.makeText(this, "Message cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }

            // Check and request SMS permission
            if (checkSMSPermission()) {
                sendSMS(phoneNumber, message);
            } else {
                requestSMSPermission();
            }
        });

        // Back button
        backButton.setOnClickListener(v -> finish());
    }

    private boolean checkSMSPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void requestSMSPermission() {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.SEND_SMS},
                SMS_PERMISSION_CODE);
    }

    private void sendSMS(String phoneNumber, String message) {
        try {
            // Double check permission before sending
            if (!checkSMSPermission()) {
                Toast.makeText(this, "SMS Permission not granted. Please allow SMS permission.",
                        Toast.LENGTH_LONG).show();
                requestSMSPermission();
                return;
            }

            SmsManager smsManager = SmsManager.getDefault();

            // For dual SIM devices (Android 5.1+), you can specify SIM
            // SmsManager smsManager = SmsManager.getSmsManagerForSubscriptionId(subscriptionId);

            // If message is too long, divide it into multiple parts
            if (message.length() > 160) {
                ArrayList<String> parts = smsManager.divideMessage(message);
                smsManager.sendMultipartTextMessage(
                        phoneNumber,
                        null,
                        parts,
                        null,
                        null
                );
            } else {
                smsManager.sendTextMessage(phoneNumber, null, message, null, null);
            }

            Toast.makeText(this, "✅ SOS message sent successfully!\n(Check your SMS balance)",
                    Toast.LENGTH_LONG).show();

            // Optional: Close activity after sending
            // finish();

        } catch (SecurityException e) {
            Toast.makeText(this, "⚠️ Permission denied. Please grant SMS permission in Settings.",
                    Toast.LENGTH_LONG).show();
            e.printStackTrace();
        } catch (Exception e) {
            Toast.makeText(this, "❌ Failed to send SOS: " + e.getMessage() +
                            "\n\n💡 Check if you have SMS balance!",
                    Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == SMS_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "SMS Permission granted. Please try again.",
                        Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "SMS Permission denied. Cannot send messages.",
                        Toast.LENGTH_LONG).show();
            }
        }
    }
}
