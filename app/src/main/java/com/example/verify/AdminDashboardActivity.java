package com.example.verify;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class AdminDashboardActivity extends AppCompatActivity {

    Button btnAddCompany, btnStaffRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        btnAddCompany = findViewById(R.id.btnAddCompany);
        btnStaffRegister = findViewById(R.id.btnStaffRegister);

        btnAddCompany.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, AddCompanyActivity.class);
            startActivity(intent);
        });


        btnStaffRegister.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, StaffRegisterActivity.class);
            startActivity(intent);
        });

    }
}
