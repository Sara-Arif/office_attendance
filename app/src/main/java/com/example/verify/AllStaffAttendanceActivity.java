package com.example.verify;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AllStaffAttendanceActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private AllStaffAttendanceAdapter adapter;
    private List<StaffAttendanceModel> attendanceList = new ArrayList<>();
    private ProgressBar progressBar;
    private TextView tvFromDate, tvToDate;
    private Button btnFetch;

    private String companyId;
    private String fromDate;
    private String toDate;

    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_staff_attendance);

        recyclerView = findViewById(R.id.recyclerViewAllStaffAttendance);
        progressBar = findViewById(R.id.progressBar);
        tvFromDate = findViewById(R.id.tvFromDate);
        tvToDate = findViewById(R.id.tvToDate);
        btnFetch = findViewById(R.id.btnFilter);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AllStaffAttendanceAdapter(attendanceList);
        recyclerView.setAdapter(adapter);

        // Check if values came from Intent
        companyId = getIntent().getStringExtra("companyId");
        fromDate = getIntent().getStringExtra("fromDate");
        toDate = getIntent().getStringExtra("toDate");

        if (companyId != null && fromDate != null && toDate != null) {
            // Display them on TextViews
            tvFromDate.setText(fromDate);
            tvToDate.setText(toDate);
            // Automatically fetch attendance
            fetchStaffAttendance();
        } else {
            // Ask user if Intent values not present
            askCompanyId();
        }

        // Fetch button click
        btnFetch.setOnClickListener(v -> fetchStaffAttendance());
    }


    private void askCompanyId() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Enter Company ID");

        final EditText inputCompany = new EditText(this);
        inputCompany.setInputType(InputType.TYPE_CLASS_NUMBER);
        builder.setView(inputCompany);

        builder.setPositiveButton("Next", (dialog, which) -> {
            companyId = inputCompany.getText().toString().trim();
            if (companyId.isEmpty()) {
                Toast.makeText(this, "Company ID is required", Toast.LENGTH_SHORT).show();
                askCompanyId(); // show again
            } else {
                pickFromDate();
            }
        });

        builder.setCancelable(false);
        builder.show();
    }

    private void pickFromDate() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePicker = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            fromDate = year + "-" + String.format("%02d", month + 1) + "-" + String.format("%02d", dayOfMonth);
            tvFromDate.setText(fromDate);
            pickToDate();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        datePicker.show();
    }

    private void pickToDate() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePicker = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            toDate = year + "-" + String.format("%02d", month + 1) + "-" + String.format("%02d", dayOfMonth);
            tvToDate.setText(toDate);
            // Automatically fetch after picking both dates
            fetchStaffAttendance();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        datePicker.show();
    }

    private void fetchStaffAttendance() {
        if (companyId == null || fromDate == null || toDate == null) {
            Toast.makeText(this, "Company ID and dates are required", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(ProgressBar.VISIBLE);

        // ✅ Use UrlSettings instead of hardcoding
        String url = UrlSettings.getInstance(this)
                .getAttendanceByCompanyUrl(companyId, fromDate, toDate);

        RequestQueue queue = Volley.newRequestQueue(this);
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    progressBar.setVisibility(ProgressBar.GONE);
                    parseAttendance(response);
                },
                error -> {
                    progressBar.setVisibility(ProgressBar.GONE);
                    Toast.makeText(this, "Error fetching data", Toast.LENGTH_LONG).show();
                    error.printStackTrace();
                });

        queue.add(request);
    }


    private void parseAttendance(JSONArray response) {
        attendanceList.clear();
        try {
            for (int i = 0; i < response.length(); i++) {
                JSONObject obj = response.getJSONObject(i);

                StaffAttendanceModel model = new StaffAttendanceModel(
                        obj.optInt("StaffId"),
                        obj.optString("StaffName", "-"),
                        obj.optString("Date", "-"),
                        obj.optString("PunchInTime", "-"),
                        obj.optString("PunchOutTime", "-"),
                        obj.isNull("LateDurationFormatted") ? "-" : obj.optString("LateDurationFormatted"),
                        obj.optString("Status", "-"),
                        obj.optString("CompanyName", "-")
                );

                attendanceList.add(model);
            }

            adapter.notifyDataSetChanged();

            if (attendanceList.isEmpty()) {
                Toast.makeText(this, "No records found", Toast.LENGTH_SHORT).show();
            }

        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Parsing error", Toast.LENGTH_SHORT).show();
        }
    }
}
