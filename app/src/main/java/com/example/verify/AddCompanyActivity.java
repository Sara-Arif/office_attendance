package com.example.verify;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class AddCompanyActivity extends AppCompatActivity {

    Button btnAdd, btnShowAll;
    ImageButton btnEdit;
    EditText etSearch;
    Spinner companyList;

    UrlSettings urlSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_company);

        urlSettings = UrlSettings.getInstance(this);

        btnAdd = findViewById(R.id.btnAdd);
        btnShowAll = findViewById(R.id.btnShowAll);
        btnEdit = findViewById(R.id.btnEdit);
        etSearch = findViewById(R.id.etSearch);
        companyList = findViewById(R.id.companyList);

        btnAdd.setOnClickListener(v -> {
            Intent intent = new Intent(this, EnterCompanyDetailsActivity.class);
            startActivity(intent);
        });

        btnEdit.setOnClickListener(v -> showEditCompanyDialog());

        btnShowAll.setOnClickListener(v -> {
            Toast.makeText(this, "Fetching companies...", Toast.LENGTH_SHORT).show();
            fetchAllCompanies();
        });

        etSearch.setOnEditorActionListener((TextView v, int actionId, KeyEvent event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                    (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                String query = etSearch.getText().toString().trim();
                if (query.isEmpty()) {
                    Toast.makeText(this, "Enter Company ID or Name", Toast.LENGTH_SHORT).show();
                    return true;
                }
                try {
                    int id = Integer.parseInt(query);
                    searchCompanyById(id);
                } catch (NumberFormatException e) {
                    searchCompanyByName(query);
                }
                return true;
            }
            return false;
        });
    }

    private void showEditCompanyDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_company, null);

        EditText etEditCompanyId = dialogView.findViewById(R.id.etEditCompanyId);
        EditText etEditCompanyName = dialogView.findViewById(R.id.etEditCompanyName);
        EditText etMobile = dialogView.findViewById(R.id.etMobile);
        EditText etEmail = dialogView.findViewById(R.id.etEditEmail);
        EditText etAddress = dialogView.findViewById(R.id.etEditAddress);
        EditText etPunchIn = dialogView.findViewById(R.id.etEditPunchInTime);
        EditText etPunchOut = dialogView.findViewById(R.id.etEditPunchOutTime);
        EditText etGrace = dialogView.findViewById(R.id.etEditGraceTime);

        EditText etLatitude = dialogView.findViewById(R.id.etEditLatitude);
        EditText etLongitude = dialogView.findViewById(R.id.etEditLongitude);

        Button btnUpdateCompany = dialogView.findViewById(R.id.btnUpdateCompany);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        etEditCompanyId.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE ||
                    (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                fetchDetailsIfIdNotEmpty(etEditCompanyId, etEditCompanyName, etMobile, etEmail, etAddress, etPunchIn, etPunchOut, etGrace);
                return true;
            }
            return false;
        });

        etEditCompanyId.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                fetchDetailsIfIdNotEmpty(etEditCompanyId, etEditCompanyName, etMobile, etEmail, etAddress, etPunchIn, etPunchOut, etGrace);
            }
        });

        getCurrentLocation((latitude, longitude) -> {
            etLatitude.setText(String.valueOf(latitude));
            etLongitude.setText(String.valueOf(longitude));
        });

        btnUpdateCompany.setOnClickListener(v -> {
            String companyId = etEditCompanyId.getText().toString().trim();
            String name = etEditCompanyName.getText().toString().trim();
            String mobile = etMobile.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String address = etAddress.getText().toString().trim();
            String punchIn = etPunchIn.getText().toString().trim();
            String punchOut = etPunchOut.getText().toString().trim();
            String grace = etGrace.getText().toString().trim();

            if (companyId.isEmpty() || name.isEmpty()) {
                Toast.makeText(this, "Company ID and Name required", Toast.LENGTH_SHORT).show();
                return;
            }

            getCurrentLocation((latitude, longitude) -> {
                updateCompanyDetails(companyId, name, mobile, email, address, punchIn, punchOut, grace, latitude, longitude);
                dialog.dismiss();
            });
        });

        dialog.show();
    }

    private void fetchDetailsIfIdNotEmpty(EditText idField, EditText name, EditText mobile, EditText email, EditText address,
                                          EditText punchIn, EditText punchOut, EditText grace) {
        String companyId = idField.getText().toString().trim();
        if (!companyId.isEmpty()) {
            fetchCompanyDetails(companyId, name, mobile, email, address, punchIn, punchOut, grace);
        }
    }

    private void fetchCompanyDetails(String companyId, EditText name, EditText mobile, EditText email, EditText address,
                                     EditText punchIn, EditText punchOut, EditText grace) {
        String url = urlSettings.getCompanyGetByIdUrl(companyId);

        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);

                        if (!obj.has("CompanyName")) {
                            Toast.makeText(this, "No company found with ID: " + companyId, Toast.LENGTH_SHORT).show();
                            return;
                        }

                        name.setText(obj.optString("CompanyName", ""));
                        mobile.setText(obj.optString("Mobile", ""));
                        email.setText(obj.optString("Email", ""));
                        address.setText(obj.optString("Address", ""));
                        punchIn.setText(obj.optString("PunchInTime", ""));
                        punchOut.setText(obj.optString("PunchOutTime", ""));
                        grace.setText(obj.optString("GraceTime", ""));
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Invalid server response", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Error fetching details: " + error.getMessage(), Toast.LENGTH_SHORT).show()
        );

        Volley.newRequestQueue(this).add(request);
    }

    private void updateCompanyDetails(String companyId, String name, String mobile, String email, String address,
                                      String punchIn, String punchOut, String grace, double latitude, double longitude) {
        String url = urlSettings.getCompanyEditUrl();

        StringRequest request = new StringRequest(Request.Method.PUT, url,
                response -> Toast.makeText(this, "Company updated", Toast.LENGTH_SHORT).show(),
                error -> Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("CompanyId", companyId);
                params.put("CompanyName", name);
                params.put("Mobile", mobile);
                params.put("Email", email);
                params.put("Address", address);
                params.put("PunchInTime", punchIn);
                params.put("PunchOutTime", punchOut);
                params.put("GraceTime", grace);
                params.put("Latitude", String.valueOf(latitude));
                params.put("Longitude", String.valueOf(longitude));
                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    private void getCurrentLocation(LocationCallback callback) {
        FusedLocationProviderClient fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                callback.onLocationReceived(location.getLatitude(), location.getLongitude());
            } else {
                Toast.makeText(this, "Unable to get location", Toast.LENGTH_SHORT).show();
            }
        });
    }

    interface LocationCallback {
        void onLocationReceived(double latitude, double longitude);
    }

    private void fetchAllCompanies() {
        new Thread(() -> {
            try {
                URL url = new URL(urlSettings.getCompanyListUrl());
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("Accept", "application/json");

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    InputStream inputStream = conn.getInputStream();
                    Scanner scanner = new Scanner(inputStream).useDelimiter("\\A");
                    String responseBody = scanner.hasNext() ? scanner.next() : "";

                    JSONArray jsonArray = new JSONArray(responseBody);
                    List<String> companyNames = new ArrayList<>();

                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject company = jsonArray.getJSONObject(i);
                        String name = company.getString("CompanyName");
                        int id = company.getInt("CompanyId");
                        companyNames.add(name + " (ID: " + id + ")");
                    }

                    runOnUiThread(() -> {
                        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, companyNames);
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        companyList.setAdapter(adapter);
                        companyList.setVisibility(View.VISIBLE);
                    });

                } else {
                    runOnUiThread(() -> Toast.makeText(this, "Error: " + responseCode, Toast.LENGTH_SHORT).show());
                }
                conn.disconnect();
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Exception: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void searchCompanyById(int id) {
        new Thread(() -> {
            try {
                URL url = new URL(urlSettings.getCompanyGetByIdUrl(String.valueOf(id)));
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("Accept", "application/json");

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    Scanner scanner = new Scanner(conn.getInputStream()).useDelimiter("\\A");
                    String responseBody = scanner.hasNext() ? scanner.next() : "";
                    JSONObject json = new JSONObject(responseBody);

                    String companyName = json.getString("CompanyName");
                    int companyId = json.getInt("CompanyId");
                    String companyInfo = companyName + " (ID: " + companyId + ")";

                    runOnUiThread(() -> {
                        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, List.of(companyInfo));
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        companyList.setAdapter(adapter);
                        companyList.setVisibility(View.VISIBLE);
                    });
                } else {
                    runOnUiThread(() -> {
                        companyList.setVisibility(View.GONE);
                        Toast.makeText(this, "Invalid Company ID", Toast.LENGTH_SHORT).show();
                    });
                }
                conn.disconnect();
            } catch (Exception e) {
                runOnUiThread(() -> {
                    companyList.setVisibility(View.GONE);
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }

    private void searchCompanyByName(String name) {
        new Thread(() -> {
            try {
                URL url = new URL(urlSettings.getCompanyListUrl());
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("Accept", "application/json");

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    Scanner scanner = new Scanner(conn.getInputStream()).useDelimiter("\\A");
                    String responseBody = scanner.hasNext() ? scanner.next() : "";

                    JSONArray jsonArray = new JSONArray(responseBody);
                    List<String> matches = new ArrayList<>();

                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject company = jsonArray.getJSONObject(i);
                        String companyName = company.getString("CompanyName");
                        int id = company.getInt("CompanyId");

                        if (companyName.toLowerCase().contains(name.toLowerCase())) {
                            matches.add(companyName + " (ID: " + id + ")");
                        }
                    }

                    runOnUiThread(() -> {
                        if (matches.isEmpty()) {
                            companyList.setVisibility(View.GONE);
                            Toast.makeText(this, "Invalid Company Name", Toast.LENGTH_SHORT).show();
                        } else {
                            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, matches);
                            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                            companyList.setAdapter(adapter);
                            companyList.setVisibility(View.VISIBLE);
                        }
                    });
                } else {
                    runOnUiThread(() -> {
                        companyList.setVisibility(View.GONE);
                        Toast.makeText(this, "Error fetching list", Toast.LENGTH_SHORT).show();
                    });
                }
                conn.disconnect();
            } catch (Exception e) {
                runOnUiThread(() -> {
                    companyList.setVisibility(View.GONE);
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }
}