package com.example.bikerentalsystem.controller;

import com.example.bikerentalsystem.model.RentalRequest;
import com.example.bikerentalsystem.model.User;
import com.example.bikerentalsystem.model.PremiumUser;
import com.example.bikerentalsystem.service.RentalRequestService;
import com.example.bikerentalsystem.service.UserService;
import com.example.bikerentalsystem.dsa.RequestSorter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

@SuppressWarnings("unused")
@Controller
@RequestMapping("/requests")
public class RentalRequestController {
    @Autowired
    private RentalRequestService rentalRequestService;
    
    @Autowired
    private UserService userService;

    @GetMapping
    public String listRequests(Model model, @RequestParam(required = false) String sortBy) {
        List<RentalRequest> requests = rentalRequestService.getAllRequests();
        
        // Apply sorting based on the sortBy parameter
        if (sortBy != null) {
            switch (sortBy) {
                case "id":
                    RequestSorter.sortById(requests);
                    break;
                case "status":
                    RequestSorter.sortByStatus(requests);
                    break;
                case "userType":
                    RequestSorter.sortByUserType(requests);
                    break;
                case "priceAsc":
                    RequestSorter.sortByPrice(requests, true);
                    break;
                case "priceDesc":
                    RequestSorter.sortByPrice(requests, false);
                    break;
                case "bikeType":
                    RequestSorter.sortByBikeType(requests);
                    break;
                default:
                    // Default sort by ID
                    RequestSorter.sortById(requests);
                    break;
            }
        } else {
            // Default sort by ID
            RequestSorter.sortById(requests);
        }
        
        model.addAttribute("requests", requests);
        model.addAttribute("sortBy", sortBy != null ? sortBy : "id"); // Pass the current sort parameter to the view
        return "requestlist";
    }

    @GetMapping("/add")
    public String showAddForm(Model model, HttpSession session) {
        RentalRequest request = new RentalRequest();
        
        // Get user from session if available
        User currentUser = (User) session.getAttribute("user");
        if (currentUser != null) {
            request.setUserId(currentUser.getId());
            request.setUserType(currentUser.getUserType());
            request.setUserName(currentUser.getFirstName() + " " + currentUser.getLastName());
            
            // Add user type information to the model
            model.addAttribute("userType", currentUser.getUserType());
            model.addAttribute("isPremium", "premium".equalsIgnoreCase(currentUser.getUserType()));
            
            // Add premium-specific information if applicable
            if (currentUser instanceof PremiumUser) {
                PremiumUser premiumUser = (PremiumUser) currentUser;
                model.addAttribute("discount", String.format("%.0f%%", premiumUser.calculateRentalDiscount() * 100));
                model.addAttribute("membershipTier", premiumUser.getMembershipTier());
            }
        } else {
            // Default to normal user if no session
            request.setUserType("normal");
            model.addAttribute("userType", "normal");
            model.addAttribute("isPremium", false);
        }
        
        model.addAttribute("request", request);
        model.addAttribute("bikeTypes", new String[]{"Electric", "Manual"});
        return "requestadd";
    }

