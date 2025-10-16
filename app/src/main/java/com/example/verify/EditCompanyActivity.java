package com.example.verify;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class EditCompanyActivity extends AppCompatActivity {

    EditText etCompanyId, etCompanyName, etAddress, etLatitude, etLongitude;
    Button btnUpdate;

    private FusedLocationProviderClient fusedLocationProviderClient;
    public static final int LOCATION_PERMISSION_REQUEST_CODE = 1; // made public

    private String COMPANY_EDIT_URL; // store dynamic URL

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_company);

        etCompanyId = findViewById(R.id.etCompanyId);
        etCompanyName = findViewById(R.id.etCompanyName);
        etAddress = findViewById(R.id.etAddress);
        etLatitude = findViewById(R.id.etLatitude);
        etLongitude = findViewById(R.id.etLongitude);
        btnUpdate = findViewById(R.id.btnUpdate);

        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);

        // ✅ Get base URL from UrlSettings instead of hardcoding
        COMPANY_EDIT_URL = UrlSettings.getInstance(this).getCompanyEditUrl();

        // Get data passed from AddCompanyActivity
        Intent intent = getIntent();
        if (intent != null) {
            etCompanyId.setText(intent.getStringExtra("companyId"));
            etCompanyName.setText(intent.getStringExtra("companyName"));
            etAddress.setText(intent.getStringExtra("address"));
            etLatitude.setText(intent.getStringExtra("latitude"));
            etLongitude.setText(intent.getStringExtra("longitude"));
        }

        fetchLocation(); // Auto fetch latest location

        btnUpdate.setOnClickListener(v -> updateCompany());
    }

    private void fetchLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
            return;
        }

        fusedLocationProviderClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        etLatitude.setText(String.valueOf(location.getLatitude()));
                        etLongitude.setText(String.valueOf(location.getLongitude()));
                    } else {
                        Toast.makeText(EditCompanyActivity.this, "Location not available", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void updateCompany() {
        String companyId = etCompanyId.getText().toString().trim();
        String name = etCompanyName.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        double latitude = Double.parseDouble(etLatitude.getText().toString().trim());
        double longitude = Double.parseDouble(etLongitude.getText().toString().trim());

        new Thread(() -> {
            try {
                // ✅ Use dynamic URL instead of hardcoded
                URL url = new URL(COMPANY_EDIT_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("PUT");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                JSONObject jsonParam = new JSONObject();
                jsonParam.put("CompanyId", Integer.parseInt(companyId));
                jsonParam.put("CompanyName", name);
                jsonParam.put("Address", address);
                jsonParam.put("Latitude", latitude);
                jsonParam.put("Longitude", longitude);

                OutputStream os = conn.getOutputStream();
                os.write(jsonParam.toString().getBytes());
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();
                runOnUiThread(() -> {
                    if (responseCode == 200) {
                        Toast.makeText(EditCompanyActivity.this, "Company updated successfully", Toast.LENGTH_SHORT).show();
                        finish(); // Go back to previous screen
                    } else {
                        Toast.makeText(EditCompanyActivity.this, "Update failed", Toast.LENGTH_SHORT).show();
                    }
                });

                conn.disconnect();
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(EditCompanyActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults); // ✅ Call super
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                fetchLocation();
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
