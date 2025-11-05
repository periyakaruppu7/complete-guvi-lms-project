package com.example.learningmanagementsystem.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.learningmanagementsystem.entity.Course;
import com.example.learningmanagementsystem.entity.User;
import com.example.learningmanagementsystem.service.CourseService;
import com.example.learningmanagementsystem.service.EnrollmentService;
import com.example.learningmanagementsystem.service.LessonService;
import com.example.learningmanagementsystem.service.UserService;

@Controller
@RequestMapping("/instructor")
@PreAuthorize("hasRole('INSTRUCTOR')")
public class InstructorController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private LessonService lessonService;

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private UserService userService;

    @GetMapping("/dashboard")
public String instructorDashboard(Model model) {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    
    // ✅ FIX: Check if auth is null or not authenticated
    if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
        return "redirect:/login";
    }

    String username = auth.getName();
    User instructor = userService.findByUsername(username);
    
    if (instructor == null || !"INSTRUCTOR".equals(instructor.getRole())) {
        return "redirect:/login";
    }

    List<Course> courses = courseService.getCoursesByInstructor(instructor.getId());
    model.addAttribute("instructorName", instructor.getUsername());
    model.addAttribute("courses", courses);
    model.addAttribute("totalCourses", courses.size());

    return "instructor-dashboard";
}

    // ✅ Create Course
    @PostMapping("/add-course")
    public String addCourse(@ModelAttribute Course course, Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        
        User instructor = userService.findByUsername(username);
        if (instructor != null) {
            course.setInstructor(instructor);
            courseService.addCourse(course);
        }
        return "redirect:/instructor/dashboard";
    }

    // ✅ Add Lesson to a Course
    @PostMapping("/add-lesson/{courseId}")
    public String addLesson(@PathVariable Long courseId, 
                          @RequestParam String title,
                          @RequestParam String content,
                          @RequestParam(required = false) String pdfUrl,
                          @RequestParam(required = false) String videoUrl) {
        lessonService.addLesson(courseId, title, content, pdfUrl, videoUrl);
        return "redirect:/instructor/dashboard";
    }

    // ✅ View Enrolled Students
    @GetMapping("/course/{courseId}/students")
    public String viewStudents(@PathVariable Long courseId, Model model) {
        List<User> students = enrollmentService.getStudentsByCourse(courseId);
        model.addAttribute("students", students);
        return "instructor-students";
    }
}