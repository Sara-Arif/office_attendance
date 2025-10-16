package com.example.verify;

public class StaffAttendanceModel {
    private int staffId;
    private String staffName, date, punchInTime, punchOutTime, lateDurationFormatted, status, companyName;

    public StaffAttendanceModel(int staffId, String staffName, String date, String punchInTime,
                                String punchOutTime, String lateDurationFormatted, String status, String companyName) {
        this.staffId = staffId;
        this.staffName = staffName;
        this.date = date;
        this.punchInTime = punchInTime;
        this.punchOutTime = punchOutTime;
        this.lateDurationFormatted = lateDurationFormatted;
        this.status = status;
        this.companyName = companyName;
    }

    public int getStaffId() { return staffId; }
    public String getStaffName() { return staffName; }
    public String getDate() { return date; }
    public String getPunchInTime() { return punchInTime; }
    public String getPunchOutTime() { return punchOutTime; }
    public String getLateDurationFormatted() { return lateDurationFormatted; }
    public String getStatus() { return status; }
    public String getCompanyName() { return companyName; }
}
