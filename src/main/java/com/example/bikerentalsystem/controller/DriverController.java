package com.example.bikerentalsystem.controller;

import com.example.bikerentalsystem.model.Driver;
import com.example.bikerentalsystem.service.DriverService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("/drivers")
public class DriverController {

    @Autowired
    private DriverService driverService;

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("driver", new Driver());
        return "driver-registration";
    }

    @PostMapping("/register")
    public String registerDriver(@ModelAttribute Driver driver,
                                 @RequestParam("imageFile") MultipartFile imageFile,
                                 Model model) {
        System.out.println("Driver registration initiated for: " + driver.getDriverName());
        try {
            // Validate contact number
            if (!driverService.isValidContactNumber(driver.getContactNumber())) {
                System.out.println("Invalid contact number: " + driver.getContactNumber());
                model.addAttribute("error", "Invalid contact number. Must start with 077, 074, 076, 072, 071, or 070 and be 10 digits long.");
                return "driver-registration";
            }

            // Validate license number
            if (!driverService.isValidLicenseNumber(driver.getLicenseNumber())) {
                System.out.println("Invalid license number: " + driver.getLicenseNumber());
                model.addAttribute("error", "Invalid license number. Must be exactly 16 digits.");
                return "driver-registration";
            }

            // Validate email format
            if (driver.getDriverEmail() == null || !driver.getDriverEmail().matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
                System.out.println("Invalid email format: " + driver.getDriverEmail());
                model.addAttribute("error", "Please enter a valid email address.");
                return "driver-registration";
            }

            // Validate image file
            if (imageFile == null || imageFile.isEmpty()) {
                System.out.println("Missing image file");
                model.addAttribute("error", "Please select a profile image.");
                return "driver-registration";
            }

            // Add the driver
            System.out.println("All validations passed, adding driver to the system...");
            driverService.addDriver(driver, imageFile);
            
            // Log the driver ID for debugging
            System.out.println("Driver successfully registered with ID: " + driver.getDriverId());
            System.out.println("Redirecting to: /drivers/profile/" + driver.getDriverId());
            
            // Store driver in session or model for profile page
            model.addAttribute("driver", driver);
            model.addAttribute("success", "Driver registration successful!");
            
            // Return to profile page
            return "redirect:/drivers/profile/" + driver.getDriverId();
        } catch (IOException e) {
            // Handle specific error messages from service
            System.err.println("IOException in driver registration: " + e.getMessage());
            e.printStackTrace();
            
            if (e.getMessage().contains("email address already exists")) {
                model.addAttribute("error", "A driver with this email address already exists. Please use a different email.");
            } else if (e.getMessage().contains("license number already exists")) {
                model.addAttribute("error", "A driver with this license number already exists. Please check your license number.");
            } else {
                // Generic error for other IO issues
                model.addAttribute("error", "Error registering driver: " + e.getMessage());
            }
            return "driver-registration";
        } catch (Exception e) {
            // Catch any other unexpected exceptions
            System.err.println("Unexpected error in driver registration: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("error", "An unexpected error occurred. Please try again later.");
            return "driver-registration";
        }
    }

    @GetMapping("/profile/{driverId}")
    public String showDriverProfile(@PathVariable String driverId, Model model) throws IOException {
        System.out.println("Attempting to show driver profile for ID: " + driverId);
        try {
            Driver driver = driverService.getDriverById(driverId);
            if (driver == null) {
                System.err.println("Driver not found with ID: " + driverId);
                model.addAttribute("error", "Driver not found with ID: " + driverId);
                return "redirect:/admin/drivers?error=Driver+not+found+with+ID:+" + driverId;
            }
            System.out.println("Driver found: " + driver.getDriverName() + " (ID: " + driver.getDriverId() + ")");
            model.addAttribute("driver", driver);
            return "driver-profile";
        } catch (Exception e) {
            System.err.println("Error loading driver profile: " + e.getMessage());
            e.printStackTrace();
            return "redirect:/admin/drivers?error=Error+loading+driver:+" + e.getMessage();
        }
    }

    @GetMapping("/management")
    public String showDriverManagement(Model model) throws IOException {
        List<Driver> drivers = driverService.getAllDrivers();
        System.out.println("Total drivers: " + drivers.size()); // Debug log
        model.addAttribute("drivers", drivers);
        return "admin-management";
    }

    @GetMapping("/edit/{driverId}")
    public String showEditForm(@PathVariable String driverId, Model model) {
        try {
            Driver driver = driverService.getDriverById(driverId);
            if (driver == null) {
                return "redirect:/admin/drivers?error=Driver+not+found+with+ID:+" + driverId;
            }
            model.addAttribute("driver", driver);
            return "driver-edit";
        } catch (IOException e) {
            return "redirect:/admin/drivers?error=Error+loading+driver:+" + e.getMessage();
        }
    }

    @PostMapping("/update")
    public String updateDriver(@ModelAttribute Driver driver,
                               @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                               Model model) throws IOException {
        // Validate contact number and license number
        if (!driverService.isValidContactNumber(driver.getContactNumber())) {
            model.addAttribute("error", "Invalid contact number. Must start with 077, 074, 076, 072, 071, or 070 and be 10 digits long.");
            model.addAttribute("driver", driver);
            return "driver-edit";
        }

        if (!driverService.isValidLicenseNumber(driver.getLicenseNumber())) {
            model.addAttribute("error", "Invalid license number. Must be exactly 16 digits.");
            model.addAttribute("driver", driver);
            return "driver-edit";
        }
        
        // Process image if provided
        if (imageFile != null && !imageFile.isEmpty()) {
            String imagePath = driverService.saveImage(imageFile);
            driver.setDriverImagePath(imagePath);
        }
        
        // Update driver information
        driverService.updateDriver(driver);
        return "redirect:/drivers/profile/" + driver.getDriverId();
    }

    @GetMapping("/delete/{driverId}")
    public String deleteDriver(@PathVariable String driverId, HttpServletRequest request) {
        try {
            // Get the referrer URL to determine where the request came from
            String referer = request.getHeader("Referer");
            
            // Check if driver exists
            Driver driver = driverService.getDriverById(driverId);
            if (driver == null) {
                return "redirect:/admin/drivers?error=Cannot+delete:+Driver+not+found+with+ID:+" + driverId;
            }
            
            // Delete the driver account
            driverService.deleteDriver(driverId);
            
            // If the request came from the driver profile page, redirect to the home page
            // Otherwise, redirect back to the admin drivers page
            if (referer != null && referer.contains("/drivers/profile/")) {
                return "redirect:/bikes?success=Account+successfully+deleted"; // Redirect to home page after self-deletion
            } else {
                return "redirect:/admin/drivers?success=Driver+successfully+deleted"; // Redirect to admin page after admin deletion
            }
        } catch (IOException e) {
            return "redirect:/admin/drivers?error=Error+deleting+driver:+" + e.getMessage();
        }
    }

    @GetMapping("/toggle-availability/{driverId}")
    public String toggleAvailability(@PathVariable String driverId) {
        try {
            Driver driver = driverService.getDriverById(driverId);
            if (driver == null) {
                return "redirect:/admin/drivers?error=Cannot+toggle+availability:+Driver+not+found+with+ID:+" + driverId;
            }
            
            // Toggle availability status
            boolean newStatus = !driver.isAvailable();
            driver.setAvailable(newStatus);
            driverService.updateDriver(driver);
            
            String statusMessage = newStatus ? "available" : "unavailable";
            return "redirect:/admin/drivers?success=Driver+status+changed+to+" + statusMessage;
        } catch (IOException e) {
            return "redirect:/admin/drivers?error=Error+toggling+availability:+" + e.getMessage();
        }
    }
}