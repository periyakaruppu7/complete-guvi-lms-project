package com.example.learningmanagementsystem.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.learningmanagementsystem.entity.Course;
import com.example.learningmanagementsystem.entity.User;
import com.example.learningmanagementsystem.service.CourseService;
import com.example.learningmanagementsystem.service.EnrollmentService;
import com.example.learningmanagementsystem.service.UserService;

@Controller
public class StudentController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private UserService userService;

    // ✅ Signup page (GET)
    @GetMapping("/signup")
    public String signupForm(Model model) {
        model.addAttribute("user", new User());
        return "signup";
    }

    // ✅ Signup submission (POST)
    @PostMapping("/signup")
    public String signupSubmit(@ModelAttribute User user, Model model) {
        String result = userService.registerUser(user);

        if (result.equals("Email already registered!")) {
            model.addAttribute("error", result);
            return "signup";
        }

        model.addAttribute("message", "Signup successful! Please login.");
        return "login";
    }

    // ✅ User home page (Supports login using email OR username)
    @GetMapping("/user-home")
    public String userHome(Model model) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return "redirect:/login";
        }

        String loginIdentity = auth.getName(); // can be username OR email

        // ✅ Try username, then email
        User user = userService.findByUsername(loginIdentity);
        if (user == null) {
            user = userService.getUserByEmail(loginIdentity);
        }

        if (user == null) {
            return "redirect:/login"; // failsafe
        }

        model.addAttribute("username", user.getUsername()); 
        model.addAttribute("courses", courseService.getAllCourses());
        model.addAttribute("enrolledCourses", enrollmentService.getEnrolledCoursesForUser(user.getId()));

        return "user-home";
    }

    // ✅ Enroll course (supports login using email OR username)
    @PostMapping("/enroll")
    public String enrollCourse(@RequestParam Long courseId,
                               RedirectAttributes redirectAttributes) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return "redirect:/login";
        }

        String loginIdentity = auth.getName();

        User loggedInUser = userService.findByUsername(loginIdentity);
        if (loggedInUser == null) {
            loggedInUser = userService.getUserByEmail(loginIdentity);
        }

        if (loggedInUser == null) {
            return "redirect:/login";
        }

        boolean alreadyEnrolled = enrollmentService.isUserEnrolledInCourse(loggedInUser.getId(), courseId);
        if (alreadyEnrolled) {
            redirectAttributes.addFlashAttribute("error", "You are already enrolled in this course!");
            return "redirect:/user-home";
        }

        enrollmentService.enrollStudentInCourse(loggedInUser.getId(), courseId);
        redirectAttributes.addFlashAttribute("message", "You've successfully enrolled in the course!");
        return "redirect:/user-home";
    }

    // ✅ View lessons (supports login using email OR username)
    @GetMapping("/courses/{id}/lessons")
    public String viewCourseLessons(@PathVariable Long id, Model model) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return "redirect:/login";
        }

        String loginIdentity = auth.getName();

        User loggedInUser = userService.findByUsername(loginIdentity);
        if (loggedInUser == null) {
            loggedInUser = userService.getUserByEmail(loginIdentity);
        }

        if (loggedInUser == null) {
            return "redirect:/login";
        }

        if (!enrollmentService.isUserEnrolledInCourse(loggedInUser.getId(), id)) {
            return "redirect:/user-home";
        }

        Course course = courseService.getCourseById(id);
        if (course == null) {
            return "redirect:/user-home";
        }

        model.addAttribute("course", course);
        model.addAttribute("lessons", course.getLessons());

        return "course-lessons";
    }
}
