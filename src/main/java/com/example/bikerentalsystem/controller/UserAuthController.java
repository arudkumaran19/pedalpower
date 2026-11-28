package com.example.bikerentalsystem.controller;

import com.example.bikerentalsystem.model.User;
import com.example.bikerentalsystem.model.NormalUser;
import com.example.bikerentalsystem.model.PremiumUser;
import com.example.bikerentalsystem.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

@Controller
@RequestMapping("/user")
public class UserAuthController {

    @Autowired
    private UserService userService;

    // ================== AUTH ==================

    // Show login page
    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    // Handle login
    @PostMapping("/login")
    public String doLogin(@RequestParam String email,
                          @RequestParam String password,
                          HttpSession session,
                          Model model) throws IOException {

        User user = userService.authenticate(email, password);
        if (user != null) {
            session.setAttribute("user", user);
            return "redirect:/user/profile";
        } else {
            model.addAttribute("error", "Invalid email or password");
            return "login";
        }
    }

    // Show signup form
    @GetMapping("/signup")
    public String showSignupForm(Model model) {
        model.addAttribute("user", new User());
        
        // Add user type options with descriptions
        Map<String, String> userTypeDescriptions = new LinkedHashMap<>();
        userTypeDescriptions.put("normal", "Standard account with basic features");
        userTypeDescriptions.put("premium", "Premium account with discounts and priority booking");
        
        model.addAttribute("userTypes", userTypeDescriptions);
        
        return "signup";
    }

    // Handle signup
    @PostMapping("/signup")
    public String registerUser(@ModelAttribute User user, 
                             @RequestParam(value = "userType", defaultValue = "normal") String userType, 
                             Model model, 
                             RedirectAttributes redirectAttributes) throws IOException {
        try {
            // Validate form data
            if (user.getFirstName() == null || user.getFirstName().trim().isEmpty() ||
                user.getLastName() == null || user.getLastName().trim().isEmpty() ||
                user.getEmail() == null || user.getEmail().trim().isEmpty() ||
                user.getPassword() == null || user.getPassword().trim().isEmpty()) {
                
                model.addAttribute("error", "All fields are required");
                
                // Add user type options with descriptions for form redisplay
                Map<String, String> userTypeDescriptions = new LinkedHashMap<>();
                userTypeDescriptions.put("normal", "Standard account with basic features");
                userTypeDescriptions.put("premium", "Premium account with discounts and priority booking");
                model.addAttribute("userTypes", userTypeDescriptions);
                model.addAttribute("premiumBenefits", Arrays.asList(
                    "15% discount on all rentals",
                    "Priority booking for bikes and rides",
                    "Loyalty points with every booking",
                    "Access to premium membership tiers (Silver, Gold, Platinum)"
                ));
                
                return "signup";
            }
            
            // Check if email already exists
            if (userService.emailExists(user.getEmail())) {
                model.addAttribute("error", "Email already registered");
                
                // Add user type options with descriptions for form redisplay
                Map<String, String> userTypeDescriptions = new LinkedHashMap<>();
                userTypeDescriptions.put("normal", "Standard account with basic features");
                userTypeDescriptions.put("premium", "Premium account with discounts and priority booking");
                model.addAttribute("userTypes", userTypeDescriptions);
                model.addAttribute("premiumBenefits", Arrays.asList(
                    "15% discount on all rentals",
                    "Priority booking for bikes and rides",
                    "Loyalty points with every booking",
                    "Access to premium membership tiers (Silver, Gold, Platinum)"
                ));
                
                return "signup";
            }

            // Create the appropriate user type based on the selection
            if ("premium".equals(userType)) {
                PremiumUser premiumUser = new PremiumUser();
                premiumUser.setFirstName(user.getFirstName());
                premiumUser.setLastName(user.getLastName());
                premiumUser.setEmail(user.getEmail());
                premiumUser.setTown(user.getTown());
                premiumUser.setPassword(user.getPassword());
                premiumUser.setUserType("premium");
                userService.createUser(premiumUser);
                
                redirectAttributes.addFlashAttribute("success", "Your premium account has been created successfully! You can now log in and enjoy premium benefits.");
            } else {
                // Default to normal user
                NormalUser normalUser = new NormalUser();
                normalUser.setFirstName(user.getFirstName());
                normalUser.setLastName(user.getLastName());
                normalUser.setEmail(user.getEmail());
                normalUser.setTown(user.getTown());
                normalUser.setPassword(user.getPassword());
                normalUser.setUserType("normal");
                userService.createUser(normalUser);
                
                redirectAttributes.addFlashAttribute("success", "Your account has been created successfully! You can now log in.");
            }
            
            return "redirect:/user/login";
        } catch (Exception e) {
            model.addAttribute("error", "An error occurred during registration: " + e.getMessage());
            
            // Add user type options with descriptions for form redisplay
            Map<String, String> userTypeDescriptions = new LinkedHashMap<>();
            userTypeDescriptions.put("normal", "Standard account with basic features");
            userTypeDescriptions.put("premium", "Premium account with discounts and priority booking");
            model.addAttribute("userTypes", userTypeDescriptions);
            model.addAttribute("premiumBenefits", Arrays.asList(
                "15% discount on all rentals",
                "Priority booking for bikes and rides",
                "Loyalty points with every booking",
                "Access to premium membership tiers (Silver, Gold, Platinum)"
            ));
            
            return "signup";
        }
    }

