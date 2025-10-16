package com.example.verify;

import static androidx.core.content.ContextCompat.startActivity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Location;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricPrompt;
import androidx.biometric.BiometricPrompt.PromptInfo;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationResult;

import org.json.JSONObject;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Scanner;
import java.util.concurrent.Executor;

public class StaffInfoActivity extends AppCompatActivity {

    ImageView imgProfile;
    TextView txtName, txtEmail, txtMobile, txtAddress, txtDOB, txtGender, txtCompanyId, txtLocation, txtDateTime;
    Button btnMarkAttendance;
    ImageButton btnGlobalEdit;
    Button btnChangeUrl;


    int staffId = 0;
    boolean isPunchIn = true;
    int punchStage = 0; // 0 = not punched in, 1 = punched in, 2 = punched out

    UrlSettings urlSettings;

    FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff_info);

        urlSettings = UrlSettings.getInstance(this);

        // Setup toolbar
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        Button btnViewHistory = findViewById(R.id.btnViewHistory);
        btnViewHistory.setOnClickListener(v -> {
            Intent intent = new Intent(StaffInfoActivity.this, AttendanceHistoryActivityyy.class);
            intent.putExtra("staffId", staffId);
            startActivity(intent);
        });

        btnChangeUrl = findViewById(R.id.btnChangeUrl);

        btnChangeUrl.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(StaffInfoActivity.this);
            builder.setTitle("Enter Password");

            final android.widget.EditText input = new android.widget.EditText(StaffInfoActivity.this);
            input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);
            builder.setView(input);

            builder.setPositiveButton("OK", (dialog, which) -> {
                String enteredPassword = input.getText().toString();

                if ("0000".equals(enteredPassword)) {
                    // ✅ Password correct → go to UpdateBaseUrlActivity
                    Intent intent = new Intent(StaffInfoActivity.this, UpdateBaseUrlActivity.class);
                    startActivity(intent);
                } else {
                    Toast.makeText(this, "Incorrect password!", Toast.LENGTH_SHORT).show();
                }
            });

            builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
            builder.show();
        });





        imgProfile = findViewById(R.id.imgProfile);
        txtName = findViewById(R.id.txtName);
        txtEmail = findViewById(R.id.txtEmail);
        txtMobile = findViewById(R.id.txtMobile);
        txtAddress = findViewById(R.id.txtAddress);
        txtDOB = findViewById(R.id.txtDOB);
        txtGender = findViewById(R.id.txtGender);
        txtCompanyId = findViewById(R.id.txtCompanyId);
        txtLocation = findViewById(R.id.txtLocation);
        txtDateTime = findViewById(R.id.txtDateTime);
        btnMarkAttendance = findViewById(R.id.btnMarkAttendance);
        btnGlobalEdit = findViewById(R.id.btnGlobalEdit);
        //btnChangeUrl = findViewById(R.id.btnChangeUrl);

        btnGlobalEdit.setOnClickListener(v -> {
            Intent intent = new Intent(StaffInfoActivity.this, MyStaffEditActivity.class);
            intent.putExtra("staffId", staffId);
            startActivity(intent);
        });

        btnMarkAttendance.setBackgroundTintList(
                ContextCompat.getColorStateList(this, android.R.color.darker_gray)
        );

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        String androidId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        checkDeviceAndLoadStaff(androidId);
        getCurrentLocation();

        btnMarkAttendance.setOnClickListener(v -> showConfirmationDialog());
    }

    private void showConfirmationDialog() {
        String title;
        String message;

        if (punchStage == 0) {
            title = "Confirm Punch In";
            message = "Do you want to mark your punch in now?";
        } else if (punchStage == 1) {
            title = "Confirm Punch Out";
            message = "Do you want to mark your punch out now?";
        } else {
            Toast.makeText(this, "Already punched in and punched out for today", Toast.LENGTH_LONG).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Yes", (dialog, which) -> showBiometricPrompt())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void checkDeviceAndLoadStaff(String androidId) {
        new Thread(() -> {
            try {
                URL url = new URL(urlSettings.getCheckDeviceUrl());
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                JSONObject payload = new JSONObject();
                payload.put("androidId", androidId);

                OutputStream os = conn.getOutputStream();
                os.write(payload.toString().getBytes());
                os.close();

                Scanner sc = new Scanner(conn.getInputStream());
                StringBuilder sb = new StringBuilder();
                while (sc.hasNext()) sb.append(sc.nextLine());

                JSONObject response = new JSONObject(sb.toString());

                if (response.getString("status").equalsIgnoreCase("registered")) {
                    staffId = response.getInt("staffId");
                    getStaffDetails(staffId);
                } else {
                    runOnUiThread(() -> txtName.setText("Device not registered."));
                }

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> txtName.setText("Error checking device registration."));
            }
        }).start();
    }

    private void getStaffDetails(int id) {
        new Thread(() -> {
            try {
                URL url = new URL(urlSettings.getStaffGetByIdUrl(id));
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                Scanner sc = new Scanner(conn.getInputStream());
                StringBuilder sb = new StringBuilder();
                while (sc.hasNext()) sb.append(sc.nextLine());

                JSONObject staff = new JSONObject(sb.toString());

                String name = staff.getString("Name");
                String email = staff.getString("Email");
                String mobile = staff.getString("Mobile");
                String address = staff.getString("Address");
                String dob = staff.getString("DOB");
                String gender = staff.getString("Gender");
                int companyId = staff.getInt("CompanyId");
                String imagePath = staff.getString("ImagePath");
                String imageUrl = urlSettings.getStaffImageUrl(imagePath);

                runOnUiThread(() -> {
                    txtName.setText("Name: " + name);
                    txtEmail.setText("Email: " + email);
                    txtMobile.setText("Mobile: " + mobile);
                    txtAddress.setText("Address: " + address);
                    txtDOB.setText("DOB: " + dob);
                    txtGender.setText("Gender: " + gender);
                    txtCompanyId.setText("Company ID: " + companyId);
                    loadImage(imageUrl);
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> txtName.setText("Error loading staff details."));
            }
        }).start();
    }

    private void loadImage(String imageUrl) {
        new Thread(() -> {
            try {
                URL url = new URL(imageUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.connect();
                InputStream is = conn.getInputStream();
                Bitmap bmp = BitmapFactory.decodeStream(is);
                runOnUiThread(() -> imgProfile.setImageBitmap(bmp));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 100);
            return;
        }

        LocationRequest locationRequest = LocationRequest.create();
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        locationRequest.setInterval(5000);
        locationRequest.setFastestInterval(2000);

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {
                if (locationResult == null) return;

                Location location = locationResult.getLastLocation();
                if (location != null) {
                    double lat = location.getLatitude();
                    double lon = location.getLongitude();
                    txtLocation.setText("Location: Lat " + lat + ", Lon " + lon);

                    String timeNow = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
                    txtDateTime.setText("Time: " + timeNow);
                }
            }
        };

        fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, getMainLooper());
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (locationCallback != null) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }
    }

    private void showBiometricPrompt() {
        Executor executor = ContextCompat.getMainExecutor(this);
        BiometricPrompt biometricPrompt = new BiometricPrompt(StaffInfoActivity.this,
                executor, new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                super.onAuthenticationSucceeded(result);
                Toast.makeText(getApplicationContext(), "Fingerprint Verified", Toast.LENGTH_SHORT).show();
                markAttendance();
            }

            @Override
            public void onAuthenticationFailed() {
                super.onAuthenticationFailed();
                Toast.makeText(getApplicationContext(), "Authentication failed", Toast.LENGTH_SHORT).show();
            }
        });

        PromptInfo promptInfo = new PromptInfo.Builder()
                .setTitle("Fingerprint Authentication")
                .setSubtitle("Place your finger to verify and mark attendance")
                .setNegativeButtonText("Cancel")
                .build();

        biometricPrompt.authenticate(promptInfo);
    }

    private void markAttendance() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 100);
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                double lat = location.getLatitude();
                double lon = location.getLongitude();
                sendAttendanceToServer(staffId, lat, lon);
            } else {
                Toast.makeText(this, "Location not available", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sendAttendanceToServer(int staffId, double lat, double lon) {
        new Thread(() -> {
            try {
                if (punchStage == 2) {
                    runOnUiThread(() ->
                            Toast.makeText(StaffInfoActivity.this, "Already punched in and punched out for today", Toast.LENGTH_LONG).show()
                    );
                    return;
                }

                // format client time in the required ISO format
                String clientTime = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()).format(new Date());

                // build full URL with query params
                String fullUrl = urlSettings.getMarkAttendanceUrl()
                        + "?staffId=" + staffId
                        + "&currentLat=" + lat
                        + "&currentLng=" + lon
                        + "&clientTime=" + clientTime;

                URL url = new URL(fullUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST"); // ✅ API is expecting query parameters, not a POST body

                Scanner sc = new Scanner(conn.getInputStream());
                StringBuilder sb = new StringBuilder();
                while (sc.hasNext()) sb.append(sc.nextLine());

                String response = sb.toString();

                runOnUiThread(() -> {
                    Toast.makeText(StaffInfoActivity.this, response, Toast.LENGTH_LONG).show();

                    if (punchStage == 0) {
                        btnMarkAttendance.setBackgroundTintList(
                                ContextCompat.getColorStateList(StaffInfoActivity.this, android.R.color.holo_green_dark)
                        );
                        punchStage = 1;
                    } else if (punchStage == 1) {
                        btnMarkAttendance.setBackgroundTintList(
                                ContextCompat.getColorStateList(StaffInfoActivity.this, android.R.color.holo_red_dark)
                        );
                        punchStage = 2;
                    }
                    btnMarkAttendance.setText("IN / OUT");
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() ->
                        Toast.makeText(StaffInfoActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show()
                );
            }
        }).start();
    }


    // ✅ Correct menu setup
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_settings, menu); // use your actual menu XML
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_settings) {
            startActivity(new Intent(StaffInfoActivity.this, SettingsLoginActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}