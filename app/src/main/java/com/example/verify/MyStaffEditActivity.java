package com.example.verify;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.android.volley.Request;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class MyStaffEditActivity extends AppCompatActivity {

    EditText edtStaffId, edtName, edtEmail, edtMobile, edtAddress, edtDOB;
    RadioGroup radioGender;
    RadioButton radioMale, radioFemale;
    ImageView imgProfile;
    Button btnChangeImage, btnSave;

    Uri selectedImageUri = null;
    byte[] imageBytes = null;

    int staffId;
    int companyId = 0;

    String imagePath = "";

    ActivityResultLauncher<Intent> imagePickerLauncher;

    UrlSettings urlSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_staff_edit);

        edtStaffId = findViewById(R.id.edtStaffId);
        edtName = findViewById(R.id.edtName);
        edtEmail = findViewById(R.id.edtEmail);
        edtMobile = findViewById(R.id.edtMobile);
        edtAddress = findViewById(R.id.edtAddress);
        edtDOB = findViewById(R.id.edtDOB);

        radioGender = findViewById(R.id.radioGender);
        radioMale = findViewById(R.id.radioMale);
        radioFemale = findViewById(R.id.radioFemale);

        imgProfile = findViewById(R.id.imgProfile);
        btnChangeImage = findViewById(R.id.btnChangeImage);
        btnSave = findViewById(R.id.btnSave);

        // Disable editing StaffId
        edtStaffId.setEnabled(false);

        // Init UrlSettings
        urlSettings = UrlSettings.getInstance(this);

        staffId = getIntent().getIntExtra("staffId", 0);
        if (staffId == 0) {
            Toast.makeText(this, "Invalid Staff ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupImagePicker();

        btnChangeImage.setOnClickListener(v -> pickImageFromGallery());

        btnSave.setOnClickListener(v -> updateStaff());

        // 📅 Open DatePicker on DOB click
        edtDOB.setOnClickListener(v -> {
            final Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            new DatePickerDialog(this, (view, y, m, d) -> {
                edtDOB.setText(d + "/" + (m + 1) + "/" + y);
            }, year, month, day).show();
        });

        fetchStaffDetails();
    }

    private void setupImagePicker() {
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        selectedImageUri = result.getData().getData();
                        try {
                            Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), selectedImageUri);
                            imgProfile.setImageBitmap(bitmap);
                            imageBytes = bitmapToBytes(bitmap);
                        } catch (IOException e) {
                            Toast.makeText(this, "Failed to load selected image", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );
    }

    private void pickImageFromGallery() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 101);
            return;
        }
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        imagePickerLauncher.launch(intent);
    }

    private void fetchStaffDetails() {
        String url = urlSettings.getStaffGetByIdUrl(staffId);

        com.android.volley.toolbox.JsonObjectRequest request =
                new com.android.volley.toolbox.JsonObjectRequest(Request.Method.GET, url, null,
                        response -> {
                            try {
                                edtStaffId.setText(String.valueOf(staffId));
                                edtName.setText(response.getString("Name"));
                                edtEmail.setText(response.getString("Email"));
                                edtMobile.setText(response.getString("Mobile"));
                                edtAddress.setText(response.getString("Address"));
                                edtDOB.setText(response.getString("DOB"));
                                imagePath = response.getString("ImagePath");
                                companyId = response.getInt("CompanyId");

                                // set gender
                                String gender = response.getString("Gender");
                                if ("Male".equalsIgnoreCase(gender)) {
                                    radioMale.setChecked(true);
                                } else if ("Female".equalsIgnoreCase(gender)) {
                                    radioFemale.setChecked(true);
                                }

                                // Load image using Glide
                                if (imagePath != null && !imagePath.isEmpty()) {
                                    Glide.with(this)
                                            .load(urlSettings.getStaffImageUrl(imagePath))
                                            .placeholder(R.mipmap.ic_launcher)
                                            .into(imgProfile);
                                }
                            } catch (Exception e) {
                                Toast.makeText(this, "Failed to parse staff data", Toast.LENGTH_SHORT).show();
                            }
                        },
                        error -> Toast.makeText(this, "Failed to load staff details", Toast.LENGTH_SHORT).show()
                );

        Volley.newRequestQueue(this).add(request);
    }

    private void updateStaff() {
        String url = urlSettings.getStaffEditUrl();

        VolleyMultipartRequest multipartRequest = new VolleyMultipartRequest(Request.Method.PUT, url,
                response -> {
                    Toast.makeText(this, "Staff updated successfully", Toast.LENGTH_SHORT).show();

                    // Navigate to StaffInfoActivity after update
                    Intent intent = new Intent(MyStaffEditActivity.this, StaffInfoActivity.class);
                    intent.putExtra("staffId", staffId);
                    startActivity(intent);

                    finish();
                },
                error -> Toast.makeText(this, "Update failed", Toast.LENGTH_LONG).show()) {

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("StaffId", String.valueOf(staffId));
                params.put("Name", edtName.getText().toString());
                params.put("Email", edtEmail.getText().toString());
                params.put("Mobile", edtMobile.getText().toString());
                params.put("Address", edtAddress.getText().toString());
                params.put("DOB", edtDOB.getText().toString());

                // gender from radio
                String gender = radioMale.isChecked() ? "Male" : "Female";
                params.put("Gender", gender);

                params.put("CompanyId", String.valueOf(companyId));
                params.put("ImagePath", imagePath); // fallback if no new image selected
                return params;
            }

            @Override
            protected Map<String, DataPart> getByteData() {
                Map<String, DataPart> params = new HashMap<>();
                if (imageBytes != null) {
                    params.put("ImageFile", new DataPart("staff_" + staffId + ".jpg", imageBytes, "image/jpeg"));
                }
                return params;
            }
        };

        Volley.newRequestQueue(this).add(multipartRequest);
    }

    private byte[] bitmapToBytes(Bitmap bitmap) {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, bos);
        return bos.toByteArray();
    }
}
