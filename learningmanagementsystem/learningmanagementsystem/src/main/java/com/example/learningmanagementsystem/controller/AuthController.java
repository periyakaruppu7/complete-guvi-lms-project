package com.example.learningmanagementsystem.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.example.learningmanagementsystem.configs.JwtUtil;
import com.example.learningmanagementsystem.service.UserService;

@Controller
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private UserService userService;

    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String showLoginPage(Model model) {
        model.addAttribute("user", new com.example.learningmanagementsystem.entity.User());
        return "login";
    }

    @PostMapping("/login")
    public String handleLogin(@RequestParam String username,
            @RequestParam String password,
            HttpSession session,
            HttpServletResponse response,
            Model model) {
        try {

            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password));

            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            String jwt = jwtUtil.generateToken(userDetails.getUsername());

            Cookie cookie = new Cookie("jwtToken", jwt);
            cookie.setHttpOnly(true);
            cookie.setPath("/");
            cookie.setMaxAge(24 * 60 * 60);
            response.addCookie(cookie);

            // ✅ Corrected User Lookup (Email first, then username)
            com.example.learningmanagementsystem.entity.User dbUser = userService
                    .getUserByEmail(userDetails.getUsername());

            if (dbUser == null) {
                dbUser = userService.findByUsername(userDetails.getUsername());
            }

            session.setAttribute("loggedInUser", dbUser);

            /// ✅ Step 6: Role-Based Redirect
            if (userDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
                return "redirect:/admin/dashboard";
            }

            if (userDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_INSTRUCTOR"))) {
                return "redirect:/instructor/dashboard";
            }

            return "redirect:/user-home"; // Default for STUDENT

        } catch (Exception e) {
            model.addAttribute("error", "Invalid username or password!");
            return "login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpServletResponse response, HttpSession session) {
        // ✅ Remove JWT Cookie
        Cookie cookie = new Cookie("jwtToken", "");
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(0); // Delete it
        response.addCookie(cookie);

        // ✅ Invalidate session
        session.invalidate();

        // ✅ Clear security context
        org.springframework.security.core.context.SecurityContextHolder.clearContext();

        return "redirect:/login?logout";
    }

    // ✅ REST API: JWT login for Postman / API clients
    @PostMapping("/api/auth/login")
    @ResponseBody
    public ResponseEntity<?> apiLogin(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, password));

            String token = jwtUtil.generateToken(username);

            return ResponseEntity.ok(Map.of(
                    "username", username,
                    "jwt", token));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid credentials"));
        }
    }
}