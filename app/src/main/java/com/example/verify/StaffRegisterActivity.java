package com.example.verify;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class StaffRegisterActivity extends AppCompatActivity {

    Button btnCalendar;
    ImageButton btnAddStaff, btnGlobalEdit;
    RecyclerView recyclerViewStaff;
    StaffAdapter adapter;
    List<Staff> staffList = new ArrayList<>();

    private UrlSettings urlSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff_register);

        urlSettings = UrlSettings.getInstance(this);

        recyclerViewStaff = findViewById(R.id.recyclerViewStaff);
        btnCalendar = findViewById(R.id.btnCalendar);
        btnAddStaff = findViewById(R.id.btnAddStaff);
        btnGlobalEdit = findViewById(R.id.btnGlobalEdit);

        recyclerViewStaff.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StaffAdapter(this, staffList);
        recyclerViewStaff.setAdapter(adapter);

        // Launch AddStaffActivity with request code
        btnAddStaff.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddStaffActivity.class);
            startActivityForResult(intent, 100); // 100 = request code
        });

        btnGlobalEdit.setOnClickListener(v -> {
            Intent intent = new Intent(this, GlobalEditStaffActivity.class);
            startActivityForResult(intent, 101); // 101 = edit request code
        });
        btnCalendar.setOnClickListener(v -> openDateAndCompanyPicker());

        // Initial load of staff
        askCompanyId();
    }

    private void askCompanyId() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Enter Company ID");

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        builder.setView(input);

        builder.setPositiveButton("OK", (dialog, which) -> {
            String companyId = input.getText().toString().trim();
            if (companyId.isEmpty()) {
                Toast.makeText(this, "Company ID required", Toast.LENGTH_SHORT).show();
                askCompanyId(); // Ask again if empty
            } else {
                loadStaffFromAPI(companyId);
            }
        });

        builder.setCancelable(false);
        builder.show();
    }

    private void loadStaffFromAPI(String companyId) {
        String url = urlSettings.getBaseUrl() + "/Company/ListstaffByCompany/" + companyId;
        RequestQueue queue = Volley.newRequestQueue(this);

        com.android.volley.toolbox.JsonArrayRequest jsonArrayRequest =
                new com.android.volley.toolbox.JsonArrayRequest(
                        com.android.volley.Request.Method.GET,
                        url,
                        null,
                        response -> {
                            staffList.clear();
                            try {
                                for (int i = 0; i < response.length(); i++) {
                                    JSONObject obj = response.getJSONObject(i);
                                    Staff staff = new Staff(
                                            obj.getInt("StaffId"),
                                            obj.getString("Name"),
                                            obj.getString("Email"),
                                            obj.getString("Mobile"),
                                            obj.getString("Address"),
                                            obj.getString("DOB"),
                                            obj.getString("Gender"),
                                            obj.getInt("CompanyId"),
                                            obj.getString("ImagePath")
                                    );
                                    staffList.add(staff);
                                }
                                adapter.notifyDataSetChanged();
                                if (staffList.isEmpty()) {
                                    Toast.makeText(this, "No staff found for this company", Toast.LENGTH_SHORT).show();
                                }
                            } catch (JSONException e) {
                                Toast.makeText(this, "Parsing error", Toast.LENGTH_SHORT).show();
                            }
                        },
                        error -> Toast.makeText(this, "Network error: " + error.getMessage(), Toast.LENGTH_LONG).show()
                );

        queue.add(jsonArrayRequest);
    }

    private void openDateAndCompanyPicker() {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog fromPicker = new DatePickerDialog(this, (view, year, month, day) -> {
            String fromDate = year + "-" + String.format("%02d", (month + 1)) + "-" + String.format("%02d", day);

            DatePickerDialog toPicker = new DatePickerDialog(this, (view2, year2, month2, day2) -> {
                String toDate = year2 + "-" + String.format("%02d", (month2 + 1)) + "-" + String.format("%02d", day2);

                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setTitle("Enter Company ID");

                final EditText input = new EditText(this);
                input.setInputType(InputType.TYPE_CLASS_NUMBER);
                builder.setView(input);

                builder.setPositiveButton("OK", (dialog, which) -> {
                    String companyId = input.getText().toString().trim();
                    if (companyId.isEmpty()) {
                        Toast.makeText(this, "Company ID required", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Intent intent = new Intent(this, AllStaffAttendanceActivity.class);
                    intent.putExtra("fromDate", fromDate);
                    intent.putExtra("toDate", toDate);
                    intent.putExtra("companyId", companyId);
                    startActivity(intent);
                });

                builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
                builder.show();

            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));

            toPicker.show();

        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));

        fromPicker.show();
    }

    // Handle result from AddStaffActivity
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if ((requestCode == 100 || requestCode == 101) && resultCode == RESULT_OK) {
            askCompanyId(); // reload staff list
        }
    }

}
