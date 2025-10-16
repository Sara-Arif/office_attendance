package com.example.verify;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

public class UrlSettings {

    private static final String PREFS_NAME = "UrlPrefs";
    private static final String KEY_BASE_URL = "baseUrl";

    private static UrlSettings instance;
    private final SharedPreferences prefs;

    private UrlSettings(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized UrlSettings getInstance(Context context) {
        if (instance == null) {
            instance = new UrlSettings(context.getApplicationContext());
        }
        return instance;
    }

    // --- Base URL handling ---
    public String getBaseUrl() {
        // Always return something (user saved or fallback)
        return prefs.getString(KEY_BASE_URL, "http://default-url.com");
    }

    public void setBaseUrl(String url) {
        prefs.edit().putString(KEY_BASE_URL, url).apply();
    }

    public boolean hasBaseUrl() {
        // ✅ Only true if the user has explicitly saved a value
        return prefs.contains(KEY_BASE_URL) && !TextUtils.isEmpty(prefs.getString(KEY_BASE_URL, ""));
    }

    // --- Attendance URLs ---
    public String getMarkAttendanceUrl() {
        return getBaseUrl() + "/Attendance/Mark";
    }


    public String getAttendanceByCompanyUrl(String companyId, String fromDate, String toDate) {
        return getBaseUrl() + "/Company/ListByCompany/" + companyId
                + "?from=" + fromDate + "&to=" + toDate;
    }

    // --- Company URLs ---
    public String getCompanyGetByIdUrl(String companyId) {
        return getBaseUrl() + "/Company/GetById/" + companyId;
    }

    public String getCompanyListUrl() {
        return getBaseUrl() + "/Company/List";
    }

    public String getCompanyEditUrl() {
        return getBaseUrl() + "/Company/Edit";
    }

    public String getCompanyAddUrl() {
        return getBaseUrl() + "/Company/Add";
    }

    // --- Staff URLs ---
    public String getStaffGetByIdUrl(int staffId) {
        return getBaseUrl() + "/Staff/GetById/" + staffId;
    }

    public String getStaffEditUrl() {
        return getBaseUrl() + "/Staff/Edit";
    }

    public String getStaffImageUrl(String imagePath) {
        return getBaseUrl() + "/" + imagePath;
    }

    public String getStaffListUrl() {
        return getBaseUrl() + "/Staff/List";
    }

    public String getStaffRegisterUrl() {
        return getBaseUrl() + "/Staff/CheckOrRegister";
    }

    public String getStaffBindDeviceUrl() {
        return getBaseUrl() + "/Staff/BindDevice";
    }

    public String getCheckDeviceUrl() {
        return getBaseUrl() + "/Staff/CheckDevice";
    }

    // --- SuperUser ---
    public String getSuperUserLoginUrl() {
        return getBaseUrl() + "/SuperUser/Login";
    }

    // --- Optional: Clear saved URL (reset to default) ---
    public void clearBaseUrl() {
        prefs.edit().remove(KEY_BASE_URL).apply();
    }
}