    // ================== PROFILE ==================

    // View profile
    @GetMapping("/profile")
    public String viewProfile(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/user/login";
        }

        model.addAttribute("user", user);
        
        // Add user type to the model
        String userType = user.getUserType() != null ? user.getUserType() : "normal";
        model.addAttribute("userType", userType);
        model.addAttribute("userTypeDisplay", userType.substring(0, 1).toUpperCase() + userType.substring(1));
        
        // Add premium-specific attributes if applicable
        if (user instanceof PremiumUser) {
            PremiumUser premiumUser = (PremiumUser) user;
            model.addAttribute("isPremium", true);
            model.addAttribute("loyaltyPoints", premiumUser.getLoyaltyPoints());
            model.addAttribute("membershipTier", premiumUser.getMembershipTier());
            model.addAttribute("membershipTierDisplay", premiumUser.getMembershipTier().substring(0, 1).toUpperCase() + premiumUser.getMembershipTier().substring(1));
            model.addAttribute("discount", String.format("%.0f%%", premiumUser.calculateRentalDiscount() * 100));
        } else {
            model.addAttribute("isPremium", false);
        }
        
        return "profile";
    }

    // Show profile edit form
    @GetMapping("/profile/edit")
    public String showProfileEditForm(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/user/login";
        }

        model.addAttribute("user", user);
        model.addAttribute("userTypes", new String[]{"normal", "premium"});
        
        // Add premium-specific attributes if applicable
        if (user instanceof PremiumUser) {
            PremiumUser premiumUser = (PremiumUser) user;
            model.addAttribute("isPremium", true);
            model.addAttribute("loyaltyPoints", premiumUser.getLoyaltyPoints());
            model.addAttribute("membershipTier", premiumUser.getMembershipTier());
        } else {
            model.addAttribute("isPremium", false);
        }
        
        return "edit-profile";
    }

    // Handle profile update
    @PostMapping("/profile/update")
    public String updateProfile(@ModelAttribute User updatedUser,
                                @RequestParam(value = "userType", defaultValue = "normal") String userType,
                                HttpSession session) throws IOException {
        User sessionUser = (User) session.getAttribute("user");
        if (sessionUser == null) {
            return "redirect:/user/login";
        }

        updatedUser.setId(sessionUser.getId());
        
        // Check if user type is changing
        if (!userType.equals(sessionUser.getUserType())) {
            // Convert between user types if necessary
            if ("premium".equals(userType)) {
                // Convert to premium user
                PremiumUser premiumUser;
                if (sessionUser instanceof PremiumUser) {
                    premiumUser = (PremiumUser) sessionUser;
                } else {
                    premiumUser = new PremiumUser();
                }
                
                premiumUser.setId(updatedUser.getId());
                premiumUser.setFirstName(updatedUser.getFirstName());
                premiumUser.setLastName(updatedUser.getLastName());
                premiumUser.setEmail(updatedUser.getEmail());
                premiumUser.setTown(updatedUser.getTown());
                premiumUser.setPassword(updatedUser.getPassword());
                premiumUser.setUserType("premium");
                
                userService.updateUser(premiumUser);
                session.setAttribute("user", premiumUser);
            } else {
                // Convert to normal user
                NormalUser normalUser = new NormalUser();
                normalUser.setId(updatedUser.getId());
                normalUser.setFirstName(updatedUser.getFirstName());
                normalUser.setLastName(updatedUser.getLastName());
                normalUser.setEmail(updatedUser.getEmail());
                normalUser.setTown(updatedUser.getTown());
                normalUser.setPassword(updatedUser.getPassword());
                normalUser.setUserType("normal");
                
                userService.updateUser(normalUser);
                session.setAttribute("user", normalUser);
            }
        } else {
            // Same user type, just update fields
            if ("premium".equals(userType) && sessionUser instanceof PremiumUser) {
                // Update premium user
                PremiumUser premiumUser = (PremiumUser) sessionUser;
                premiumUser.setFirstName(updatedUser.getFirstName());
                premiumUser.setLastName(updatedUser.getLastName());
                premiumUser.setEmail(updatedUser.getEmail());
                premiumUser.setTown(updatedUser.getTown());
                premiumUser.setPassword(updatedUser.getPassword());
                
                userService.updateUser(premiumUser);
                session.setAttribute("user", premiumUser);
            } else {
                // Update normal user
                updatedUser.setUserType(userType);
                userService.updateUser(updatedUser);
                session.setAttribute("user", updatedUser);
            }
        }

        return "redirect:/user/profile";
    }
    @GetMapping("/profile/delete")
    public String deleteProfile(HttpSession session) throws IOException {
        User user = (User) session.getAttribute("user");

        if (user != null) {
            userService.deleteProfile(user.getId());
            session.invalidate(); // log out after deletion
        }

        return "redirect:/user/login";
    }

    // ================== LOGOUT ==================

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/user/login";
    }
} 
