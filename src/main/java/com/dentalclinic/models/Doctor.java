package com.dentalclinic.models;

public class Doctor {
    private int doctorID;
    private String fullName;
    private String specialization;
    private int experienceYears;

    public Doctor(int doctorID, String fullName, String specialization, int experienceYears) {
        this.doctorID = doctorID;
        this.fullName = fullName;
        this.specialization = specialization;
        this.experienceYears = experienceYears;
    }

    public int getDoctorID() { return doctorID; }
    public String getFullName() { return fullName; }
    public String getSpecialization() { return specialization; }
    public int getExperienceYears() { return experienceYears; }

}