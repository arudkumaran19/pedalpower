package com.example.bikerentalsystem.model;

/**
 * NormalUser class represents a standard user in the bike rental system.
 * It extends the base User class with specific behaviors for normal users.
 */
public class NormalUser extends User {
    
    // Constants for normal user properties
    private static final double NORMAL_DISCOUNT = 0.0; // No discount for normal users
    private static final boolean HAS_PRIORITY = false; // No priority booking
    
    /**
     * Default constructor
     */
    public NormalUser() {
        super();
        setUserType("normal");
    }
    
    /**
     * Parameterized constructor
     */
    public NormalUser(int id, String firstName, String lastName, String email, String town, String password) {
        super(id, firstName, lastName, email, town, password, "normal");
    }
    
    /**
     * Convert from a general User to a NormalUser
     */
    public static NormalUser fromUser(User user) {
        NormalUser normalUser = new NormalUser();
        normalUser.setId(user.getId());
        normalUser.setFirstName(user.getFirstName());
        normalUser.setLastName(user.getLastName());
        normalUser.setEmail(user.getEmail());
        normalUser.setTown(user.getTown());
        normalUser.setPassword(user.getPassword());
        normalUser.setUserType("normal");
        return normalUser;
    }
    
    /**
     * Normal users don't get any discount
     */
    @Override
    public double calculateRentalDiscount() {
        return NORMAL_DISCOUNT;
    }
    
    /**
     * Normal users don't have priority booking
     */
    @Override
    public boolean hasPriorityBooking() {
        return HAS_PRIORITY;
    }
}
