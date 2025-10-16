package com.example.verify;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.android.volley.*;
import com.android.volley.toolbox.*;
import com.bumptech.glide.Glide;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.*;

public class GlobalEditStaffActivity extends AppCompatActivity {

    EditText etStaffIdInput, etName, etEmail, etMobile, etAddress, etDOB;
    Button btnFetch, btnUpdate;
    ImageView imgPhoto;
    int staffId, companyId;
    String imagePath = "";
    byte[] imageBytes = null;

    RadioGroup rgGender;
    RadioButton rbMale, rbFemale;

    ActivityResultLauncher<Intent> imagePickerLauncher;
    private UrlSettings urlSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_global_edit_staff);

        // Initialize URL settings
        urlSettings = UrlSettings.getInstance(this);

        etStaffIdInput = findViewById(R.id.etStaffIdInput);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etMobile = findViewById(R.id.etMobile);
        etAddress = findViewById(R.id.etAddress);
        etDOB = findViewById(R.id.etDOB);

        rgGender = findViewById(R.id.rgGender);
        rbMale = findViewById(R.id.rbMale);
        rbFemale = findViewById(R.id.rbFemale);

        btnFetch = findViewById(R.id.btnFetch);
        btnUpdate = findViewById(R.id.btnUpdate);
        imgPhoto = findViewById(R.id.imgPhoto);

        enableEditFields(false);

        btnFetch.setOnClickListener(v -> fetchStaffById());
        btnUpdate.setOnClickListener(v -> updateStaff());

        etDOB.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            DatePickerDialog dp = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                etDOB.setText(year + "-" + (month + 1) + "-" + dayOfMonth);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
            dp.show();
        });

        // Image picker setup
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri selectedImageUri = result.getData().getData();
                        try {
                            Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), selectedImageUri);
                            imgPhoto.setImageBitmap(bitmap);
                            imageBytes = bitmapToBytes(bitmap);
                        } catch (IOException e) {
                            Toast.makeText(this, "Image selection failed", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );

        imgPhoto.setOnClickListener(v -> pickImageFromGallery());
    }

    private void enableEditFields(boolean enabled) {
        etName.setEnabled(enabled);
        etEmail.setEnabled(enabled);
        etMobile.setEnabled(enabled);
        etAddress.setEnabled(enabled);
        etDOB.setEnabled(enabled);
        rgGender.setEnabled(enabled);
        rbMale.setEnabled(enabled);
        rbFemale.setEnabled(enabled);
        btnUpdate.setEnabled(enabled);
        imgPhoto.setEnabled(enabled);
    }

    private void fetchStaffById() {
        String idInput = etStaffIdInput.getText().toString().trim();
        if (idInput.isEmpty()) {
            Toast.makeText(this, "Enter Staff ID", Toast.LENGTH_SHORT).show();
            return;
        }

        staffId = Integer.parseInt(idInput);
        String url = urlSettings.getStaffGetByIdUrl(staffId);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        etName.setText(response.getString("Name"));
                        etEmail.setText(response.getString("Email"));
                        etMobile.setText(response.getString("Mobile"));
                        etAddress.setText(response.getString("Address"));
                        etDOB.setText(response.getString("DOB"));
                        imagePath = response.getString("ImagePath");
                        companyId = response.getInt("CompanyId");

                        // Set gender radio button
                        String gender = response.getString("Gender");
                        if (gender.equalsIgnoreCase("Male")) {
                            rbMale.setChecked(true);
                        } else if (gender.equalsIgnoreCase("Female")) {
                            rbFemale.setChecked(true);
                        } else {
                            rgGender.clearCheck();
                        }

                        // Load image from server
                        Glide.with(this)
                                .load(urlSettings.getStaffImageUrl(imagePath))
                                .placeholder(R.mipmap.ic_launcher)
                                .into(imgPhoto);

                        enableEditFields(true);
                        Toast.makeText(this, "Staff loaded", Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        Toast.makeText(this, "Parse error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Staff not found", Toast.LENGTH_LONG).show()
        );

        Volley.newRequestQueue(this).add(request);
    }

    private void updateStaff() {
        String url = urlSettings.getStaffEditUrl();

        VolleyMultipartRequest multipartRequest = new VolleyMultipartRequest(Request.Method.PUT, url,
                response -> {
                    Toast.makeText(this, "Staff updated successfully", Toast.LENGTH_SHORT).show();

                    // ✅ Return result back to StaffRegisterActivity
                    Intent resultIntent = new Intent();
                    setResult(RESULT_OK, resultIntent);
                    finish(); // Close this activity and go back

                },
                error -> Toast.makeText(this, "Update failed", Toast.LENGTH_LONG).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("StaffId", String.valueOf(staffId));
                params.put("CompanyId", String.valueOf(companyId));
                params.put("Name", etName.getText().toString());
                params.put("Email", etEmail.getText().toString());
                params.put("Mobile", etMobile.getText().toString());
                params.put("Address", etAddress.getText().toString());
                params.put("DOB", etDOB.getText().toString());

                // ✅ Gender from RadioGroup
                String gender = rbMale.isChecked() ? "Male" : rbFemale.isChecked() ? "Female" : "";
                params.put("Gender", gender);

                params.put("ImagePath", imagePath); // fallback if no new image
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

    private void pickImageFromGallery() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 101);
            return;
        }
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        imagePickerLauncher.launch(intent);
    }

    private byte[] bitmapToBytes(Bitmap bitmap) {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, bos);
        return bos.toByteArray();
    }
}
