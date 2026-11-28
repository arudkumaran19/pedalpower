package com.example.bikerentalsystem.model;

public class Driver {
    private String driverId;
    private String driverName;
    private String driverEmail;
    private String driverImagePath;
    private String licenseNumber;
    private String contactNumber;
    private boolean isAvailable;
    private String rideHistory;

    public Driver() {}

    public Driver(String driverId, String driverName, String driverEmail, String driverImagePath,
                  String licenseNumber, String contactNumber) {
        this.driverId = driverId;
        this.driverName = driverName;
        this.driverEmail = driverEmail;
        this.driverImagePath = driverImagePath;
        this.licenseNumber = licenseNumber;
        this.contactNumber = contactNumber;
        this.isAvailable = true;
        this.rideHistory = "No rides yet";
    }

    // Getters and Setters
    public String getDriverId() { return driverId; }
    public void setDriverId(String driverId) { this.driverId = driverId; }
    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }
    public String getDriverEmail() { return driverEmail; }
    public void setDriverEmail(String driverEmail) { this.driverEmail = driverEmail; }
    public String getDriverImagePath() { return driverImagePath; }
    public void setDriverImagePath(String driverImagePath) { this.driverImagePath = driverImagePath; }
    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }
    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }
    public String getRideHistory() { return rideHistory; }
    public void setRideHistory(String rideHistory) { this.rideHistory = rideHistory; }

    @Override
    public String toString() {
        return driverId + "," + driverName + "," + driverEmail + "," + driverImagePath + "," +
                licenseNumber + "," + contactNumber + "," + isAvailable + "," + rideHistory;
    }
}