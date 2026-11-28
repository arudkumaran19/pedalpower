package com.example.bikerentalsystem.service;

import com.example.bikerentalsystem.model.Bike;
import com.example.bikerentalsystem.model.ElectricBike;
import com.example.bikerentalsystem.model.ManualBike;
import org.springframework.stereotype.Service;

import java.io.*;
import java.net.URL;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class BikeService {
    // File paths for data storage
    private static final String DATA_DIR_PATH = "data";
    private static final String BIKES_FILE_NAME = "bikes.txt";

    public BikeService() {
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
            System.out.println("Resource path: " + file.getAbsolutePath());
            return file.getAbsolutePath();
        } catch (Exception e) {
            System.err.println("Error resolving resource path: " + e.getMessage());
            e.printStackTrace();
            return relativePath; // Fallback to relative path
        }
    }
    
    private String getBikesFilePath() {
        return getResourcePath(DATA_DIR_PATH + "/" + BIKES_FILE_NAME);
    }
    
    private void ensureDataFileExists() {
        String bikesFilePath = getBikesFilePath();
        File dataFile = new File(bikesFilePath);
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
                    System.out.println("Created bikes data file at: " + dataFile.getAbsolutePath());
                } else {
                    System.out.println("Warning: Could not create bikes data file at: " + dataFile.getAbsolutePath());
                }
            } catch (IOException e) {
                System.err.println("Error creating bikes data file: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    public void addBike(Bike bike) {
        List<Bike> bikes = getAllBikes(null);
        bike.setId(generateId(bikes));
        bikes.add(bike);
        saveBikes(bikes);
    }

    public List<Bike> getAllBikes(String sortBy) {
        List<Bike> bikes = new ArrayList<>();
        File bikesFile = new File(getBikesFilePath());
        System.out.println("Loading bikes from: " + bikesFile.getAbsolutePath());
        System.out.println("File exists: " + bikesFile.exists());
        
        try (BufferedReader reader = new BufferedReader(new FileReader(bikesFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println("Processing bike line: " + line);
                String[] data = line.split(",");
                if (data.length >= 3) { // At minimum, we need id, type, and model
                    try {
                        Long id = Long.parseLong(data[0]);
                        String type = data[1];
                        String model = data[2];
                        
                        // Default values
                        int availabilityCount = 1;
                        double rating = 3.0;
                        
                        // Parse availability count if available
                        if (data.length >= 4) {
                            try {
                                availabilityCount = Integer.parseInt(data[3]);
                            } catch (NumberFormatException e) {
                                System.out.println("Could not parse availability count: " + data[3]);
                            }
                        }
                        
                        // Parse rating if available
                        if (data.length >= 5) {
                            try {
                                rating = Double.parseDouble(data[4]);
                            } catch (NumberFormatException e) {
                                System.out.println("Could not parse rating: " + data[4]);
                            }
                        }
                        
                        Bike bike;
                        if (type.equalsIgnoreCase("Electric")) {
                            bike = new ElectricBike(id, model, availabilityCount, rating);
                        } else {
                            bike = new ManualBike(id, model, availabilityCount, rating);
                        }
                        bikes.add(bike);
                        System.out.println("Added bike: " + bike.getModel() + " (" + bike.getClass().getSimpleName() + ")");
                    } catch (NumberFormatException e) {
                        System.out.println("Error parsing bike ID: " + data[0]);
                    }
                } else {
                    System.out.println("Invalid bike data format: " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading bikes file: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("Total bikes loaded: " + bikes.size());
        
        // If no bikes were loaded, add some default bikes
        if (bikes.isEmpty()) {
            System.out.println("Adding default bikes");
            bikes.add(new ElectricBike(1L, "City Explorer E-Bike", 5, 4.5));
            bikes.add(new ManualBike(2L, "Mountain Trail Bike", 3, 4.2));
            bikes.add(new ElectricBike(3L, "Urban Commuter E-Bike", 2, 4.8));
        }

        // Sort bikes if a sorting criterion is provided
        if (sortBy != null && !sortBy.isEmpty()) {
            // Create a custom comparator based on the criterion
            Comparator<Bike> comparator;
            if ("availability".equalsIgnoreCase(sortBy)) {
                // Sort by availability (descending)
                comparator = (bike1, bike2) -> Integer.compare(bike2.getAvailabilityCount(), bike1.getAvailabilityCount());
            } else {
                // Sort by rating (descending)
                comparator = (bike1, bike2) -> Double.compare(bike2.getRating(), bike1.getRating());
            }
            
            // Use our custom QuickSort implementation
            com.example.bikerentalsystem.dsa.CustomSorter.quickSort(bikes, comparator);
        }

        return bikes;
    }

    public Optional<Bike> getBikeById(Long id) {
        return getAllBikes(null).stream()
                .filter(bike -> bike.getId().equals(id))
                .findFirst();
    }
    
    /**
     * Get all bikes that are currently available for rental (availability count > 0)
     * @return List of available bikes
     */
    public List<Bike> getAvailableBikes() {
        return getAllBikes(null).stream()
                .filter(bike -> bike.getAvailabilityCount() > 0)
                .collect(Collectors.toList());
    }

    public List<Bike> searchBikes(String query, String sortBy) {
        String lowerQuery = query.toLowerCase();
        List<Bike> bikes = getAllBikes(sortBy);
        return bikes.stream()
                .filter(bike -> bike.getModel().toLowerCase().contains(lowerQuery) || bike.getType().toLowerCase().contains(lowerQuery))
                .collect(Collectors.toList());
    }

    public void updateBike(Bike updatedBike) {
        List<Bike> bikes = getAllBikes(null);
        bikes.removeIf(bike -> bike.getId().equals(updatedBike.getId()));
        bikes.add(updatedBike);
        saveBikes(bikes);
    }

    public void deleteBike(Long id) {
        List<Bike> bikes = getAllBikes(null);
        bikes.removeIf(bike -> bike.getId().equals(id));
        saveBikes(bikes);
    }

    private void saveBikes(List<Bike> bikes) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(getBikesFilePath()))) {
            for (Bike bike : bikes) {
                writer.write(bike.getId() + "," + bike.getType() + "," + bike.getModel() + "," +
                        bike.getAvailabilityCount() + "," + bike.getRating());
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private Long generateId(List<Bike> bikes) {
        return bikes.stream().map(Bike::getId).max(Long::compare).orElse(0L) + 1;
    }
}