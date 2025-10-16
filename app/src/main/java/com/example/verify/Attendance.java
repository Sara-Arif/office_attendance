package com.example.verify;

public class Attendance {
    private String date;
    private String punchIn;
    private String punchOut;
    private String late;
    private String status;

    public Attendance(String date, String punchIn, String punchOut, String late, String status) {
        this.date = date;
        this.punchIn = punchIn;
        this.punchOut = punchOut;
        this.late = late;
        this.status = status;
    }

    public String getDate() { return date; }
    public String getPunchIn() { return punchIn; }
    public String getPunchOut() { return punchOut; }
    public String getLate() { return late; }
    public String getStatus() { return status; }
}
