
package com.example.bikerentalsystem.service;

import com.example.bikerentalsystem.model.Feedback;
import org.springframework.stereotype.Service;
import java.io.*;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class FeedbackService {
    // File paths for data storage
    private static final String DATA_DIR_PATH = "data";
    private static final String FEEDBACKS_FILE_NAME = "feedbacks.txt";

    public FeedbackService() {
        ensureDataFileExists();
    }

    // Get the absolute path to the resources directory
    private String getResourcePath(String relativePath) {
        try {
            File resourcesDir = new File("src/main/resources");
            if (!resourcesDir.exists()) {
                resourcesDir = new File("bikerentalsystem/src/main/resources");
            }
            if (!resourcesDir.exists()) {
                // Try to find the absolute path using class loader
                URL resource = getClass().getClassLoader().getResource("");
                if (resource != null) {
                    String path = resource.getPath();
                    if (path.contains("/target/classes")) {
                        path = path.replace("/target/classes", "/src/main/resources");
                        resourcesDir = new File(path);
                    }
                }
            }
            File file = new File(resourcesDir, relativePath);
            System.out.println("Feedback resource path: " + file.getAbsolutePath());
            return file.getAbsolutePath();
        } catch (Exception e) {
            System.err.println("Error resolving resource path: " + e.getMessage());
            e.printStackTrace();
            return relativePath; // Fallback to relative path
        }
    }

    private String getFeedbacksFilePath() {
        return getResourcePath(DATA_DIR_PATH + "/" + FEEDBACKS_FILE_NAME);
    }

    private void ensureDataFileExists() {
        String feedbacksFilePath = getFeedbacksFilePath();
        File dataFile = new File(feedbacksFilePath);
        File dataDir = dataFile.getParentFile();

        if (!dataDir.exists()) {
            boolean created = dataDir.mkdirs();
            if (!created) {
                System.out.println("Warning: Could not create data directory at: " + dataDir.getAbsolutePath());
            } else {
                System.out.println("Created data directory at: " + dataDir.getAbsolutePath());
            }
        }

        if (!dataFile.exists()) {
            try {
                boolean created = dataFile.createNewFile();
                if (created) {
                    System.out.println("Created feedbacks data file at: " + dataFile.getAbsolutePath());
                } else {
                    System.out.println("Warning: Could not create feedbacks data file at: " + dataFile.getAbsolutePath());
                }
            } catch (IOException e) {
                System.err.println("Error creating feedbacks data file: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    public void createFeedback(Feedback feedback) {
        if (feedback.getRating() < 1 || feedback.getRating() > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
        List<Feedback> feedbacks = getAllFeedbacks();
        feedback.setId(generateId(feedbacks));
        feedbacks.add(feedback);
        saveFeedbacks(feedbacks);
    }

    public List<Feedback> getAllFeedbacks() {
        List<Feedback> feedbacks = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(getFeedbacksFilePath()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length >= 2) {
                    Long id = Long.parseLong(data[0]);
                    String comment = data[1];
                    int rating = 0;
                    
                    // Handle different data formats
                    if (data.length >= 3) {
                        try {
                            rating = Integer.parseInt(data[2]);
                        } catch (NumberFormatException e) {
                            // If third element is not a number, it might be bikeType
                            // Keep rating as 0
                        }
                    }
                    
                    // Set default values for userName and bikeType if not available
                    String userName = "User";
                    String bikeType = "Electric";
                    
                    // Create feedback with available data
                    Feedback feedback = new Feedback(id, userName, bikeType, comment, rating);
                    feedbacks.add(feedback);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return feedbacks;
    }

    /**
     * Get the most recent feedback entries
     * @param count Number of recent feedback entries to return
     * @return List of the most recent feedback entries
     */
    public List<Feedback> getRecentFeedback(int count) {
        List<Feedback> allFeedbacks = getAllFeedbacks();
        System.out.println("Total feedback entries loaded: " + allFeedbacks.size());
        
        // If no feedback entries were found, create default testimonials
        if (allFeedbacks.isEmpty()) {
            System.out.println("Adding default testimonials");
            allFeedbacks.add(new Feedback(1L, "Sarah Johnson", "Electric", "The electric bikes are amazing! I was able to explore the entire city without getting tired. Highly recommended!", 5));
            allFeedbacks.add(new Feedback(2L, "Michael Chen", "Manual", "The booking process was seamless, and the bikes were in excellent condition. Will definitely use again on my next trip!", 4));
            allFeedbacks.add(new Feedback(3L, "Emily Rodriguez", "Electric", "Great customer service! When I had an issue with my rental, the team was quick to respond and resolve it. Very impressed!", 5));
        }
        
        // Sort by ID in descending order (assuming higher IDs are more recent)
        allFeedbacks.sort((f1, f2) -> f2.getId().compareTo(f1.getId()));
        
        // Return only the requested number of feedbacks
        if (allFeedbacks.size() > count) {
            return allFeedbacks.subList(0, count);
        }
        
        return allFeedbacks;
    }

    public Optional<Feedback> getFeedbackById(Long id) {
        return getAllFeedbacks().stream()
                .filter(feedback -> feedback.getId().equals(id))
                .findFirst();
    }

    public void updateFeedback(Feedback updatedFeedback) {
        if (updatedFeedback.getRating() < 1 || updatedFeedback.getRating() > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
        List<Feedback> feedbacks = getAllFeedbacks();
        feedbacks.removeIf(feedback -> feedback.getId().equals(updatedFeedback.getId()));
        feedbacks.add(updatedFeedback);
        saveFeedbacks(feedbacks);
    }

    public void deleteFeedback(Long id) {
        List<Feedback> feedbacks = getAllFeedbacks();
        feedbacks.removeIf(feedback -> feedback.getId().equals(id));
        saveFeedbacks(feedbacks);
    }

    private void saveFeedbacks(List<Feedback> feedbacks) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(getFeedbacksFilePath()))) {
            for (Feedback feedback : feedbacks) {
                writer.write(feedback.getId() + "," + feedback.getComment() + "," + feedback.getRating());
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private Long generateId(List<Feedback> feedbacks) {
        return feedbacks.stream().map(Feedback::getId).max(Long::compare).orElse(0L) + 1;
    }
}