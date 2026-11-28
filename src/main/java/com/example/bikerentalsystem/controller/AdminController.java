package com.example.bikerentalsystem.controller;

import com.example.bikerentalsystem.model.User;
import com.example.bikerentalsystem.model.NormalUser;
import com.example.bikerentalsystem.model.PremiumUser;
import com.example.bikerentalsystem.service.BikeService;
import com.example.bikerentalsystem.service.DriverService;
import com.example.bikerentalsystem.service.FeedbackService;
import com.example.bikerentalsystem.service.RentalRequestService;
import com.example.bikerentalsystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Controller
public class AdminController {

    @Autowired
    private BikeService bikeService;

    @Autowired
    private FeedbackService feedbackService;

    @Autowired
    private RentalRequestService rentalRequestService;

    @Autowired
    private UserService userService;
    
    @Autowired
    private DriverService driverService;

    @GetMapping("/admin")
    public String showAdminDashboard() {
        return "admin-dashboard";
    }

    @GetMapping("/admin/bikes")
    public String viewBikes(Model model) {
        model.addAttribute("bikes", bikeService.getAllBikes("src/main/resources/data/bikes.txt"));
        return "bikelist";
    }

    @GetMapping("/admin/rentals")
    public String viewRentalRequests(Model model) {
        model.addAttribute("rentalRequests", rentalRequestService.getAllRequests());
        return "requestlist";
    }

    @GetMapping("/admin/feedbacks")
    public String viewFeedbacks(Model model) {
        model.addAttribute("feedbacks", feedbackService.getAllFeedbacks());
        return "feedbacklist";
    }
    @GetMapping("/admin/users")
    public String viewUsers(Model model) {
        try {
            List<User> allUsers = userService.getAllUsers();
            model.addAttribute("users", allUsers);
            
            // Count users by type
            long normalUserCount = allUsers.stream()
                    .filter(u -> !(u instanceof PremiumUser))
                    .count();
            long premiumUserCount = allUsers.stream()
                    .filter(u -> u instanceof PremiumUser)
                    .count();
            
            model.addAttribute("normalUserCount", normalUserCount);
            model.addAttribute("premiumUserCount", premiumUserCount);
            model.addAttribute("userTypes", new String[]{"normal", "premium"});
        } catch (IOException e) {
            model.addAttribute("error", "Unable to load users.");
            model.addAttribute("users", new ArrayList<>()); // avoid null on error
        }
        return "users";
    }
    
