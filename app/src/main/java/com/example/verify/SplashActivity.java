package com.example.verify;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private SharedPrefManager prefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefManager = SharedPrefManager.getInstance(this);

        // Get saved URL
        String savedUrl = prefManager.getBaseUrl();

        if (TextUtils.isEmpty(savedUrl)) {
            // No URL saved, go to BaseUrlActivity
            startActivity(new Intent(SplashActivity.this, BaseUrlActivity.class));
            finish();
            return;
        }

        // Optional: test if server is reachable in a thread
        new Thread(() -> {
            try {
                java.net.URL url = new java.net.URL(savedUrl);
                java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(3000); // 3 seconds
                conn.connect();

                int code = conn.getResponseCode();
                if (code >= 200 && code < 400) {
                    // URL reachable, go to CheckDeviceActivity
                    runOnUiThread(() -> {
                        startActivity(new Intent(SplashActivity.this, CheckDeviceActivity.class));
                        finish();
                    });
                } else {
                    // URL not reachable, go back to BaseUrlActivity
                    runOnUiThread(() -> {
                        Toast.makeText(SplashActivity.this, "Saved API not reachable. Enter new URL.", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(SplashActivity.this, BaseUrlActivity.class));
                        finish();
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    Toast.makeText(SplashActivity.this, "Saved API not reachable. Enter new URL.", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(SplashActivity.this, BaseUrlActivity.class));
                    finish();
                });
            }
        }).start();
    }
}