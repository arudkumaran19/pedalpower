package com.example.bikerentalsystem.model;

public class User {
    private int id;
    private String firstName;
    private String lastName;
    private String email;
    private String town;
    private String password;
    private String userType;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTown() {
        return town;
    }

    public void setTown(String town) {
        this.town = town;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getUserType() {
        return userType;
    }
    
    public void setUserType(String userType) {
        this.userType = userType;
    }
    
    /**
     * Default constructor
     */
    public User() {
        // Default constructor
    }
    
    /**
     * Parameterized constructor
     */
    public User(int id, String firstName, String lastName, String email, String town, String password, String userType) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.town = town;
        this.password = password;
        this.userType = userType;
    }
    
    /**
     * Calculate rental discount - to be overridden by subclasses
     */
    public double calculateRentalDiscount() {
        return 0.0; // Default implementation returns no discount
    }
    
    /**
     * Check if user has priority booking - to be overridden by subclasses
     */
    public boolean hasPriorityBooking() {
        return false; // Default implementation returns no priority
    }
}
