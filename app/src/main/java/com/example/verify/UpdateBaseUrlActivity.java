package com.example.verify;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class UpdateBaseUrlActivity extends AppCompatActivity {

    EditText edtBaseUrl;
    Button btnUpdate, btnBack;

    SharedPrefManager sharedPref;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_base_url);

        edtBaseUrl = findViewById(R.id.edtBaseUrl);
        btnUpdate = findViewById(R.id.btnUpdateUrl);
        btnBack = findViewById(R.id.btnBack);

        sharedPref = SharedPrefManager.getInstance(this);

        // Show current URL
        edtBaseUrl.setText(sharedPref.getBaseUrl());

        btnUpdate.setOnClickListener(v -> {
            String newUrl = edtBaseUrl.getText().toString().trim();
            if (!newUrl.isEmpty()) {
                sharedPref.setBaseUrl(newUrl);
                Toast.makeText(this, "Base URL updated!", Toast.LENGTH_SHORT).show();
                finish(); // go back to StaffInfoActivity
            } else {
                Toast.makeText(this, "URL cannot be empty", Toast.LENGTH_SHORT).show();
            }
        });

        btnBack.setOnClickListener(v -> finish());
    }
}
