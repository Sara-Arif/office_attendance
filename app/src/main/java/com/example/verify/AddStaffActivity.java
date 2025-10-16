package com.example.verify;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.*;
import com.android.volley.toolbox.Volley;
import com.android.volley.NetworkResponse;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class AddStaffActivity extends AppCompatActivity {

    EditText etName, etEmail, etMobile, etAddress, etDOB, etCompanyId;
    RadioGroup rgGender;

    ImageView imgPhoto;
    Button btnSave;
    Bitmap selectedBitmap = null;
    static final int PICK_IMAGE_REQUEST = 1;

    UrlSettings urlSettings;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_staff);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etMobile = findViewById(R.id.etMobile);
        etAddress = findViewById(R.id.etAddress);
        etDOB = findViewById(R.id.etDOB);
        rgGender = findViewById(R.id.rgGender);
        etCompanyId = findViewById(R.id.etCompanyId);
        imgPhoto = findViewById(R.id.imgPhoto);
        btnSave = findViewById(R.id.btnSave);

        // Initialize UrlSettings instance
        urlSettings = UrlSettings.getInstance(this);

        // Date picker for DOB
        etDOB.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            new DatePickerDialog(AddStaffActivity.this, (view, year, month, day) -> {
                String dob = year + "-" + (month + 1) + "-" + day;
                etDOB.setText(dob);
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
        });

        imgPhoto.setOnClickListener(v -> openImageChooser());

        btnSave.setOnClickListener(v -> {
            if (selectedBitmap == null) {
                Toast.makeText(this, "Please select a photo", Toast.LENGTH_SHORT).show();
                return;
            }

            // Get selected gender
            int selectedId = rgGender.getCheckedRadioButtonId();
            String gender = "";
            if (selectedId != -1) {
                RadioButton rb = findViewById(selectedId);
                gender = rb.getText().toString();
            }

            if (gender.isEmpty()) {
                Toast.makeText(this, "Please select gender", Toast.LENGTH_SHORT).show();
                return;
            }

            uploadStaff(gender);
        });
    }

    private void openImageChooser() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "Select Picture"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            try {
                selectedBitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
                imgPhoto.setImageBitmap(selectedBitmap);
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private byte[] getBitmapBytes(Bitmap bitmap) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos);
        return baos.toByteArray();
    }

    private void uploadStaff(String gender) {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String mobile = etMobile.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String dob = etDOB.getText().toString().trim();
        String companyId = etCompanyId.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || mobile.isEmpty() || address.isEmpty() ||
                dob.isEmpty() || gender.isEmpty() || companyId.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        byte[] imageBytes = getBitmapBytes(selectedBitmap);

        String url = urlSettings.getBaseUrl() + "/Staff/Adminstaff";

        VolleyMultipartRequest multipartRequest = new VolleyMultipartRequest(
                Request.Method.POST,
                url,
                new Response.Listener<NetworkResponse>() {
                    @Override
                    public void onResponse(NetworkResponse response) {
                        try {
                            String json = new String(response.data);
                            JSONObject obj = new JSONObject(json);

                            if (obj.has("staffId")) {
                                Toast.makeText(AddStaffActivity.this, "Staff Registered! ID: " + obj.getInt("staffId"), Toast.LENGTH_LONG).show();
                            } else if (obj.has("message")) {
                                Toast.makeText(AddStaffActivity.this, obj.getString("message"), Toast.LENGTH_LONG).show();
                            } else {
                                Toast.makeText(AddStaffActivity.this, "Staff Registered", Toast.LENGTH_LONG).show();
                            }

                            // Notify parent activity to refresh
                            setResult(RESULT_OK);
                            finish();

                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(AddStaffActivity.this, "Response parse error", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                error -> {
                    String msg = error.getMessage();
                    Toast.makeText(AddStaffActivity.this, "Upload error: " + (msg != null ? msg : "Unknown error"), Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("Name", name);
                params.put("Email", email);
                params.put("Mobile", mobile);
                params.put("Address", address);
                params.put("DOB", dob);
                params.put("Gender", gender);
                params.put("CompanyId", companyId);
                return params;
            }

            @Override
            protected Map<String, DataPart> getByteData() {
                Map<String, DataPart> data = new HashMap<>();
                if (imageBytes != null && imageBytes.length > 0) {
                    data.put("file", new DataPart("photo.jpg", imageBytes, "image/jpeg"));
                }
                return data;
            }
        };

        multipartRequest.setRetryPolicy(new DefaultRetryPolicy(
                30000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(multipartRequest);
    }
}
