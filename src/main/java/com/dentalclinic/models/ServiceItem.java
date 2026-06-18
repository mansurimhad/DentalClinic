package com.dentalclinic.models;

public class ServiceItem {
    private int serviceID;
    private String serviceName;
    private String description;
    private double price;
    private String categoryName;
    private String doctorName;
    private double averageRating;
    private int reviewsCount;
    private String imageName;
    public ServiceItem(int serviceID, String serviceName, String description, double price,
                       String categoryName, String doctorName, double averageRating, int reviewsCount, String imageName) {
        this.serviceID = serviceID;
        this.serviceName = serviceName;
        this.description = description;
        this.price = price;
        this.categoryName = categoryName;
        this.doctorName = doctorName;
        this.averageRating = averageRating;
        this.reviewsCount = reviewsCount;
        this.imageName = imageName;
    }
    public String getImageName() {
        return imageName;
    }
    public int getServiceID() { return serviceID; }
    public String getServiceName() { return serviceName; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
    public String getCategoryName() { return categoryName; }
    public String getDoctorName() { return doctorName; }
    public double getAverageRating() { return averageRating; }
    public int getReviewsCount() { return reviewsCount; }
}