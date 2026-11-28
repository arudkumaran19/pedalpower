package com.example.bikerentalsystem.controller;
import com.example.bikerentalsystem.model.Driver;
import com.example.bikerentalsystem.model.Ride;
import com.example.bikerentalsystem.model.User;
import com.example.bikerentalsystem.model.PremiumUser;
import com.example.bikerentalsystem.service.DriverService;
import com.example.bikerentalsystem.service.RideService;
import com.example.bikerentalsystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@Controller
public class RideController {

    @Autowired
    private RideService rideService;
    
    @Autowired
    private DriverService driverService;
    
    @Autowired
    private UserService userService;

    @GetMapping("/create-ride")
    public String showCreateRideForm(Model model, HttpSession session) {
        Ride ride = new Ride();
        model.addAttribute("ride", ride);
        
        // Get user from session if available
        User currentUser = (User) session.getAttribute("user");
        if (currentUser != null) {
            // Set user information
            ride.setName(currentUser.getFirstName() + " " + currentUser.getLastName());
            
            // Add user type information to the model
            model.addAttribute("userType", currentUser.getUserType());
            model.addAttribute("isPremium", "premium".equalsIgnoreCase(currentUser.getUserType()));
            model.addAttribute("userId", currentUser.getId());
            
            // Add premium-specific information if applicable
            if (currentUser instanceof PremiumUser) {
                PremiumUser premiumUser = (PremiumUser) currentUser;
                model.addAttribute("membershipTier", premiumUser.getMembershipTier());
                model.addAttribute("priorityBooking", premiumUser.hasPriorityBooking());
            }
        } else {
            model.addAttribute("userType", "normal");
            model.addAttribute("isPremium", false);
        }
        
        // Add available drivers to the model
        try {
            List<Driver> availableDrivers = driverService.getAllDrivers().stream()
                    .filter(Driver::isAvailable)
                    .toList();
            model.addAttribute("availableDrivers", availableDrivers);
            
            // For premium users, add a note about priority driver assignment
            if (currentUser != null && "premium".equalsIgnoreCase(currentUser.getUserType())) {
                model.addAttribute("priorityMessage", "As a premium user, your ride request will be prioritized for driver assignment.");
            }
        } catch (IOException e) {
            model.addAttribute("error", "Error loading available drivers");
        }
        
        return "create-ride";
    }
    @PostMapping("/create-ride")
    public String submitRideForm(@ModelAttribute Ride ride, Model model, HttpSession session) {
        // Get user from session if available
        User currentUser = (User) session.getAttribute("user");
        if (currentUser != null) {
            // If premium user, set priority flag in the ride service
            boolean isPremium = "premium".equalsIgnoreCase(currentUser.getUserType());
            rideService.saveRide(ride, isPremium);
            
            // If premium user, add loyalty points
            if (currentUser instanceof PremiumUser) {
                try {
                    PremiumUser premiumUser = (PremiumUser) currentUser;
                    premiumUser.addLoyaltyPoints(10); // Add points for booking a ride
                    userService.updateUser(premiumUser);
                    session.setAttribute("user", premiumUser); // Update session
                } catch (IOException e) {
                    // Log error but continue
                    System.err.println("Error updating premium user loyalty points: " + e.getMessage());
                }
            }
        } else {
            // No user in session, save without priority
            rideService.saveRide(ride);
        }
        
        return "redirect:/all-rides"; // 🔁 Redirect to All Rides
    }
    @GetMapping("/all-rides")
    public String viewAllRides(Model model) {
        model.addAttribute("rides", rideService.getAllRides());
        return "all-rides";
    }
    @GetMapping("/edit-ride/{id}")
    public String showEditForm(@PathVariable int id, Model model) {
        List<Ride> rides = rideService.getAllRides();
        if (id >= 0 && id < rides.size()) {
            Ride ride = rides.get(id);
            model.addAttribute("ride", ride);
            
            // Add available drivers to the model
            try {
                List<Driver> allDrivers = driverService.getAllDrivers();
                
                // Include the currently assigned driver (if any) and all available drivers
                List<Driver> availableDrivers = allDrivers.stream()
                        .filter(d -> d.isAvailable() || 
                                (ride.getDriverId() != null && 
                                 ride.getDriverId().equals(d.getDriverId())))
                        .toList();
                
                model.addAttribute("availableDrivers", availableDrivers);
                
                // If a driver is already assigned, add it to the model
                if (ride.getDriverId() != null && !ride.getDriverId().isEmpty()) {
                    Driver currentDriver = allDrivers.stream()
                            .filter(d -> d.getDriverId().equals(ride.getDriverId()))
                            .findFirst()
                            .orElse(null);
                    
                    if (currentDriver != null) {
                        model.addAttribute("currentDriver", currentDriver);
                    }
                }
            } catch (IOException e) {
                model.addAttribute("error", "Error loading available drivers");
            }
            
            return "edit-ride";
        }
        return "redirect:/all-rides";
    }
    @PostMapping("/update-ride/{id}")
    public String updateRide(@PathVariable int id, @ModelAttribute Ride ride) {
        rideService.updateRide(id, ride);
        return "redirect:/all-rides";
    }
    @GetMapping("/delete-ride/{id}")
    public String deleteRide(@PathVariable int id) {
        rideService.deleteRide(id);
        return "redirect:/all-rides";
    }
    @GetMapping("/search-rides")
    public String searchRides(@RequestParam("location") String location, Model model) {
        List<Ride> filteredRides = rideService.searchRidesByLocation(location);
        model.addAttribute("rides", filteredRides);
        return "all-rides";
    }
}