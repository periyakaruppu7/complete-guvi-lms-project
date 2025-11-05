package com.example.learningmanagementsystem.controller;

import com.example.learningmanagementsystem.entity.User;
import com.example.learningmanagementsystem.service.CourseService;
import com.example.learningmanagementsystem.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private CourseService courseService;

    // ✅ Admin Dashboard Home
    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        // ✅ FIX: Check if auth is null or not authenticated
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return "redirect:/login";
        }

        String username = auth.getName();
        User admin = userService.findByUsername(username);

        if (admin == null || !"ADMIN".equals(admin.getRole())) {
            return "redirect:/login";
        }

        model.addAttribute("adminName", admin.getUsername());
        model.addAttribute("totalUsers", userService.getAllUsers().size());
        model.addAttribute("totalCourses", courseService.getAllCourses().size());
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("courses", courseService.getAllCourses());

        return "admin-dashboard";
    }

    // ✅ Delete User
    @PostMapping("/delete-user/{id}")
    public String deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return "redirect:/admin/dashboard";
    }

    // ✅ Delete Course
    @PostMapping("/delete-course/{id}")
    public String deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return "redirect:/admin/dashboard";
    }

    // ✅ Approve or Reject Course
    @PostMapping("/approve-course/{id}")
    public String approveCourse(@PathVariable Long id) {
        courseService.approveCourse(id);
        return "redirect:/admin/dashboard";
    }
}