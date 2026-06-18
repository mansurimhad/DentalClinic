package com.dentalclinic.models;

public class DoctorRatingItem {
    private int doctorID;
    private String fullName;
    private double rating;

    public DoctorRatingItem(int doctorID, String fullName, double rating) {
        this.doctorID = doctorID;
        this.fullName = fullName;
        this.rating = rating;
    }

    public int getDoctorID() { return doctorID; }
    public String getFullName() { return fullName; }
    public double getRating() { return rating; }
}