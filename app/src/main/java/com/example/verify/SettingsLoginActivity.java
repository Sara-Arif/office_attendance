package com.example.verify;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;

public class SettingsLoginActivity extends AppCompatActivity {

    EditText edtUsername, edtPassword;
    Button btnLogin;

    UrlSettings urlSettings; // Added to fetch from SharedPref

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings_login);

        edtUsername = findViewById(R.id.edtUsername);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);

        // Initialize UrlSettings
        urlSettings = UrlSettings.getInstance(this);

        btnLogin.setOnClickListener(v -> attemptLogin());
    }

    private void attemptLogin() {
        new Thread(() -> {
            try {
                // Get base URL from SharedPref
                String loginUrl = urlSettings.getSuperUserLoginUrl();

                URL url = new URL(loginUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                JSONObject credentials = new JSONObject();
                credentials.put("Username", edtUsername.getText().toString().trim());
                credentials.put("Password", edtPassword.getText().toString().trim());

                OutputStream os = conn.getOutputStream();
                os.write(credentials.toString().getBytes());
                os.flush();
                os.close();

                Scanner sc = new Scanner(conn.getInputStream());
                StringBuilder sb = new StringBuilder();
                while (sc.hasNext()) sb.append(sc.nextLine());

                JSONObject response = new JSONObject(sb.toString());

                if (response.getString("message").equalsIgnoreCase("Login Successful")) {
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Admin Logged In", Toast.LENGTH_SHORT).show();
                        Intent i = new Intent(this, AdminDashboardActivity.class);
                        startActivity(i);
                        finish();
                    });
                } else {
                    runOnUiThread(() -> Toast.makeText(this, "Invalid Credentials", Toast.LENGTH_SHORT).show());
                }

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this, "Login failed", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
}
