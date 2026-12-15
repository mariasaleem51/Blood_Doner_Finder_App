package com.example.blooddonerfinderapp.models;

import java.io.Serializable;

public class Donor implements Serializable {
    private int id;
    private int userId;
    private String name;
    private int age;
    private String bloodGroup;
    private String phone;
    private String city;
    private String address;
    private String availability;

    public Donor() {}

    public Donor(int id, int userId, String name, int age, String bloodGroup, String phone, String city, String address, String availability) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.age = age;
        this.bloodGroup = bloodGroup;
        this.phone = phone;
        this.city = city;
        this.address = address;
        this.availability = availability;
    }

    public Donor(int userId, String name, int age, String bloodGroup, String phone, String city, String address, String availability) {
        this.userId = userId;
        this.name = name;
        this.age = age;
        this.bloodGroup = bloodGroup;
        this.phone = phone;
        this.city = city;
        this.address = address;
        this.availability = availability;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getAvailability() {
        return availability;
    }

    public void setAvailability(String availability) {
        this.availability = availability;
    }
}