    @PostMapping("/add")
    public String addRequest(@RequestParam String userName, @RequestParam String bikeType, Model model, HttpSession session) {
        RentalRequest request = new RentalRequest();
        request.setUserName(userName);
        request.setBikeType(bikeType);
        
        // Get user from session if available
        User currentUser = (User) session.getAttribute("user");
        if (currentUser != null) {
            request.setUserId(currentUser.getId());
            request.setUserType(currentUser.getUserType());
            request.setUserName(currentUser.getFirstName() + " " + currentUser.getLastName());
        } else {
            // Default to normal user if no session
            request.setUserType("normal");
        }
        
        // Set rental price based on bike type
        if ("Electric".equalsIgnoreCase(bikeType)) {
            request.setRentalPrice(25.0); // $25 for electric bikes
        } else {
            request.setRentalPrice(15.0); // $15 for manual bikes
        }
        
        // Calculate discounted price based on user type
        request.calculateDiscountedPrice();
        
        rentalRequestService.addRequest(request);
        
        // Prepare message with pricing information
        String message;
        if (request.getStatus().equals("Assigned")) {
            message = "Bike assigned successfully!";
        } else {
            if ("premium".equalsIgnoreCase(request.getUserType())) {
                message = "Request added with priority. You'll be notified when a bike is available.";
            } else {
                message = "Request added to queue. You'll be notified when a bike is available.";
            }
        }
        
        // Add pricing information to message
        message += " Regular price: $" + String.format("%.2f", request.getRentalPrice());
        if (request.getDiscountedPrice() < request.getRentalPrice()) {
            message += ", Your price: $" + String.format("%.2f", request.getDiscountedPrice()) + 
                      " (" + String.format("%.0f", (1 - request.getDiscountedPrice()/request.getRentalPrice()) * 100) + "% discount)";
        }
        
        model.addAttribute("message", message);
        
        // Get all requests and sort them by ID using our custom sorter
        List<RentalRequest> requests = rentalRequestService.getAllRequests();
        RequestSorter.sortById(requests);
        model.addAttribute("requests", requests);
        model.addAttribute("sortBy", "id"); // Default sort parameter
        
        return "requestlist";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        RentalRequest request = rentalRequestService.getAllRequests().stream()
                .filter(r -> r.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid ID"));
        model.addAttribute("request", request);
        return "requestedit";
    }

    @PostMapping("/edit")
    public String updateRequest(@RequestParam Long id, @RequestParam String userName, 
                               @RequestParam String bikeType, @RequestParam String status, 
                               @RequestParam(required = false) String userType,
                               @RequestParam(required = false) Integer userId,
                               Model model, HttpSession session) {
        // Get the existing request to preserve data
        RentalRequest existingRequest = rentalRequestService.getAllRequests().stream()
                .filter(r -> r.getId().equals(id))
                .findFirst()
                .orElse(null);
        
        RentalRequest updatedRequest = new RentalRequest();
        updatedRequest.setId(id);
        updatedRequest.setUserName(userName);
        updatedRequest.setBikeType(bikeType);
        updatedRequest.setStatus(status);
        
        // Preserve user information
        if (existingRequest != null) {
            updatedRequest.setUserId(existingRequest.getUserId());
            updatedRequest.setUserType(existingRequest.getUserType());
            updatedRequest.setRentalPrice(existingRequest.getRentalPrice());
        } else if (userId != null) {
            updatedRequest.setUserId(userId);
            updatedRequest.setUserType(userType != null ? userType : "normal");
            
            // Set rental price based on bike type
            if ("Electric".equalsIgnoreCase(bikeType)) {
                updatedRequest.setRentalPrice(25.0); // $25 for electric bikes
            } else {
                updatedRequest.setRentalPrice(15.0); // $15 for manual bikes
            }
        }
        
        // Calculate discounted price based on user type
        updatedRequest.calculateDiscountedPrice();
        
        rentalRequestService.updateRequest(updatedRequest);

        model.addAttribute("message", "Request updated successfully!");
        model.addAttribute("requests", rentalRequestService.getAllRequests()); // Refresh with latest data
        return "redirect:/requests"; // Navigate to list page
    }

    @GetMapping("/delete/{id}")
    public String showDeleteForm(@PathVariable Long id, Model model) {
        RentalRequest request = rentalRequestService.getAllRequests().stream()
                .filter(r -> r.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid ID"));
        model.addAttribute("request", request);
        return "requestdelete";
    }

    @PostMapping("/delete/{id}")
    public String deleteRequest(@PathVariable Long id, Model model) {
        rentalRequestService.deleteRequest(id);
        model.addAttribute("message", "Request deleted successfully!");
        model.addAttribute("requests", rentalRequestService.getAllRequests());
        return "redirect:/requests"; // Navigate to list page
    }
}