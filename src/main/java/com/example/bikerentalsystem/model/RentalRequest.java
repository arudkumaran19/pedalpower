package com.example.bikerentalsystem.model;

public class RentalRequest {
    private Long id;
    private String userName;
    private Integer userId; // Added to link with User objects
    private String userType; // Added to track user type (normal or premium)
    private String bikeType; // "Electric" or "Manual"
    private String status; // "Pending", "Assigned", "Cancelled"
    private double rentalPrice; // Base price before discount
    private double discountedPrice; // Price after applying user discount

    public RentalRequest() {}

    public RentalRequest(Long id, String userName, String bikeType, String status) {
        this.id = id;
        this.userName = userName;
        this.bikeType = bikeType;
        this.status = status;
        this.userType = "normal"; // Default to normal user
    }
    
    public RentalRequest(Long id, String userName, Integer userId, String userType, String bikeType, String status) {
        this.id = id;
        this.userName = userName;
        this.userId = userId;
        this.userType = userType;
        this.bikeType = bikeType;
        this.status = status;
    }

    // Getters and Setters (Encapsulation)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getUserType() { return userType; }
    public void setUserType(String userType) { this.userType = userType; }
    public String getBikeType() { return bikeType; }
    public void setBikeType(String bikeType) { this.bikeType = bikeType; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public double getRentalPrice() { return rentalPrice; }
    public void setRentalPrice(double rentalPrice) { 
        this.rentalPrice = rentalPrice;
        // Recalculate discounted price when rental price changes
        calculateDiscountedPrice();
    }
    public double getDiscountedPrice() { return discountedPrice; }
    public void setDiscountedPrice(double discountedPrice) { this.discountedPrice = discountedPrice; }
    
    /**
     * Calculate the discounted price
     * Note: No premium user discounts are applied anymore
     */
    public void calculateDiscountedPrice() {
        // No discounts applied - all users are treated equally
        this.discountedPrice = this.rentalPrice;
    }
}