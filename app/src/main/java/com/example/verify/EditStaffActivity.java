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
import com.android.volley.toolbox.HttpHeaderParser;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class EditStaffActivity extends AppCompatActivity {

    EditText etName, etEmail, etMobile, etAddress, etDOB;
    RadioGroup radioGender;
    RadioButton rbMale, rbFemale;
    ImageView imgPhoto;
    Button btnSave;
    String imagePath;
    int staffId, companyId;

    private static final int PICK_IMAGE_REQUEST = 1;
    private Uri imageUri;

    private UrlSettings urlSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_staff);

        // Init URL settings
        urlSettings = UrlSettings.getInstance(this);

        // Initialize views
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etMobile = findViewById(R.id.etMobile);
        etAddress = findViewById(R.id.etAddress);
        etDOB = findViewById(R.id.etDOB);
        imgPhoto = findViewById(R.id.imgPhoto);
        btnSave = findViewById(R.id.btnSave);

        // Gender radio buttons
        radioGender = findViewById(R.id.radioGender);
        rbMale = findViewById(R.id.rbMale);
        rbFemale = findViewById(R.id.rbFemale);

        // Retrieve data from intent
        staffId = getIntent().getIntExtra("staffId", -1);
        companyId = getIntent().getIntExtra("companyId", -1);
        etName.setText(getIntent().getStringExtra("name"));
        etEmail.setText(getIntent().getStringExtra("email"));
        etMobile.setText(getIntent().getStringExtra("mobile"));
        etAddress.setText(getIntent().getStringExtra("address"));
        etDOB.setText(getIntent().getStringExtra("dob"));
        imagePath = getIntent().getStringExtra("imagePath");

        // Preselect gender
        String gender = getIntent().getStringExtra("gender");
        if ("Male".equalsIgnoreCase(gender)) {
            rbMale.setChecked(true);
        } else if ("Female".equalsIgnoreCase(gender)) {
            rbFemale.setChecked(true);
        }

        // Load existing image from server using UrlSettings
        String fullImageUrl = urlSettings.getBaseUrl() + imagePath;

        Glide.with(this)
                .load(fullImageUrl + "?t=" + System.currentTimeMillis()) // cache-busting
                .skipMemoryCache(true)
                .diskCacheStrategy(DiskCacheStrategy.NONE)
                .into(imgPhoto);

        // Date picker
        etDOB.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            DatePickerDialog dp = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                etDOB.setText(year + "-" + (month + 1) + "-" + dayOfMonth);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
            dp.show();
        });

        // Image picker on photo click
        imgPhoto.setOnClickListener(v -> openImagePicker());

        // Save button
        btnSave.setOnClickListener(v -> updateStaff());
    }

    private void openImagePicker() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Picture"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            Glide.with(this).load(imageUri).into(imgPhoto);
        }
    }

    private void updateStaff() {
        String url = urlSettings.getStaffEditUrl();

        VolleyMultipartRequest multipartRequest = new VolleyMultipartRequest(Request.Method.PUT, url,
                response -> {
                    Toast.makeText(EditStaffActivity.this, "Staff updated", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                },
                error -> {
                    Toast.makeText(EditStaffActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }) {
            @Override
            protected Response<NetworkResponse> parseNetworkResponse(NetworkResponse response) {
                return Response.success(response, HttpHeaderParser.parseCacheHeaders(response));
            }

            @Override
            public Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("StaffId", String.valueOf(staffId));
                params.put("CompanyId", String.valueOf(companyId));
                params.put("Name", etName.getText().toString());
                params.put("Email", etEmail.getText().toString());
                params.put("Mobile", etMobile.getText().toString());
                params.put("Address", etAddress.getText().toString());
                params.put("DOB", etDOB.getText().toString());

                String gender = rbMale.isChecked() ? "Male" : "Female";
                params.put("Gender", gender);

                return params;
            }

            @Override
            protected Map<String, DataPart> getByteData() {
                Map<String, DataPart> params = new HashMap<>();
                if (imageUri != null) {
                    try {
                        Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos);
                        params.put("file", new DataPart("staff.jpg", baos.toByteArray(), "image/jpeg"));
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                return params;
            }
        };

        Volley.newRequestQueue(this).add(multipartRequest);
    }
}
