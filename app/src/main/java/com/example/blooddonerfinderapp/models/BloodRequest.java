package com.example.blooddonerfinderapp.models;

import java.io.Serializable;

public class BloodRequest implements Serializable {
    private int id;
    private int userId;
    private String patientName;
    private String bloodGroup;
    private String hospital;
    private String city;
    private int units;
    private String phone;
    private String description;
    private String status;

    public BloodRequest() {}

    public BloodRequest(int id, int userId, String patientName, String bloodGroup, String hospital, String city, int units, String phone, String description, String status) {
        this.id = id;
        this.userId = userId;
        this.patientName = patientName;
        this.bloodGroup = bloodGroup;
        this.hospital = hospital;
        this.city = city;
        this.units = units;
        this.phone = phone;
        this.description = description;
        this.status = status;
    }

    public BloodRequest(int userId, String patientName, String bloodGroup, String hospital, String city, int units, String phone, String description, String status) {
        this.userId = userId;
        this.patientName = patientName;
        this.bloodGroup = bloodGroup;
        this.hospital = hospital;
        this.city = city;
        this.units = units;
        this.phone = phone;
        this.description = description;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public String getHospital() {
        return hospital;
    }

    public void setHospital(String hospital) {
        this.hospital = hospital;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public int getUnits() {
        return units;
    }

    public void setUnits(int units) {
        this.units = units;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}