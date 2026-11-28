package com.example.bikerentalsystem.service;
import com.example.bikerentalsystem.model.User;
import com.example.bikerentalsystem.model.NormalUser;
import com.example.bikerentalsystem.model.PremiumUser;
import org.springframework.stereotype.Service;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {
    // File paths for data storage
    private static final String DATA_DIR_PATH = "data";
    private static final String USERS_FILE_NAME = "users.txt";
    
    // Get the absolute path to the resources directory
    private String getResourcePath(String relativePath) {
        try {
            File resourcesDir = new File("src/main/resources");
            if (!resourcesDir.exists()) {
                resourcesDir = new File("bikerentalsystem/src/main/resources");
            }
            return new File(resourcesDir, relativePath).getAbsolutePath();
        } catch (Exception e) {
            System.err.println("Error resolving resource path: " + e.getMessage());
            return relativePath; // Fallback to relative path
        }
    }
    
    private String getUsersFilePath() {
        return getResourcePath(DATA_DIR_PATH + "/" + USERS_FILE_NAME);
    }
    
    private void ensureDataFileExists() throws IOException {
        String usersFilePath = getUsersFilePath();
        File dataFile = new File(usersFilePath);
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
            boolean created = dataFile.createNewFile();
            if (created) {
                System.out.println("Created users data file at: " + dataFile.getAbsolutePath());
            } else {
                System.out.println("Warning: Could not create users data file at: " + dataFile.getAbsolutePath());
            }
        }
    }
    public void createUser(User user) throws IOException {
        // Ensure data file exists
        ensureDataFileExists();
        
        List<User> users = getAllUsers();
        int newId = users.stream().mapToInt(User::getId).max().orElse(0) + 1;
        user.setId(newId);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(getUsersFilePath(), true))) {
            writer.write(formatUser(user));
            writer.newLine();
        }
    }
    public User authenticate(String email, String password) throws IOException {
        return getAllUsers().stream()
                .filter(user -> user.getEmail().equalsIgnoreCase(email) &&
                        user.getPassword().equals(password))
                .findFirst()
                .orElse(null);
    }
    public boolean emailExists(String email) throws IOException {
        return getAllUsers().stream()
                .anyMatch(user -> user.getEmail().equalsIgnoreCase(email));
    }
    public List<User> getAllUsers() throws IOException {
        // Ensure data file exists
        ensureDataFileExists();
        
        File file = new File(getUsersFilePath());
        if (!file.exists()) return new ArrayList<>();

        return Files.readAllLines(Paths.get(getUsersFilePath())).stream()
                .filter(line -> !line.isBlank())
                .map(this::parseUser)
                .collect(Collectors.toList());
    }
    public boolean updateUser(User updatedUser) throws IOException {
        List<User> users = getAllUsers();
        boolean updated = false;

        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId() == updatedUser.getId()) {
                users.set(i, updatedUser);
                updated = true;
                break;
            }
        }
        if (updated) {
            overwriteFile(users);
        }
        return updated;
    }
    public boolean deleteUser(int userId) throws IOException {
        List<User> users = getAllUsers();
        boolean removed = users.removeIf(user -> user.getId() == userId);

        if (removed) {
            overwriteFile(users);
        }

        return removed;
    }
    public boolean deleteProfile(int userId) throws IOException {
        List<User> users = getAllUsers();
        boolean removed = users.removeIf(u -> u.getId() == userId);

        if (removed) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(getUsersFilePath(), false))) {
                for (User user : users) {
                    writer.write(formatUser(user));
                    writer.newLine();
                }
            }
        }
        return removed;
    }
    private String formatUser(User user) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.join(",",
                String.valueOf(user.getId()),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getTown(),
                user.getPassword(),
                user.getUserType() != null ? user.getUserType() : "normal"
        ));
        
        // Add premium-specific properties if it's a premium user
        if (user instanceof PremiumUser) {
            PremiumUser premiumUser = (PremiumUser) user;
            sb.append(",").append(premiumUser.getLoyaltyPoints())
              .append(",").append(premiumUser.getMembershipTier());
        }
        
        return sb.toString();
    }
    private User parseUser(String line) {
        String[] parts = line.split(",");
        
        // Parse common user properties
        int id = Integer.parseInt(parts[0].trim());
        String firstName = parts[1].trim();
        String lastName = parts[2].trim();
        String email = parts[3].trim();
        String town = parts[4].trim();
        String password = parts[5].trim();
        
        // Check if user type is specified (for backward compatibility)
        String userType = parts.length > 6 ? parts[6].trim() : "normal";
        
        // Create appropriate user type
        if ("premium".equalsIgnoreCase(userType)) {
            PremiumUser premiumUser = new PremiumUser(id, firstName, lastName, email, town, password);
            
            // Set premium-specific properties if available
            if (parts.length > 7) {
                premiumUser.setLoyaltyPoints(Integer.parseInt(parts[7].trim()));
            }
            if (parts.length > 8) {
                premiumUser.setMembershipTier(parts[8].trim());
            }
            
            return premiumUser;
        } else {
            // Default to normal user
            return new NormalUser(id, firstName, lastName, email, town, password);
        }
    }
    private void overwriteFile(List<User> users) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(getUsersFilePath(), false))) {
            for (User user : users) {
                writer.write(formatUser(user));
                writer.newLine();
            }
        }
    }

}  
