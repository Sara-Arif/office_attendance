package com.example.verify;

public class Staff {
    private int staffId;
    private String name;
    private String email;
    private String mobile;
    private String address;
    private String dob;
    private String gender;
    private int companyId;
    private String imagePath;

    public Staff(int staffId, String name, String email, String mobile,
                 String address, String dob, String gender, int companyId, String imagePath) {
        this.staffId = staffId;
        this.name = name;
        this.email = email;
        this.mobile = mobile;
        this.address = address;
        this.dob = dob;
        this.gender = gender;
        this.companyId = companyId;
        this.imagePath = imagePath;
    }

    public int getStaffId() { return staffId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getMobile() { return mobile; }
    public String getAddress() { return address; }
    public String getDob() { return dob; }
    public String getGender() { return gender; }
    public int getCompanyId() { return companyId; }
    public String getImagePath() { return imagePath; }
}
