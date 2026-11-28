package com.example.bikerentalsystem.service;

import com.example.bikerentalsystem.model.Driver;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class DriverService {
    // File paths for data storage
    private static final String DATA_DIR_PATH = "data";
    private static final String DRIVERS_FILE_NAME = "drivers.txt";
    private static final String UPLOAD_DIR_PATH = "static/uploads/";
    
    // Get the absolute path to the resources directory
    private String getResourcePath(String relativePath) {
        try {
            // Try multiple possible resource directory locations
            File[] possibleDirs = {
                new File("src/main/resources"),
                new File("bikerentalsystem/src/main/resources"),
                new File("../src/main/resources"),
                new File("../../src/main/resources")
            };
            
            for (File dir : possibleDirs) {
                if (dir.exists()) {
                    File result = new File(dir, relativePath);
                    System.out.println("Found resource directory at: " + dir.getAbsolutePath());
                    System.out.println("Resolved path: " + result.getAbsolutePath());
                    return result.getAbsolutePath();
                }
            }
            
            // If we can't find the resources directory, try to create it
            File defaultDir = new File("src/main/resources");
            if (!defaultDir.exists()) {
                defaultDir.mkdirs();
                System.out.println("Created resource directory at: " + defaultDir.getAbsolutePath());
            }
            
            File result = new File(defaultDir, relativePath);
            return result.getAbsolutePath();
        } catch (Exception e) {
            System.err.println("Error resolving resource path: " + e.getMessage());
            e.printStackTrace();
            return relativePath; // Fallback to relative path
        }
    }
    
    private String getDriversFilePath() {
        return getResourcePath(DATA_DIR_PATH + "/" + DRIVERS_FILE_NAME);
    }
    
    private String getUploadsDirectoryPath() {
        return getResourcePath(UPLOAD_DIR_PATH);
    }

    public void addDriver(Driver driver, MultipartFile imageFile) throws IOException {
        System.out.println("Starting driver registration process...");
        
        // Generate a unique ID for the driver if not already set
        if (driver.getDriverId() == null || driver.getDriverId().isEmpty()) {
            driver.setDriverId(generateUniqueDriverId());
            System.out.println("Generated driver ID: " + driver.getDriverId());
        }
        
        // Ensure the data directory exists before doing anything else
        ensureDataDirectoryExists();
        
        // Save the driver's image
        String imagePath = saveImage(imageFile);
        driver.setDriverImagePath(imagePath);
        System.out.println("Saved driver image at: " + imagePath);
        
        // Check for duplicate email or license number
        List<Driver> existingDrivers = getAllDrivers();
        System.out.println("Checking against " + existingDrivers.size() + " existing drivers");
        
        for (Driver existingDriver : existingDrivers) {
            if (existingDriver.getDriverEmail().equalsIgnoreCase(driver.getDriverEmail())) {
                System.out.println("Duplicate email found: " + driver.getDriverEmail());
                throw new IOException("A driver with this email address already exists.");
            }
            if (existingDriver.getLicenseNumber().equals(driver.getLicenseNumber())) {
                System.out.println("Duplicate license number found: " + driver.getLicenseNumber());
                throw new IOException("A driver with this license number already exists.");
            }
        }
        
        // Write the driver data to the file
        String driversFilePath = getDriversFilePath();
        System.out.println("Writing driver data to: " + driversFilePath);
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(driversFilePath, true))) {
            String driverData = driver.toString();
            writer.write(driverData);
            writer.newLine();
            System.out.println("Successfully added driver: " + driver.getDriverName() + " with ID: " + driver.getDriverId());
            System.out.println("Driver data written: " + driverData);
        } catch (IOException e) {
            System.err.println("Error writing to file: " + driversFilePath);
            System.err.println("File path: " + new File(driversFilePath).getAbsolutePath());
            e.printStackTrace();
            throw e;
        }
    }
    
    private String generateUniqueDriverId() {
        // Generate a random alphanumeric ID
        return UUID.randomUUID().toString().substring(0, 16);
    }

    public String saveImage(MultipartFile imageFile) throws IOException {
        if (imageFile == null || imageFile.isEmpty()) {
            return "/images/default-profile.svg";
        }

        // Ensure the uploads directory exists
        ensureUploadDirectoryExists();

        // Generate unique filename
        String originalFilename = imageFile.getOriginalFilename();
        String filename = UUID.randomUUID().toString();
        if (originalFilename != null && !originalFilename.isEmpty()) {
            filename += "_" + originalFilename.replaceAll("\\s+", "_");
        }

        // Save file
        Path filePath = Paths.get(getUploadsDirectoryPath(), filename);
        Files.copy(imageFile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // Return the web-accessible path (not the file system path)
        return "/uploads/" + filename;
    }

    private void ensureUploadDirectoryExists() throws IOException {
        String uploadsPath = getUploadsDirectoryPath();
        System.out.println("Ensuring upload directory exists for path: " + uploadsPath);
        
        File uploadDir = new File(uploadsPath);
        if (!uploadDir.exists()) {
            System.out.println("Upload directory does not exist, creating: " + uploadDir.getAbsolutePath());
            boolean created = uploadDir.mkdirs();
            if (!created) {
                System.err.println("Failed to create upload directory using mkdirs(): " + uploadDir.getAbsolutePath());
                
                // Try to create parent directories one by one
                File parent = uploadDir.getParentFile();
                if (parent != null && !parent.exists()) {
                    parent.mkdirs();
                    System.out.println("Created parent directory: " + parent.getAbsolutePath());
                }
                
                // Try again
                created = uploadDir.mkdir();
                if (!created) {
                    throw new IOException("Failed to create upload directory: " + uploadsPath);
                }
            }
            System.out.println("Successfully created upload directory at: " + uploadDir.getAbsolutePath());
        } else {
            System.out.println("Upload directory already exists at: " + uploadDir.getAbsolutePath());
        }
    }
    
    private void ensureDataDirectoryExists() throws IOException {
        String driversFilePath = getDriversFilePath();
        System.out.println("Ensuring data directory exists for path: " + driversFilePath);
        
        File dataFile = new File(driversFilePath);
        File dataDir = dataFile.getParentFile();
        
        if (dataDir == null) {
            throw new IOException("Invalid data directory path: parent directory is null for " + driversFilePath);
        }
        
        if (!dataDir.exists()) {
            System.out.println("Data directory does not exist, creating: " + dataDir.getAbsolutePath());
            boolean created = dataDir.mkdirs();
            if (!created) {
                System.err.println("Failed to create data directory using mkdirs(): " + dataDir.getAbsolutePath());
                
                // Try to create parent directories one by one
                File parent = dataDir.getParentFile();
                if (parent != null && !parent.exists()) {
                    parent.mkdirs();
                    System.out.println("Created parent directory: " + parent.getAbsolutePath());
                }
                
                // Try again
                created = dataDir.mkdir();
                if (!created) {
                    throw new IOException("Failed to create data directory: " + dataDir.getAbsolutePath());
                }
            }
            System.out.println("Successfully created data directory at: " + dataDir.getAbsolutePath());
        } else {
            System.out.println("Data directory already exists at: " + dataDir.getAbsolutePath());
        }
        
        // Create the file if it doesn't exist
        if (!dataFile.exists()) {
            System.out.println("Data file does not exist, creating: " + dataFile.getAbsolutePath());
            try {
                boolean created = dataFile.createNewFile();
                if (!created) {
                    throw new IOException("Failed to create data file: " + dataFile.getAbsolutePath());
                }
                System.out.println("Successfully created data file at: " + dataFile.getAbsolutePath());
            } catch (IOException e) {
                System.err.println("Error creating data file: " + e.getMessage());
                e.printStackTrace();
                throw e;
            }
        } else {
            System.out.println("Data file already exists at: " + dataFile.getAbsolutePath());
        }
    }

    public List<Driver> getAllDrivers() throws IOException {
        List<Driver> drivers = new ArrayList<>();
        String driversFilePath = getDriversFilePath();
        File file = new File(driversFilePath);

        // Ensure the data directory and file exist
        ensureDataDirectoryExists();
        
        if (!file.exists()) {
            System.out.println("Warning: drivers.txt file not found at: " + file.getAbsolutePath());
            return drivers;
        }
        
        System.out.println("Reading drivers from: " + file.getAbsolutePath());

        try (BufferedReader reader = new BufferedReader(new FileReader(driversFilePath))) {
            String line;
            while ((line = reader.readLine()) != null && !line.trim().isEmpty()) {
                try {
                    String[] parts = line.split(",");
                    if (parts.length >= 8) {
                        Driver driver = new Driver(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5]);
                        driver.setAvailable(Boolean.parseBoolean(parts[6]));
                        if (parts.length > 7 && !parts[7].equals("null")) {
                            driver.setRideHistory(parts[7]);
                        }
                        drivers.add(driver);
                    }
                } catch (Exception e) {
                    // Log the error but continue processing other drivers
                    System.err.println("Error parsing driver data: " + line + ". Error: " + e.getMessage());
                }
            }
        }
        return drivers;
    }

    public Driver getDriverById(String driverId) throws IOException {
        if (driverId == null || driverId.trim().isEmpty()) {
            throw new IllegalArgumentException("Driver ID cannot be null or empty");
        }
        
        List<Driver> drivers = getAllDrivers();
        return drivers.stream()
                .filter(driver -> driver.getDriverId().equals(driverId))
                .findFirst()
                .orElse(null); // Return null instead of throwing an exception for better UI handling
    }

    public void updateDriver(Driver updatedDriver) throws IOException {
        List<Driver> drivers = getAllDrivers();
        for (int i = 0; i < drivers.size(); i++) {
            if (drivers.get(i).getDriverId().equals(updatedDriver.getDriverId())) {
                drivers.set(i, updatedDriver);
                break;
            }
        }
        saveAllDrivers(drivers);
    }

    public void deleteDriver(String driverId) throws IOException {
        List<Driver> drivers = getAllDrivers();
        drivers.removeIf(driver -> driver.getDriverId().equals(driverId));
        saveAllDrivers(drivers);
    }

    private void saveAllDrivers(List<Driver> drivers) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(getDriversFilePath()))) {
            for (Driver driver : drivers) {
                writer.write(driver.toString());
                writer.newLine();
            }
        }
    }

    public boolean isValidContactNumber(String contactNumber) {
        return contactNumber != null && contactNumber.matches("^(077|074|076|072|071|070)\\d{7}$");
    }

    public boolean isValidLicenseNumber(String licenseNumber) {
        return licenseNumber != null && licenseNumber.matches("^\\d{16}$");
    }
}