package com.example.bikerentalsystem.service;

import com.example.bikerentalsystem.model.Driver;
import com.example.bikerentalsystem.model.Ride;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RideService {
    // File paths for data storage
    private static final String DATA_DIR_PATH = "data";
    private static final String RIDES_FILE_NAME = "rides.txt";
    
    @Autowired
    private DriverService driverService;
    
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
    
    private String getRidesFilePath() {
        return getResourcePath(DATA_DIR_PATH + "/" + RIDES_FILE_NAME);
    }
    
    private void ensureDataFileExists() {
        String ridesFilePath = getRidesFilePath();
        File dataFile = new File(ridesFilePath);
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
                    System.out.println("Created rides data file at: " + dataFile.getAbsolutePath());
                } else {
                    System.out.println("Warning: Could not create rides data file at: " + dataFile.getAbsolutePath());
                }
            } catch (IOException e) {
                System.err.println("Error creating rides data file: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    /**
     * Save a ride without priority (for normal users)
     */
    public void saveRide(Ride ride) {
        saveRide(ride, false);
    }
    
    /**
     * Save a ride with optional priority for premium users
     * @param ride The ride to save
     * @param isPriorityBooking Whether this is a priority booking (premium user)
     */
    public void saveRide(Ride ride, boolean isPriorityBooking) {
        // Ensure data file exists
        ensureDataFileExists();
        
        // Assign an available driver if not already assigned
        if (ride.getDriverId() == null || ride.getDriverId().isEmpty()) {
            assignDriverToRide(ride, isPriorityBooking);
        }
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(getRidesFilePath(), true))) {
            writer.write(String.format("%s,%s,%s,%s,%s,%s\n",
                    ride.getName(),
                    ride.getContact(),
                    ride.getOrigin(),
                    ride.getDestination(),
                    ride.getTravelDate(),
                    ride.getDriverId() != null ? ride.getDriverId() : ""));
            
            // Update driver's ride history if a driver is assigned
            if (ride.getDriverId() != null && !ride.getDriverId().isEmpty()) {
                updateDriverRideHistory(ride);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to save ride", e);
        }
    }
    public List<Ride> getAllRides() {
        // Ensure data file exists
        ensureDataFileExists();
        
        List<Ride> rides = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(getRidesFilePath()))) {
            String line;
            int index = 0;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length >= 5) { // Allow for optional driverId field
                    Ride ride = new Ride();
                    ride.setId(index++); // store line number
                    ride.setName(parts[0]);
                    ride.setContact(parts[1]);
                    ride.setOrigin(parts[2]);
                    ride.setDestination(parts[3]);
                    ride.setTravelDate(LocalDate.parse(parts[4]));
                    
                    // Set driverId if available
                    if (parts.length > 5 && !parts[5].isEmpty()) {
                        ride.setDriverId(parts[5]);
                    }
                    
                    rides.add(ride);
                }
            }
        } catch (IOException e) {
            // Log error but continue
            System.err.println("Error reading rides file: " + e.getMessage());
        }
        return rides;
    }
    public void updateRide(int id, Ride updatedRide) {
        List<String> allLines;
        try {
            List<Ride> currentRides = getAllRides();
            Ride oldRide = null;
            if (id >= 0 && id < currentRides.size()) {
                oldRide = currentRides.get(id);
            }
            
            // Assign driver if needed
            if (updatedRide.getDriverId() == null || updatedRide.getDriverId().isEmpty()) {
                // Default to non-priority assignment for updates
                assignDriverToRide(updatedRide, false);
            }
            
            allLines = new ArrayList<>(Files.readAllLines(Paths.get(getRidesFilePath())));
            if (id >= 0 && id < allLines.size()) {
                String updatedLine = String.format("%s,%s,%s,%s,%s,%s",
                        updatedRide.getName(),
                        updatedRide.getContact(),
                        updatedRide.getOrigin(),
                        updatedRide.getDestination(),
                        updatedRide.getTravelDate(),
                        updatedRide.getDriverId() != null ? updatedRide.getDriverId() : "");
                allLines.set(id, updatedLine);
                Files.write(Paths.get(getRidesFilePath()), allLines);
                
                // Update driver ride history if driver changed
                if (oldRide != null) {
                    // If driver was changed, update both old and new driver's ride history
                    if (!updatedRide.getDriverId().equals(oldRide.getDriverId())) {
                        // Update old driver's history if there was one
                        if (oldRide.getDriverId() != null && !oldRide.getDriverId().isEmpty()) {
                            try {
                                Driver oldDriver = driverService.getDriverById(oldRide.getDriverId());
                                String history = oldDriver.getRideHistory();
                                // Remove this ride from history
                                if (!history.equals("No rides yet")) {
                                    history = history.replace("Ride to " + oldRide.getDestination() + " on " + oldRide.getTravelDate() + "; ", "");
                                    if (history.isEmpty()) {
                                        history = "No rides yet";
                                    }
                                    oldDriver.setRideHistory(history);
                                    driverService.updateDriver(oldDriver);
                                }
                            } catch (Exception e) {
                                System.err.println("Error updating old driver history: " + e.getMessage());
                            }
                        }
                        
                        // Update new driver's history
                        updateDriverRideHistory(updatedRide);
                    }
                } else {
                    // Just update the current driver's history
                    updateDriverRideHistory(updatedRide);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to update ride", e);
        }
    }
    public void deleteRide(int id) {
        try {
            // Get the ride to be deleted to update driver history
            List<Ride> rides = getAllRides();
            Ride rideToDelete = null;
            if (id >= 0 && id < rides.size()) {
                rideToDelete = rides.get(id);
            }
            
            List<String> lines = Files.readAllLines(Paths.get(getRidesFilePath()));
            if (id >= 0 && id < lines.size()) {
                lines.remove(id);
                Files.write(Paths.get(getRidesFilePath()), lines);
                
                // Update driver's ride history if a driver was assigned
                if (rideToDelete != null && rideToDelete.getDriverId() != null && !rideToDelete.getDriverId().isEmpty()) {
                    try {
                        Driver driver = driverService.getDriverById(rideToDelete.getDriverId());
                        String history = driver.getRideHistory();
                        // Remove this ride from history
                        if (!history.equals("No rides yet")) {
                            history = history.replace("Ride to " + rideToDelete.getDestination() + " on " + rideToDelete.getTravelDate() + "; ", "");
                            if (history.isEmpty()) {
                                history = "No rides yet";
                            }
                            driver.setRideHistory(history);
                            driverService.updateDriver(driver);
                        }
                    } catch (Exception e) {
                        System.err.println("Error updating driver history on ride deletion: " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to delete ride", e);
        }
    }
    public List<Ride> searchRidesByLocation(String location) {
        return getAllRides().stream()
                .filter(ride -> ride.getOrigin().toLowerCase().contains(location.toLowerCase()) ||
                        ride.getDestination().toLowerCase().contains(location.toLowerCase()))
                .collect(Collectors.toList());
    }
    
    /**
     * Assigns an available driver to a ride
     * @param ride The ride to assign a driver to
     * @param isPriorityBooking Whether this is a priority booking (premium user)
     */
    private void assignDriverToRide(Ride ride, boolean isPriorityBooking) {
        try {
            // Get all available drivers
            List<Driver> availableDrivers = driverService.getAllDrivers().stream()
                    .filter(Driver::isAvailable)
                    .collect(Collectors.toList());
            
            if (!availableDrivers.isEmpty()) {
                Driver driver;
                
                if (isPriorityBooking) {
                    // For premium users, assign the best-rated driver if possible
                    // (In a real system, we would sort by rating, experience, etc.)
                    // For now, we'll just use the first driver as a placeholder
                    driver = availableDrivers.get(0);
                    System.out.println("Priority booking: Assigned premium driver to ride");
                } else {
                    // For normal users, assign any available driver
                    driver = availableDrivers.get(0);
                }
                
                ride.setDriverId(driver.getDriverId());
                
                // Mark driver as unavailable for this ride
                driver.setAvailable(false);
                driverService.updateDriver(driver);
            } else if (isPriorityBooking) {
                // For premium users, if no drivers are available, try to reassign
                // a driver from a non-premium user's pending ride
                tryReassignDriverForPremiumUser(ride);
            }
        } catch (IOException e) {
            System.err.println("Error assigning driver to ride: " + e.getMessage());
        }
    }
    
    /**
     * For premium users, try to reassign a driver from a non-premium user's ride
     * This demonstrates the priority booking feature for premium users
     */
    private void tryReassignDriverForPremiumUser(Ride premiumRide) {
        // In a real system, we would find the most recently booked non-premium ride
        // and reassign its driver to the premium user's ride
        // For this demo, we'll just log that this would happen
        System.out.println("Priority booking: Would reassign a driver from a normal user to a premium user");
        
        // This is where the actual implementation would go in a real system
        // For now, we're just demonstrating the concept
    }
    
    /**
     * Updates a driver's ride history when assigned to a ride
     */
    private void updateDriverRideHistory(Ride ride) {
        if (ride.getDriverId() == null || ride.getDriverId().isEmpty()) {
            return;
        }
        
        try {
            Driver driver = driverService.getDriverById(ride.getDriverId());
            if (driver != null) {
                String currentHistory = driver.getRideHistory();
                String newRideInfo = "Ride to " + ride.getDestination() + " on " + ride.getTravelDate() + "; ";
                
                // Update the ride history
                if (currentHistory.equals("No rides yet")) {
                    driver.setRideHistory(newRideInfo);
                } else {
                    // Check if this ride is already in history to avoid duplicates
                    if (!currentHistory.contains(newRideInfo)) {
                        driver.setRideHistory(currentHistory + newRideInfo);
                    }
                }
                
                driverService.updateDriver(driver);
            }
        } catch (IOException e) {
            System.err.println("Error updating driver ride history: " + e.getMessage());
        }
    }
}
