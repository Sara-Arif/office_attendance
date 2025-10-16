package com.example.verify;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.util.Log;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;

import org.json.JSONObject;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Calendar;
import java.util.Scanner;

public class RegisterActivity extends AppCompatActivity {

    EditText edtStaffId, edtName, edtEmail, edtMobile, edtAddress, edtDOB , edtCompanyId;
    Button btnRegister, btnChooseImage, btnFetch;
    ImageView imgPreview;
    TextView txtAndroidId;
    String androidId;
    Uri selectedImageUri;
    RadioGroup radioGender;
    RadioButton radioMale, radioFemale;

    static final int IMAGE_PICK_CODE = 1000;

    String registerUrl;
    String fetchUrl;
    String bindUrl;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_settings) {
                startActivity(new Intent(RegisterActivity.this, SettingsLoginActivity.class));
                return true;
            }
            return false;
        });
        edtDOB = findViewById(R.id.edtDOB);
        radioGender = findViewById(R.id.radioGender);
        radioMale = findViewById(R.id.radioMale);
        radioFemale = findViewById(R.id.radioFemale);






        androidId = getIntent().getStringExtra("androidId");

        // Load URLs
        UrlSettings urlSettings = UrlSettings.getInstance(this);
        registerUrl = urlSettings.getStaffRegisterUrl();
        bindUrl = urlSettings.getStaffBindDeviceUrl();

        // Bind UI elements
        edtStaffId = findViewById(R.id.edtStaffId);
        edtName = findViewById(R.id.edtName);
        edtEmail = findViewById(R.id.edtEmail);
        edtMobile = findViewById(R.id.edtMobile);
        edtAddress = findViewById(R.id.edtAddress);
        edtDOB = findViewById(R.id.edtDOB);
        edtCompanyId = findViewById(R.id.edtCompanyId);
        btnRegister = findViewById(R.id.btnRegister);
        btnChooseImage = findViewById(R.id.btnChooseImage);
        btnFetch = findViewById(R.id.btnFetch);
        imgPreview = findViewById(R.id.imgPreview);
        txtAndroidId = findViewById(R.id.txtAndroidId);

        txtAndroidId.setText("Android ID: " + androidId);

        btnChooseImage.setOnClickListener(v -> pickImageFromGallery());
        btnFetch.setOnClickListener(v -> fetchDetails());
        btnRegister.setOnClickListener(v -> registerOrBind());
        edtDOB.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog dpd = new DatePickerDialog(RegisterActivity.this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        // Format as yyyy-MM-dd
                        String dob = selectedYear + "-" + (selectedMonth + 1) + "-" + selectedDay;
                        edtDOB.setText(dob);
                    }, year, month, day);
            dpd.show();
        });

    }

    private void pickImageFromGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, IMAGE_PICK_CODE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == IMAGE_PICK_CODE && resultCode == Activity.RESULT_OK && data != null) {
            selectedImageUri = data.getData();
            imgPreview.setImageURI(selectedImageUri);
        }
    }

    private void fetchDetails() {
        String staffIdStr = edtStaffId.getText().toString().trim();
        if (staffIdStr.isEmpty()) {
            Toast.makeText(this, "Enter Staff ID", Toast.LENGTH_SHORT).show();
            return;
        }

        int staffId = Integer.parseInt(staffIdStr);
        String fetchUrlDynamic = UrlSettings.getInstance(this).getStaffGetByIdUrl(staffId);

        new Thread(() -> {
            try {
                URL url = new URL(fetchUrlDynamic);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("Accept", "application/json");

                if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                    Scanner sc = new Scanner(conn.getInputStream());
                    StringBuilder sb = new StringBuilder();
                    while (sc.hasNext()) sb.append(sc.nextLine());
                    sc.close();

                    JSONObject obj = new JSONObject(sb.toString());
                    runOnUiThread(() -> {
                        edtName.setText(obj.optString("Name", ""));
                        edtEmail.setText(obj.optString("Email", ""));
                        edtMobile.setText(obj.optString("Mobile", ""));
                        edtAddress.setText(obj.optString("Address", ""));
                        edtDOB.setText(obj.optString("DOB", ""));
                        String gender = obj.optString("Gender", "");
                        if (gender.equalsIgnoreCase("Male")) {
                            radioMale.setChecked(true);
                        } else if (gender.equalsIgnoreCase("Female")) {
                            radioFemale.setChecked(true);
                        }
                        edtCompanyId.setText(String.valueOf(obj.optInt("CompanyId", 0)));

                        String imagePath = obj.optString("ImagePath", "");
                        if (!imagePath.isEmpty()) {
                            String imageUrl = UrlSettings.getInstance(this).getStaffImageUrl(imagePath);
                            Glide.with(this).load(imageUrl).into(imgPreview);
                        }
                    });
                } else {
                    runOnUiThread(() -> Toast.makeText(this, "No record found", Toast.LENGTH_SHORT).show());
                }
                conn.disconnect();
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this, "Fetch failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void registerOrBind() {
        if (!edtStaffId.getText().toString().trim().isEmpty()) {
            bindDevice();
        } else {
            registerStaff();
        }
    }

    private void registerStaff() {
        new Thread(() -> {
            HttpURLConnection conn = null;
            try {
                String boundary = "===" + System.currentTimeMillis() + "===";
                String lineEnd = "\r\n";
                String twoHyphens = "--";

                URL url = new URL(registerUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Connection", "Keep-Alive");
                conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);
                conn.setDoInput(true);
                conn.setDoOutput(true);
                conn.setUseCaches(false);

                OutputStream os = conn.getOutputStream();

                // Text fields
                writeFormField(os, boundary, "androidId", androidId);
                writeFormField(os, boundary, "Name", edtName.getText().toString().trim());
                writeFormField(os, boundary, "Email", edtEmail.getText().toString().trim());
                writeFormField(os, boundary, "Mobile", edtMobile.getText().toString().trim());
                writeFormField(os, boundary, "Address", edtAddress.getText().toString().trim());
                writeFormField(os, boundary, "DOB", edtDOB.getText().toString().trim());
                String gender = radioMale.isChecked() ? "Male" : "Female";
                writeFormField(os, boundary, "Gender", gender);
                writeFormField(os, boundary, "CompanyId", edtCompanyId.getText().toString().trim());

                // Image file if selected
                if (selectedImageUri != null) {
                    writeFileField(os, boundary, "file", selectedImageUri);
                }

                os.write((twoHyphens + boundary + twoHyphens + lineEnd).getBytes());
                os.flush();
                os.close();

                int responseCode = conn.getResponseCode();
                Log.d("RegisterActivity", "Register HTTP Response Code: " + responseCode);

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    Scanner sc = new Scanner(conn.getInputStream());
                    StringBuilder sb = new StringBuilder();
                    while (sc.hasNext()) sb.append(sc.nextLine());
                    sc.close();

                    JSONObject obj = new JSONObject(sb.toString());
                    int staffId = obj.optInt("StaffId", obj.optInt("staffId", 0));

                    if (staffId > 0) {
                        runOnUiThread(() -> {
                            edtStaffId.setText(String.valueOf(staffId));
                            Toast.makeText(this, "Registered! Binding device...", Toast.LENGTH_SHORT).show();
                        });

                        if (bindDeviceSync(staffId)) {
                            runOnUiThread(() -> {
                                Intent intent = new Intent(RegisterActivity.this, StaffInfoActivity.class);
                                intent.putExtra("staffId", staffId);
                                startActivity(intent);
                                finish();
                            });
                        }
                    } else {
                        runOnUiThread(() ->
                                Toast.makeText(this, "Register failed: No StaffId returned", Toast.LENGTH_LONG).show()
                        );
                    }
                } else {
                    runOnUiThread(() ->
                            Toast.makeText(this, "Server error: " + responseCode, Toast.LENGTH_LONG).show()
                    );
                }

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
            } finally {
                if (conn != null) conn.disconnect();
            }
        }).start();
    }

    private void bindDevice() {
        int staffId = Integer.parseInt(edtStaffId.getText().toString().trim());
        bindDeviceSync(staffId);
    }

    private boolean bindDeviceSync(int staffId) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(bindUrl);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

            String body = "androidId=" + androidId + "&staffId=" + staffId;
            conn.getOutputStream().write(body.getBytes());
            conn.getOutputStream().flush();

            if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                SharedPrefManager.getInstance(this).saveInt("BoundStaffId", staffId);
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (conn != null) conn.disconnect();
        }
        return false;
    }

    private void writeFormField(OutputStream os, String boundary, String fieldName, String value) throws Exception {
        String lineEnd = "\r\n";
        String twoHyphens = "--";
        os.write((twoHyphens + boundary + lineEnd).getBytes());
        os.write(("Content-Disposition: form-data; name=\"" + fieldName + "\"" + lineEnd).getBytes());
        os.write(("Content-Type: text/plain; charset=UTF-8" + lineEnd).getBytes());
        os.write(lineEnd.getBytes());
        os.write(value.getBytes());
        os.write(lineEnd.getBytes());
    }

    private void writeFileField(OutputStream os, String boundary, String fieldName, Uri fileUri) throws Exception {
        String lineEnd = "\r\n";
        String twoHyphens = "--";
        String fileName = getFileName(fileUri);

        os.write((twoHyphens + boundary + lineEnd).getBytes());
        os.write(("Content-Disposition: form-data; name=\"" + fieldName + "\"; filename=\"" + fileName + "\"" + lineEnd).getBytes());
        os.write(("Content-Type: image/jpeg" + lineEnd).getBytes());
        os.write(("Content-Transfer-Encoding: binary" + lineEnd).getBytes());
        os.write(lineEnd.getBytes());

        InputStream inputStream = getContentResolver().openInputStream(fileUri);
        byte[] buffer = new byte[4096];
        int bytesRead;
        while ((bytesRead = inputStream.read(buffer)) != -1) {
            os.write(buffer, 0, bytesRead);
        }
        inputStream.close();
        os.write(lineEnd.getBytes());
    }

    private String getFileName(Uri uri) {
        String result = "image.jpg";
        if (uri.getScheme().equals("content")) {
            try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (nameIndex != -1) {
                        result = cursor.getString(nameIndex);
                    }
                }
            }
        }
        return result;
    }
}