package com.example.bikerentalsystem.dsa;

import java.util.Comparator;
import java.util.List;

import com.example.bikerentalsystem.model.RentalRequest;

/**
 * A utility class for sorting rental requests using the custom QuickSort implementation.
 * Provides methods to sort requests by various criteria.
 */
public class RequestSorter {
    
    // Priority constants for request statuses
    private static final int PENDING_PRIORITY = 1;
    private static final int ASSIGNED_PRIORITY = 2; // Changed from APPROVED to ASSIGNED to match model
    private static final int COMPLETED_PRIORITY = 3;
    private static final int CANCELLED_PRIORITY = 4;
    private static final int REJECTED_PRIORITY = 5;
    
    /**
     * Sorts a list of rental requests by their ID in ascending order.
     * @param requests The list of rental requests to sort
     */
    public static void sortById(List<RentalRequest> requests) {
        if (requests == null || requests.size() <= 1) {
            return; // Already sorted or empty
        }
        CustomSorter.quickSort(requests, Comparator.comparing(RentalRequest::getId));
    }
    
    /**
     * Sorts a list of rental requests by their ID in descending order.
     * @param requests The list of rental requests to sort
     */
    public static void sortByIdDesc(List<RentalRequest> requests) {
        if (requests == null || requests.size() <= 1) {
            return; // Already sorted or empty
        }
        CustomSorter.quickSort(requests, Comparator.comparing(RentalRequest::getId).reversed());
    }
    
    /**
     * Sorts a list of rental requests by their status, with a custom priority order.
     * Priority: PENDING > ASSIGNED > COMPLETED > CANCELLED > REJECTED
     * @param requests The list of rental requests to sort
     */
    public static void sortByStatus(List<RentalRequest> requests) {
        if (requests == null || requests.size() <= 1) {
            return; // Already sorted or empty
        }
        CustomSorter.quickSort(requests, Comparator.comparing(request -> getStatusPriority(request.getStatus())));
    }
    
    /**
     * Sorts a list of rental requests by user type alphabetically.
     * @param requests The list of rental requests to sort
     */
    public static void sortByUserType(List<RentalRequest> requests) {
        if (requests == null || requests.size() <= 1) {
            return; // Already sorted or empty
        }
        // Sort alphabetically by user type
        CustomSorter.quickSort(requests, Comparator.comparing(RentalRequest::getUserType, 
            String.CASE_INSENSITIVE_ORDER));
    }
    
    /**
     * Sorts a list of rental requests by price in ascending order.
     * @param requests The list of rental requests to sort
     */
    public static void sortByPrice(List<RentalRequest> requests) {
        if (requests == null || requests.size() <= 1) {
            return; // Already sorted or empty
        }
        CustomSorter.quickSort(requests, Comparator.comparing(RentalRequest::getRentalPrice));
    }
    
    /**
     * Sorts a list of rental requests by price in descending order.
     * @param requests The list of rental requests to sort
     */
    public static void sortByPriceDesc(List<RentalRequest> requests) {
        if (requests == null || requests.size() <= 1) {
            return; // Already sorted or empty
        }
        CustomSorter.quickSort(requests, Comparator.comparing(RentalRequest::getRentalPrice).reversed());
    }
    
    /**
     * Sorts rental requests by price.
     * @param requests The list of rental requests to sort
     * @param ascending If true, sort in ascending order; otherwise, descending
     */
    public static void sortByPrice(List<RentalRequest> requests, boolean ascending) {
        if (requests == null || requests.size() <= 1) {
            return; // Already sorted or empty
        }
        
        Comparator<RentalRequest> comparator = Comparator.comparing(RentalRequest::getDiscountedPrice);
        if (!ascending) {
            comparator = comparator.reversed();
        }
        
        CustomSorter.quickSort(requests, comparator);
    }
    
    /**
     * Sorts rental requests by bike type alphabetically.
     * @param requests The list of rental requests to sort
     */
    public static void sortByBikeType(List<RentalRequest> requests) {
        if (requests == null || requests.size() <= 1) {
            return; // Already sorted or empty
        }
        
        CustomSorter.quickSort(requests, Comparator.comparing(RentalRequest::getBikeType, 
            String.CASE_INSENSITIVE_ORDER));
    }
    
    /**
     * Helper method to get the priority value for a request status.
     * @param status The status string
     * @return The priority value (lower is higher priority)
     */
    private static int getStatusPriority(String status) {
        if (status == null) {
            return Integer.MAX_VALUE; // Lowest priority for null status
        }
        
        switch (status.toUpperCase()) {
            case "PENDING":
                return PENDING_PRIORITY;
            case "ASSIGNED":
                return ASSIGNED_PRIORITY;
            case "COMPLETED":
                return COMPLETED_PRIORITY;
            case "CANCELLED":
                return CANCELLED_PRIORITY;
            case "REJECTED":
                return REJECTED_PRIORITY;
            default:
                return Integer.MAX_VALUE; // Unknown status gets lowest priority
        }
    }
}
