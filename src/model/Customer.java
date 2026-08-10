package model;

import java.sql.Timestamp;

public class Customer {
    private int customerId;
    private String fullName;
    private String dob; // YYYY-MM-DD
    private String mobile;
    private String email;
    private String address;
    private String idProof; // Aadhar / PAN
    private Timestamp createdAt;

    public Customer() {}

    public Customer(int customerId, String fullName, String dob, String mobile, String email, String address, String idProof, Timestamp createdAt) {
        this.customerId = customerId;
        this.fullName = fullName;
        this.dob = dob;
        this.mobile = mobile;
        this.email = email;
        this.address = address;
        this.idProof = idProof;
        this.createdAt = createdAt;
    }

    public Customer(String fullName, String dob, String mobile, String email, String address, String idProof) {
        this.fullName = fullName;
        this.dob = dob;
        this.mobile = mobile;
        this.email = email;
        this.address = address;
        this.idProof = idProof;
    }

    // Getters and Setters
    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getDob() {
        return dob;
    }

    public void setDob(String dob) {
        this.dob = dob;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getIdProof() {
        return idProof;
    }

    public void setIdProof(String idProof) {
        this.idProof = idProof;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return fullName + " (ID: " + customerId + ")";
    }
}
