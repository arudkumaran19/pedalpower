package com.example.bikerentalsystem.service;

import com.example.bikerentalsystem.model.Bike;
import com.example.bikerentalsystem.model.RentalRequest;
import com.example.bikerentalsystem.model.User;
import com.example.bikerentalsystem.model.NormalUser;
import com.example.bikerentalsystem.model.PremiumUser;
import com.example.bikerentalsystem.dsa.CustomQueue;
import com.example.bikerentalsystem.service.BikeService;
import com.example.bikerentalsystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.io.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@SuppressWarnings("unused")
@Service
public class RentalRequestService {
    // File paths for data storage
    private static final String DATA_DIR_PATH = "data";
    private static final String REQUESTS_FILE_NAME = "rental_requests.txt";
    private final CustomQueue<RentalRequest> requestQueue;
    
    @Autowired
    private BikeService bikeService;
    
    @Autowired
    private UserService userService;

    public RentalRequestService() {
        this.requestQueue = new CustomQueue<>();
        ensureDataFileExists();
        loadQueueFromFile();
    }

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

    private String getRequestsFilePath() {
        return getResourcePath(DATA_DIR_PATH + "/" + REQUESTS_FILE_NAME);
    }

    private void ensureDataFileExists() {
        String requestsFilePath = getRequestsFilePath();
        File dataFile = new File(requestsFilePath);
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
                    System.out.println("Created rental requests data file at: " + dataFile.getAbsolutePath());
                } else {
                    System.out.println("Warning: Could not create rental requests data file at: " + dataFile.getAbsolutePath());
                }
            } catch (IOException e) {
                System.err.println("Error creating rental requests data file: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    // Create: Add a rental request to the queue
    public void addRequest(RentalRequest request) {
        List<RentalRequest> allRequests = getAllRequests();
        request.setId(generateId(allRequests));
        request.setStatus("Pending");
        
        // Set default rental price based on bike type
        if ("Electric".equalsIgnoreCase(request.getBikeType())) {
            request.setRentalPrice(25.0); // $25 for electric bikes
        } else {
            request.setRentalPrice(15.0); // $15 for manual bikes
        }
        
        // If userId is provided, get user information
        if (request.getUserId() != null) {
            try {
                User user = userService.getAllUsers().stream()
                    .filter(u -> u.getId() == request.getUserId())
                    .findFirst()
                    .orElse(null);
                
                if (user != null) {
                    request.setUserType(user.getUserType());
                    
                    // Apply standard pricing for all users
                    request.calculateDiscountedPrice();
                } else {
                    // User not found, treat as normal user
                    request.setUserType("normal");
                    request.calculateDiscountedPrice();
                }
            } catch (IOException e) {
                // Error accessing user data, treat as normal user
                request.setUserType("normal");
                request.calculateDiscountedPrice();
            }
        } else {
            // No userId provided, treat as normal user
            request.setUserType("normal");
            request.calculateDiscountedPrice();
        }
        
        // Add to the request queue (all users use the same queue now)
        requestQueue.add(request);
        
        allRequests.add(request); // Add to in-memory list
        saveQueueToFile(allRequests);
        processQueue();
    }

    // Read: Get all requests
    public List<RentalRequest> getAllRequests() {
        List<RentalRequest> allRequests = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(getRequestsFilePath()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length >= 4) {
                    Long id = Long.parseLong(data[0]);
                    String userName = data[1];
                    String bikeType = data[2];
                    String status = data[3];
                    
                    RentalRequest request;
                    
                    // Check if we have user ID and type information
                    if (data.length >= 6) {
                        Integer userId = Integer.parseInt(data[4]);
                        String userType = data[5];
                        request = new RentalRequest(id, userName, userId, userType, bikeType, status);
                        
                        // Set price information if available
                        if (data.length >= 8) {
                            double rentalPrice = Double.parseDouble(data[6]);
                            double discountedPrice = Double.parseDouble(data[7]);
                            request.setRentalPrice(rentalPrice);
                            request.setDiscountedPrice(discountedPrice);
                        } else {
                            // Set default prices
                            if ("Electric".equalsIgnoreCase(bikeType)) {
                                request.setRentalPrice(25.0);
                            } else {
                                request.setRentalPrice(15.0);
                            }
                            request.calculateDiscountedPrice();
                        }
                    } else {
                        // Legacy format - create with defaults
                        request = new RentalRequest(id, userName, bikeType, status);
                        // Set default prices
                        if ("Electric".equalsIgnoreCase(bikeType)) {
                            request.setRentalPrice(25.0);
                        } else {
                            request.setRentalPrice(15.0);
                        }
                        request.calculateDiscountedPrice();
                    }
                    
                    allRequests.add(request);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        // Remove duplicates by ID
        List<RentalRequest> uniqueRequests = new ArrayList<>();
        for (RentalRequest request : allRequests) {
            if (!uniqueRequests.stream().anyMatch(r -> r.getId().equals(request.getId()))) {
                uniqueRequests.add(request);
            }
        }
        return uniqueRequests;
    }

    // Update: Update an existing request
    @SuppressWarnings("null")
    public void updateRequest(RentalRequest updatedRequest) {
        List<RentalRequest> allRequests = getAllRequests();
        boolean found = false;
        RentalRequest oldRequest = null;
        for (int i = 0; i < allRequests.size(); i++) {
            if (allRequests.get(i).getId().equals(updatedRequest.getId())) {
                oldRequest = allRequests.get(i);
                allRequests.set(i, updatedRequest);
                found = true;
                break;
            }
        }
        if (found) {
            // Handle status change effects
            if ("Cancelled".equals(updatedRequest.getStatus()) && "Assigned".equals(oldRequest.getStatus())) {
                // Revert bike availability
                List<Bike> bikes = bikeService.getAllBikes(null);
                Bike bikeToUpdate = bikes.stream()
                        .filter(bike -> bike.getType().equals(updatedRequest.getBikeType()))
                        .findFirst()
                        .orElse(null);
                if (bikeToUpdate != null) {
                    bikeToUpdate.setAvailabilityCount(bikeToUpdate.getAvailabilityCount() + 1);
                    bikeService.updateBike(bikeToUpdate);
                }
            } else if ("Assigned".equals(updatedRequest.getStatus()) && !"Assigned".equals(oldRequest.getStatus())) {
                // Assign bike if status changes to Assigned
                if (!assignBike(updatedRequest)) {
                    updatedRequest.setStatus(oldRequest.getStatus()); // Revert if no bike available
                }
            }

            // Rebuild the queue with only Pending requests
            requestQueue.clear();
            allRequests.stream()
                    .filter(r -> "Pending".equals(r.getStatus()))
                    .forEach(requestQueue::add);
            saveQueueToFile(allRequests);
        }
    }

    // Delete: Remove a request
    public void deleteRequest(Long id) {
        List<RentalRequest> allRequests = getAllRequests();
        RentalRequest requestToDelete = allRequests.stream()
                .filter(r -> r.getId().equals(id))
                .findFirst()
                .orElse(null);
        if (requestToDelete != null) {
            if ("Assigned".equals(requestToDelete.getStatus())) {
                // Revert bike availability
                List<Bike> bikes = bikeService.getAllBikes(null);
                Bike bikeToUpdate = bikes.stream()
                        .filter(bike -> bike.getType().equals(requestToDelete.getBikeType()))
                        .findFirst()
                        .orElse(null);
                if (bikeToUpdate != null) {
                    bikeToUpdate.setAvailabilityCount(bikeToUpdate.getAvailabilityCount() + 1);
                    bikeService.updateBike(bikeToUpdate);
                }
            }
            // Remove from allRequests and requestQueue
            allRequests.removeIf(request -> request.getId().equals(id));
            requestQueue.removeIf(request -> request.getId().equals(id));
            // Save the updated list to file
            saveQueueToFile(allRequests);
        }
    }

    // Process the queue and assign bikes if available
    public void processQueue() {
        List<RentalRequest> allRequests = getAllRequests();
        
        // Process all requests in FIFO order (first-in, first-out)
        for (RentalRequest request : allRequests) {
            if ("Pending".equals(request.getStatus())) {
                boolean assigned = assignBike(request);
                if (assigned) {
                    request.setStatus("Assigned");
                    updateRequest(request);
                }
            }
        }
    }

    // Abstracted bike assignment logic
    private boolean assignBike(RentalRequest request) {
        List<Bike> availableBikes = bikeService.getAllBikes(null).stream()
                .filter(bike -> bike.getType().equals(request.getBikeType()) && bike.getAvailabilityCount() > 0)
                .toList();

        if (!availableBikes.isEmpty()) {
            Bike bike = availableBikes.get(0);
            bike.setAvailabilityCount(bike.getAvailabilityCount() - 1);
            bikeService.updateBike(bike);
            return true;
        }
        return false;
    }

    // Load queue from file on startup
    private void loadQueueFromFile() {
        try (BufferedReader reader = new BufferedReader(new FileReader(getRequestsFilePath()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length >= 4) {
                    Long id = Long.parseLong(data[0]);
                    String userName = data[1];
                    String bikeType = data[2];
                    String status = data[3];
                    
                    RentalRequest request;
                    
                    // Check if we have user ID and type information
                    if (data.length >= 6) {
                        Integer userId = Integer.parseInt(data[4]);
                        String userType = data[5];
                        request = new RentalRequest(id, userName, userId, userType, bikeType, status);
                        
                        // Set price information if available
                        if (data.length >= 8) {
                            double rentalPrice = Double.parseDouble(data[6]);
                            double discountedPrice = Double.parseDouble(data[7]);
                            request.setRentalPrice(rentalPrice);
                            request.setDiscountedPrice(discountedPrice);
                        } else {
                            // Set default prices
                            if ("Electric".equalsIgnoreCase(bikeType)) {
                                request.setRentalPrice(25.0);
                            } else {
                                request.setRentalPrice(15.0);
                            }
                            request.calculateDiscountedPrice();
                        }
                    } else {
                        // Legacy format - create with defaults
                        request = new RentalRequest(id, userName, bikeType, status);
                        // Set default prices
                        if ("Electric".equalsIgnoreCase(bikeType)) {
                            request.setRentalPrice(25.0);
                        } else {
                            request.setRentalPrice(15.0);
                        }
                        request.calculateDiscountedPrice();
                    }
                    
                    // Add to queue if status is Pending
                    if ("Pending".equals(status)) {
                        requestQueue.add(request);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Save queue state to file
    private void saveQueueToFile(List<RentalRequest> requests) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(getRequestsFilePath(), false))) { // false to overwrite
            for (RentalRequest request : requests) {
                StringBuilder sb = new StringBuilder();
                sb.append(request.getId()).append(",")
                  .append(request.getUserName()).append(",")
                  .append(request.getBikeType()).append(",")
                  .append(request.getStatus());
                
                // Add user information if available
                if (request.getUserId() != null) {
                    sb.append(",").append(request.getUserId())
                      .append(",").append(request.getUserType());
                      
                    // Add pricing information
                    sb.append(",").append(request.getRentalPrice())
                      .append(",").append(request.getDiscountedPrice());
                }
                
                writer.write(sb.toString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error writing to rental_requests.txt: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Generate a unique ID for new requests
    private Long generateId(List<RentalRequest> requests) {
        return requests.stream().map(RentalRequest::getId).max(Long::compare).orElse(0L) + 1;
    }
}