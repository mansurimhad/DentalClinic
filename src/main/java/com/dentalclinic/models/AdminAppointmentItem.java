package com.dentalclinic.models;

public class AdminAppointmentItem {
    private int appointmentID;
    private String patientName;
    private String serviceName;
    private String appointmentDate;
    private String status;

    public AdminAppointmentItem(int appointmentID, String patientName, String serviceName, String appointmentDate, String status) {
        this.appointmentID = appointmentID;
        this.patientName = patientName;
        this.serviceName = serviceName;
        this.appointmentDate = appointmentDate;
        this.status = status;
    }

    public int getAppointmentID() { return appointmentID; }
    public String getPatientName() { return patientName; }
    public String getServiceName() { return serviceName; }
    public String getAppointmentDate() { return appointmentDate; }
    public String getStatus() { return status; }
}