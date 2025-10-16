package com.example.verify;

import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class BaseUrlActivity extends AppCompatActivity {

    private EditText edtBaseUrl;
    private Button btnSubmit, btnReset;
    private SharedPrefManager prefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefManager = SharedPrefManager.getInstance(this);

        // ✅ Check if BASE_URL is already saved
        String savedUrl = prefManager.getBaseUrl();
        if (!TextUtils.isEmpty(savedUrl)) {
            // URL exists, skip BaseUrlActivity
            Intent intent = new Intent(BaseUrlActivity.this, SplashActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return; // Stop executing onCreate
        }

        // If URL not saved, show BaseUrlActivity
        setContentView(R.layout.activity_base_url);

        edtBaseUrl = findViewById(R.id.edtBaseUrl);
        btnSubmit = findViewById(R.id.btnSave);
        btnReset = findViewById(R.id.btnReset);

        btnSubmit.setOnClickListener(v -> {
            String enteredUrl = edtBaseUrl.getText().toString().trim();

            if (TextUtils.isEmpty(enteredUrl)) {
                Toast.makeText(this, "Please enter a URL", Toast.LENGTH_SHORT).show();
                return;
            }

            // Test the URL by calling /Staff/CheckDevice
            testUrlBeforeSaving(enteredUrl);
        });

        btnReset.setOnClickListener(v -> {
            prefManager.clear();  // delete everything from SharedPref
            UrlSettings.getInstance(this).clearBaseUrl(); // clear UrlSettings too
            edtBaseUrl.setText("");
            Toast.makeText(this, "API reset. Please enter new URL.", Toast.LENGTH_SHORT).show();
        });
    }

    private void testUrlBeforeSaving(String baseUrl) {
        String androidId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        String testUrl = baseUrl + "/Staff/CheckDevice";

        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("androidId", androidId);

            JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, testUrl, jsonObject,
                    response -> {
                        try {
                            String status = response.getString("status");
                            // API reachable, save URL
                            prefManager.setBaseUrl(baseUrl);
                            UrlSettings.getInstance(this).setBaseUrl(baseUrl);

                            Toast.makeText(this, "URL saved successfully!", Toast.LENGTH_SHORT).show();

                            // Go to SplashActivity
                            Intent intent = new Intent(BaseUrlActivity.this, SplashActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();

                        } catch (JSONException e) {
                            Toast.makeText(this, "Invalid API response. Please check URL.", Toast.LENGTH_SHORT).show();
                        }
                    },
                    error -> Toast.makeText(this, "API not reachable. Enter a correct URL.", Toast.LENGTH_SHORT).show()
            );

            Volley.newRequestQueue(this).add(request);

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Unexpected error. Enter correct URL.", Toast.LENGTH_SHORT).show();
        }
    }
}