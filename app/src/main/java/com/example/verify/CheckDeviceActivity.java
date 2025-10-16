package com.example.verify;

import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class CheckDeviceActivity extends AppCompatActivity {

    TextView txtResult;
    String androidId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_check_device);

        txtResult = findViewById(R.id.txtResult);
        androidId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        txtResult.setText("Checking device...");

        checkDevice();
    }

    private void checkDevice() {
        UrlSettings urlSettings = UrlSettings.getInstance(this);
        String baseUrl = urlSettings.getBaseUrl();

        // If no URL saved, go back to BaseUrlActivity
        if (baseUrl == null || baseUrl.isEmpty()) {
            goToBaseUrlActivity();
            return;
        }

        String checkDeviceUrl = baseUrl + "/Staff/CheckDevice";

        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("androidId", androidId);

            JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, checkDeviceUrl, jsonObject,
                    response -> {
                        try {
                            String status = response.getString("status");

                            if (status.equalsIgnoreCase("unregistered")) {
                                Intent intent = new Intent(CheckDeviceActivity.this, RegisterActivity.class);
                                intent.putExtra("androidId", androidId);
                                startActivity(intent);
                            } else if (status.equalsIgnoreCase("registered")) {
                                int staffId = response.optInt("staffId", 0);
                                Intent intent = new Intent(CheckDeviceActivity.this, StaffInfoActivity.class);
                                intent.putExtra("staffId", staffId);
                                startActivity(intent);
                            }
                            finish();
                        } catch (JSONException e) {
                            Toast.makeText(this, "Parse error", Toast.LENGTH_SHORT).show();
                        }
                    },
                    error -> {
                        // 🔹 API unreachable or wrong URL
                        Toast.makeText(this, "API not reachable. Enter new URL.", Toast.LENGTH_SHORT).show();
                        goToBaseUrlActivity();
                    });

            Volley.newRequestQueue(this).add(request);

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Unexpected error. Enter new URL.", Toast.LENGTH_SHORT).show();
            goToBaseUrlActivity();
        }
    }

    private void goToBaseUrlActivity() {
        // Clear incorrect URL
        UrlSettings.getInstance(this).clearBaseUrl();

        Intent intent = new Intent(CheckDeviceActivity.this, BaseUrlActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}