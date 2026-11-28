package com.example.bikerentalsystem.controller;

import com.example.bikerentalsystem.model.Bike;
import com.example.bikerentalsystem.model.RentalRequest;
import com.example.bikerentalsystem.model.User;
import com.example.bikerentalsystem.service.BikeService;
import com.example.bikerentalsystem.service.FeedbackService;
import com.example.bikerentalsystem.service.RentalRequestService;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class HomeController {

    @Autowired
    private BikeService bikeService;
    
    @Autowired
    private RentalRequestService rentalRequestService;
    
    @Autowired
    private FeedbackService feedbackService;

    @GetMapping("/")
    public String home(Model model, HttpSession session) {
        // Get featured bikes (top rated bikes)
        List<Bike> featuredBikes = bikeService.getAllBikes("rating");
        // Limit to top 3 bikes if there are more
        if (featuredBikes.size() > 3) {
            featuredBikes = featuredBikes.subList(0, 3);
        }
        
        // Get recent feedback for the feedback display
        model.addAttribute("recentFeedback", feedbackService.getRecentFeedback(3));
        
        // Add a new rental request object for the form
        model.addAttribute("rentalRequest", new RentalRequest());
        
        // Get available bikes for rental module
        model.addAttribute("availableBikes", bikeService.getAvailableBikes());
        
        // Add user information if logged in
        User currentUser = (User) session.getAttribute("user");
        model.addAttribute("currentUser", currentUser);
        
        // Check if user is admin
        boolean isAdmin = false;
        if (currentUser != null && "admin".equalsIgnoreCase(currentUser.getUserType())) {
            isAdmin = true;
        }
        model.addAttribute("isAdmin", isAdmin);
        
        model.addAttribute("featuredBikes", featuredBikes);
        return "index";
    }
    
    @PostMapping("/request-ride")
    public String requestRide(@ModelAttribute RentalRequest rentalRequest, 
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        // Check if user is logged in
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            redirectAttributes.addFlashAttribute("error", "Please log in to request a ride");
            return "redirect:/user/login";
        }
        
        // Set user information
        rentalRequest.setUserName(currentUser.getFirstName() + " " + currentUser.getLastName());
        rentalRequest.setUserId(currentUser.getId());
        rentalRequest.setStatus("Pending");
        
        // Add the request
        rentalRequestService.addRequest(rentalRequest);
        
        redirectAttributes.addFlashAttribute("success", "Your ride request has been submitted successfully!");
        return "redirect:/";
    }
}
