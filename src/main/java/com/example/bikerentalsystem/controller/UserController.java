package com.example.bikerentalsystem.controller;

import com.example.bikerentalsystem.model.User;
import com.example.bikerentalsystem.model.NormalUser;
import com.example.bikerentalsystem.model.PremiumUser;
import com.example.bikerentalsystem.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    // Show all users
    @GetMapping
    public String viewAllUsers(Model model) throws IOException {
        List<User> users = userService.getAllUsers();
        model.addAttribute("users", users);
        return "users"; // JSP page: users.jsp
    }

    // Show create user form
    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("userTypes", new String[]{"normal", "premium"});
        return "create-user"; // JSP page: create-user.jsp
    }

    // Handle create user form submission
    @PostMapping("/create")
    public String createUser(@ModelAttribute User user, @RequestParam("userType") String userType, Model model) throws IOException {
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
        }
        return "redirect:/users";
    }

    // Show update form
    @GetMapping("/edit/{id}")
    public String showUpdateForm(@PathVariable int id, Model model) throws IOException {
        List<User> users = userService.getAllUsers();
        User existingUser = users.stream()
                .filter(u -> u.getId() == id)
                .findFirst()
                .orElse(null);

        if (existingUser == null) {
            model.addAttribute("error", "User not found");
            return "redirect:/users";
        }

        model.addAttribute("user", existingUser);
        model.addAttribute("userTypes", new String[]{"normal", "premium"});
        
        // Add premium-specific attributes if applicable
        if (existingUser instanceof PremiumUser) {
            PremiumUser premiumUser = (PremiumUser) existingUser;
            model.addAttribute("loyaltyPoints", premiumUser.getLoyaltyPoints());
            model.addAttribute("membershipTier", premiumUser.getMembershipTier());
        }
        
        return "edit-user"; // JSP page: edit-user.jsp
    }

    // Handle update form submission
    @PostMapping("/update")
    public String updateUser(@ModelAttribute User user, @RequestParam("userType") String userType) throws IOException {
        // Get existing user to determine current type
        List<User> users = userService.getAllUsers();
        User existingUser = users.stream()
                .filter(u -> u.getId() == user.getId())
                .findFirst()
                .orElse(null);
                
        if (existingUser == null) {
            return "redirect:/users";
        }
        
        // Check if user type is changing
        if (!userType.equals(existingUser.getUserType())) {
            // Convert between user types if necessary
            if ("premium".equals(userType)) {
                // Convert to premium user
                PremiumUser premiumUser = PremiumUser.fromUser(user);
                premiumUser.setUserType("premium");
                userService.updateUser(premiumUser);
            } else {
                // Convert to normal user
                NormalUser normalUser = NormalUser.fromUser(user);
                normalUser.setUserType("normal");
                userService.updateUser(normalUser);
            }
        } else {
            // Same user type, just update fields
            if ("premium".equals(userType) && existingUser instanceof PremiumUser) {
                // Update premium user
                PremiumUser premiumUser = (PremiumUser) existingUser;
                premiumUser.setFirstName(user.getFirstName());
                premiumUser.setLastName(user.getLastName());
                premiumUser.setEmail(user.getEmail());
                premiumUser.setTown(user.getTown());
                premiumUser.setPassword(user.getPassword());
                userService.updateUser(premiumUser);
            } else {
                // Update normal user or fallback
                user.setUserType(userType);
                userService.updateUser(user);
            }
        }
        
        return "redirect:/users";
    }

    // Delete user
    @GetMapping("/delete/{id}")
    public String deleteUser(@PathVariable int id) throws IOException {
        userService.deleteUser(id);
        return "redirect:/users";
    }
} 
