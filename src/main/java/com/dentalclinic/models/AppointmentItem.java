package com.dentalclinic.models;

public class AppointmentItem {
    private int serviceID;
    private String appointmentDate;
    private String serviceName;
    private String doctorName;
    private String status;
    public void setStatus(String status) {
        this.status = status;
    }
    public AppointmentItem(int serviceID, String appointmentDate, String serviceName, String doctorName, String status) {
        this.serviceID = serviceID;
        this.appointmentDate = appointmentDate;
        this.serviceName = serviceName;
        this.doctorName = doctorName;
        this.status = status;
    }
    public int getServiceID() { return serviceID; }
    public String getAppointmentDate() { return appointmentDate; }
    public String getServiceName() { return serviceName; }
    public String getDoctorName() { return doctorName; }
    public String getStatus() { return status; }
}