    @GetMapping("/admin/users/create")
    public String showCreateUserForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("userTypes", new String[]{"normal", "premium"});
        model.addAttribute("action", "create");
        return "admin-user-form";
    }
    
    @PostMapping("/admin/users/create")
    public String createUser(@ModelAttribute User user, 
                           @RequestParam("userType") String userType,
                           RedirectAttributes redirectAttributes) {
        try {
            // Check if email already exists
            if (userService.emailExists(user.getEmail())) {
                redirectAttributes.addFlashAttribute("error", "Email already exists");
                return "redirect:/admin/users/create";
            }
            
            // Create the appropriate user type
            if ("premium".equals(userType)) {
                PremiumUser premiumUser = new PremiumUser();
                premiumUser.setFirstName(user.getFirstName());
                premiumUser.setLastName(user.getLastName());
                premiumUser.setEmail(user.getEmail());
                premiumUser.setTown(user.getTown());
                premiumUser.setPassword(user.getPassword());
                premiumUser.setUserType("premium");
                userService.createUser(premiumUser);
            } else {
                NormalUser normalUser = new NormalUser();
                normalUser.setFirstName(user.getFirstName());
                normalUser.setLastName(user.getLastName());
                normalUser.setEmail(user.getEmail());
                normalUser.setTown(user.getTown());
                normalUser.setPassword(user.getPassword());
                normalUser.setUserType("normal");
                userService.createUser(normalUser);
            }
            
            redirectAttributes.addFlashAttribute("success", "User created successfully");
            return "redirect:/admin/users";
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error", "Error creating user: " + e.getMessage());
            return "redirect:/admin/users/create";
        }
    }
    
    @GetMapping("/admin/users/edit/{id}")
    public String showEditUserForm(@PathVariable int id, Model model, RedirectAttributes redirectAttributes) {
        try {
            List<User> users = userService.getAllUsers();
            User user = users.stream()
                    .filter(u -> u.getId() == id)
                    .findFirst()
                    .orElse(null);
            
            if (user == null) {
                redirectAttributes.addFlashAttribute("error", "User not found");
                return "redirect:/admin/users";
            }
            
            model.addAttribute("user", user);
            model.addAttribute("userTypes", new String[]{"normal", "premium"});
            model.addAttribute("action", "edit");
            
            // Add premium-specific attributes if applicable
            if (user instanceof PremiumUser) {
                PremiumUser premiumUser = (PremiumUser) user;
                model.addAttribute("isPremium", true);
                model.addAttribute("loyaltyPoints", premiumUser.getLoyaltyPoints());
                model.addAttribute("membershipTier", premiumUser.getMembershipTier());
            } else {
                model.addAttribute("isPremium", false);
            }
            
            return "admin-user-form";
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error", "Error loading user: " + e.getMessage());
            return "redirect:/admin/users";
        }
    }
    
    @PostMapping("/admin/users/edit/{id}")
    public String updateUser(@PathVariable int id, 
                           @ModelAttribute User updatedUser,
                           @RequestParam("userType") String userType,
                           RedirectAttributes redirectAttributes) {
        try {
            List<User> users = userService.getAllUsers();
            User existingUser = users.stream()
                    .filter(u -> u.getId() == id)
                    .findFirst()
                    .orElse(null);
            
            if (existingUser == null) {
                redirectAttributes.addFlashAttribute("error", "User not found");
                return "redirect:/admin/users";
            }
            
            // Check if user type is changing
            if (!userType.equals(existingUser.getUserType())) {
                // Convert between user types if necessary
                if ("premium".equals(userType)) {
                    // Convert to premium user
                    PremiumUser premiumUser = PremiumUser.fromUser(updatedUser);
                    premiumUser.setUserType("premium");
                    userService.updateUser(premiumUser);
                } else {
                    // Convert to normal user
                    NormalUser normalUser = NormalUser.fromUser(updatedUser);
                    normalUser.setUserType("normal");
                    userService.updateUser(normalUser);
                }
            } else {
                // Same user type, just update fields
                if ("premium".equals(userType) && existingUser instanceof PremiumUser) {
                    // Update premium user
                    PremiumUser premiumUser = (PremiumUser) existingUser;
                    premiumUser.setFirstName(updatedUser.getFirstName());
                    premiumUser.setLastName(updatedUser.getLastName());
                    premiumUser.setEmail(updatedUser.getEmail());
                    premiumUser.setTown(updatedUser.getTown());
                    premiumUser.setPassword(updatedUser.getPassword());
                    userService.updateUser(premiumUser);
                } else {
                    // Update normal user or fallback
                    updatedUser.setUserType(userType);
                    userService.updateUser(updatedUser);
                }
            }
            
            redirectAttributes.addFlashAttribute("success", "User updated successfully");
            return "redirect:/admin/users";
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error", "Error updating user: " + e.getMessage());
            return "redirect:/admin/users/edit/" + id;
        }
    }
    
    @GetMapping("/admin/users/delete/{id}")
    public String deleteUser(@PathVariable int id, RedirectAttributes redirectAttributes) {
        try {
            boolean deleted = userService.deleteUser(id);
            if (deleted) {
                redirectAttributes.addFlashAttribute("success", "User deleted successfully");
            } else {
                redirectAttributes.addFlashAttribute("error", "User not found");
            }
        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting user: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }
    
    @GetMapping("/admin/drivers")
    public String viewDrivers(Model model, RedirectAttributes redirectAttributes,
                            @RequestParam(required = false) String error,
                            @RequestParam(required = false) String success) {
        try {
            // Add any error or success messages passed as query parameters
            if (error != null && !error.isEmpty()) {
                model.addAttribute("error", error);
            }
            
            if (success != null && !success.isEmpty()) {
                model.addAttribute("success", success);
            }
            
            model.addAttribute("drivers", driverService.getAllDrivers());
            return "admin-management";
        } catch (IOException e) {
            model.addAttribute("error", "Unable to load drivers: " + e.getMessage());
            model.addAttribute("drivers", new ArrayList<>()); // avoid null on error
            return "admin-management";
        }
    }
}