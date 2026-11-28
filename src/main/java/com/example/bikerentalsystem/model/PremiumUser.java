package com.example.bikerentalsystem.model;

/**
 * PremiumUser class represents a premium user in the bike rental system.
 * It extends the base User class with enhanced benefits for premium users.
 */
public class PremiumUser extends User {
    
    // Constants for premium user properties
    private static final double PREMIUM_DISCOUNT = 0.15; // 15% discount for premium users
    private static final boolean HAS_PRIORITY = true; // Priority booking enabled
    
    // Additional premium user properties
    private int loyaltyPoints;
    private String membershipTier; // "silver", "gold", "platinum"
    
    /**
     * Default constructor
     */
    public PremiumUser() {
        super();
        setUserType("premium");
        this.loyaltyPoints = 0;
        this.membershipTier = "silver";
    }
    
    /**
     * Parameterized constructor
     */
    public PremiumUser(int id, String firstName, String lastName, String email, String town, String password) {
        super(id, firstName, lastName, email, town, password, "premium");
        this.loyaltyPoints = 0;
        this.membershipTier = "silver";
    }
    
    /**
     * Full parameterized constructor with premium-specific properties
     */
    public PremiumUser(int id, String firstName, String lastName, String email, String town, String password, 
                      int loyaltyPoints, String membershipTier) {
        super(id, firstName, lastName, email, town, password, "premium");
        this.loyaltyPoints = loyaltyPoints;
        this.membershipTier = membershipTier;
    }
    
    /**
     * Convert from a general User to a PremiumUser
     */
    public static PremiumUser fromUser(User user) {
        PremiumUser premiumUser = new PremiumUser();
        premiumUser.setId(user.getId());
        premiumUser.setFirstName(user.getFirstName());
        premiumUser.setLastName(user.getLastName());
        premiumUser.setEmail(user.getEmail());
        premiumUser.setTown(user.getTown());
        premiumUser.setPassword(user.getPassword());
        premiumUser.setUserType("premium");
        return premiumUser;
    }
    
    /**
     * Premium users get a discount on rentals
     */
    @Override
    public double calculateRentalDiscount() {
        // Additional discount based on membership tier
        double tierBonus = 0.0;
        switch (membershipTier.toLowerCase()) {
            case "gold":
                tierBonus = 0.05;
                break;
            case "platinum":
                tierBonus = 0.10;
                break;
            default: // silver
                tierBonus = 0.0;
        }
        return PREMIUM_DISCOUNT + tierBonus;
    }
    
    /**
     * Premium users have priority booking
     */
    @Override
    public boolean hasPriorityBooking() {
        return HAS_PRIORITY;
    }
    
    /**
     * Add loyalty points after a ride or rental
     */
    public void addLoyaltyPoints(int points) {
        this.loyaltyPoints += points;
        updateMembershipTier();
    }
    
    /**
     * Update membership tier based on loyalty points
     */
    private void updateMembershipTier() {
        if (loyaltyPoints >= 1000) {
            membershipTier = "platinum";
        } else if (loyaltyPoints >= 500) {
            membershipTier = "gold";
        } else {
            membershipTier = "silver";
        }
    }
    
    // Getters and setters for additional properties
    
    public int getLoyaltyPoints() {
        return loyaltyPoints;
    }
    
    public void setLoyaltyPoints(int loyaltyPoints) {
        this.loyaltyPoints = loyaltyPoints;
        updateMembershipTier();
    }
    
    public String getMembershipTier() {
        return membershipTier;
    }
    
    public void setMembershipTier(String membershipTier) {
        this.membershipTier = membershipTier;
    }
}
