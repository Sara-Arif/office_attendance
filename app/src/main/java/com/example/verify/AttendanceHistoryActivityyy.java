package com.example.verify;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AttendanceHistoryActivityyy extends AppCompatActivity {

    private RecyclerView recyclerView;
    private AttendanceAdapter adapter;
    private List<Attendance> attendanceList = new ArrayList<>();
    private List<Attendance> allAttendanceList = new ArrayList<>();

    TextView tvFromDate, tvToDate;
    Button btnFilter;
    String fromDate = "", toDate = "";
    int staffId;

    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance_historyyy);

        tvFromDate = findViewById(R.id.tvFromDate);
        tvToDate = findViewById(R.id.tvToDate);
        btnFilter = findViewById(R.id.btnFilter);

        recyclerView = findViewById(R.id.recyclerAttendance);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AttendanceAdapter(attendanceList);
        recyclerView.setAdapter(adapter);

        staffId = getIntent().getIntExtra("staffId", -1);
        if (staffId == -1) {
            Toast.makeText(this, "Invalid Staff ID", Toast.LENGTH_SHORT).show();
            return;
        }

        tvFromDate.setOnClickListener(v -> showDatePicker(true));
        tvToDate.setOnClickListener(v -> showDatePicker(false));

        btnFilter.setOnClickListener(v -> {
            if (fromDate.isEmpty() || toDate.isEmpty()) {
                Toast.makeText(this, "Please select both dates", Toast.LENGTH_SHORT).show();
            } else {
                fetchAttendanceByStaffId(staffId); // refetch from API with dates
            }
        });


        fetchAttendanceByStaffId(staffId);
    }

    private void showDatePicker(boolean isFrom) {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year1, month1, dayOfMonth) -> {
                    String date = year1 + "-" + String.format("%02d", (month1 + 1)) + "-" + String.format("%02d", dayOfMonth);
                    if (isFrom) {
                        fromDate = date;
                        tvFromDate.setText(date);
                    } else {
                        toDate = date;
                        tvToDate.setText(date);
                    }
                }, year, month, day);
        datePickerDialog.show();
    }

    private void fetchAttendanceByStaffId(int staffId) {
        UrlSettings urlSettings = UrlSettings.getInstance(this);

        String url = urlSettings.getBaseUrl() + "/Attendance/GetAttendanceWithAbsent/" + staffId
                + "?from=" + (fromDate.isEmpty() ? "" : fromDate)
                + "&to=" + (toDate.isEmpty() ? "" : toDate);

        RequestQueue queue = Volley.newRequestQueue(this);

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    attendanceList.clear();
                    allAttendanceList.clear();

                    try {
                        if (response.length() == 0) {
                            // No records → keep list empty, don’t show toast
                            adapter.notifyDataSetChanged();
                            return;
                        }

                        for (int i = 0; i < response.length(); i++) {
                            JSONObject obj = response.getJSONObject(i);

                            String date = obj.optString("Date", "");
                            String punchIn = obj.optString("PunchInTime", "-");
                            String punchOut = obj.optString("PunchOutTime", "-");
                            String late = obj.optString("LateDurationFormatted", "-");
                            String status = obj.optString("Status", "-");

                            Attendance att = new Attendance(date, punchIn, punchOut, late, status);
                            allAttendanceList.add(att);
                        }

                        attendanceList.addAll(allAttendanceList);
                        adapter.notifyDataSetChanged();

                    } catch (JSONException e) {
                        e.printStackTrace();
                        // ❌ Don’t show toast, just fail silently
                    }
                },
                error -> {
                    // ❌ Don’t show any message
                });

        queue.add(request);
    }





    private void filterAttendanceList() {
        try {
            Date from = sdf.parse(fromDate);
            Date to = sdf.parse(toDate);

            if (from == null || to == null) return;

            attendanceList.clear();
            for (Attendance att : allAttendanceList) {
                Date attDate = sdf.parse(att.getDate());
                if (attDate != null && !attDate.before(from) && !attDate.after(to)) {
                    attendanceList.add(att);
                }
            }

            adapter.notifyDataSetChanged();

            if (attendanceList.isEmpty()) {
                Toast.makeText(this, "No records found for selected dates", Toast.LENGTH_SHORT).show();
            }

        } catch (ParseException e) {
            e.printStackTrace();
            Toast.makeText(this, "Date parsing error", Toast.LENGTH_SHORT).show();
        }
    }
}