package com.example.bikerentalsystem.model;

public class Feedback {
    private Long id;
    private String userName;
    private String bikeType;
    private String comment;
    private int rating; // 1 to 5

    public Feedback() {}

    public Feedback(Long id, String comment, int rating) {
        this.id = id;
        this.comment = comment;
        this.rating = rating;
    }
    
    public Feedback(Long id, String userName, String bikeType, String comment, int rating) {
        this.id = id;
        this.userName = userName;
        this.bikeType = bikeType;
        this.comment = comment;
        this.rating = rating;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getBikeType() { return bikeType; }
    public void setBikeType(String bikeType) { this.bikeType = bikeType; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
}