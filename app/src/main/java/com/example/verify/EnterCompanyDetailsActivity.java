package com.example.verify;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.*;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;

public class EnterCompanyDetailsActivity extends AppCompatActivity {

    EditText etCompanyName, etLatitude, etLongitude, etMobile, etEmail, etAddress,
            etPunchInTime, etPunchOutTime, etGraceTimeMinutes;
    Button btnSubmitCompany;
    FusedLocationProviderClient fusedLocationClient;

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_enter_company_details);

        etCompanyName = findViewById(R.id.etCompanyName);
        etLatitude = findViewById(R.id.etLatitude);
        etLongitude = findViewById(R.id.etLongitude);
        etMobile = findViewById(R.id.etMobile);
        etEmail = findViewById(R.id.etEmail);
        etAddress = findViewById(R.id.etAddress);
        etPunchInTime = findViewById(R.id.etPunchInTime);
        etPunchOutTime = findViewById(R.id.etPunchOutTime);
        etGraceTimeMinutes = findViewById(R.id.etGraceTimeMinutes);

        btnSubmitCompany = findViewById(R.id.btnSubmitCompany);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Request location permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            getCurrentLocation();
        }

        btnSubmitCompany.setOnClickListener(v -> submitCompany());
    }

    private void getCurrentLocation() {
        LocationRequest locationRequest = LocationRequest.create();
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        locationRequest.setInterval(1000);
        locationRequest.setFastestInterval(500);
        locationRequest.setNumUpdates(1);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Location permission not granted", Toast.LENGTH_SHORT).show();
            return;
        }

        fusedLocationClient.requestLocationUpdates(locationRequest, new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                Location location = locationResult.getLastLocation();
                if (location != null) {
                    etLatitude.setText(String.valueOf(location.getLatitude()));
                    etLongitude.setText(String.valueOf(location.getLongitude()));
                } else {
                    Toast.makeText(EnterCompanyDetailsActivity.this, "Unable to get location", Toast.LENGTH_SHORT).show();
                }
            }
        }, getMainLooper());
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE &&
                grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            getCurrentLocation();
        } else {
            Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
        }
    }

    private void submitCompany() {
        String name = etCompanyName.getText().toString().trim();
        String latStr = etLatitude.getText().toString().trim();
        String lonStr = etLongitude.getText().toString().trim();
        String mobile = etMobile.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String punchIn = etPunchInTime.getText().toString().trim(); // format: HH:mm:ss
        String punchOut = etPunchOutTime.getText().toString().trim(); // format: HH:mm:ss
        String graceStr = etGraceTimeMinutes.getText().toString().trim();

        if (name.isEmpty() || latStr.isEmpty() || lonStr.isEmpty() ||
                mobile.isEmpty() || email.isEmpty() || address.isEmpty() ||
                punchIn.isEmpty() || punchOut.isEmpty() || graceStr.isEmpty()) {
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
            return;
        }

        double latitude = Double.parseDouble(latStr);
        double longitude = Double.parseDouble(lonStr);
        int graceMinutes = Integer.parseInt(graceStr);

        // Retrieve URL from UrlSettings
        String addCompanyUrl = UrlSettings.getInstance(this).getCompanyAddUrl();

        new Thread(() -> {
            try {
                URL url = new URL(addCompanyUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; utf-8");
                conn.setRequestProperty("Accept", "application/json");
                conn.setDoOutput(true);

                JSONObject json = new JSONObject();
                json.put("CompanyName", name);
                json.put("Latitude", latitude);
                json.put("Longitude", longitude);
                json.put("Mobile", mobile);
                json.put("Email", email);
                json.put("Address", address);
                json.put("PunchInTime", punchIn);
                json.put("PunchOutTime", punchOut);
                json.put("GraceTimeMinutes", graceMinutes);

                OutputStream os = conn.getOutputStream();
                os.write(json.toString().getBytes("UTF-8"));
                os.close();

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    Scanner scanner = new Scanner(conn.getInputStream()).useDelimiter("\\A");
                    String responseBody = scanner.hasNext() ? scanner.next() : "";

                    JSONObject responseJson = new JSONObject(responseBody);
                    String message = responseJson.optString("message");
                    int companyId = responseJson.optInt("companyId");

                    runOnUiThread(() -> {
                        Toast.makeText(this, message + " (ID: " + companyId + ")", Toast.LENGTH_LONG).show();
                        finish();
                    });
                } else {
                    runOnUiThread(() -> Toast.makeText(this, "Error: " + responseCode, Toast.LENGTH_LONG).show());
                }

                conn.disconnect();
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Exception: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }
}
