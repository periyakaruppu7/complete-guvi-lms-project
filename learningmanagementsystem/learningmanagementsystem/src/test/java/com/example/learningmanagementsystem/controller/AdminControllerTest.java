package com.example.learningmanagementsystem.controller;


import com.example.learningmanagementsystem.entity.User;
import com.example.learningmanagementsystem.service.CourseService;
import com.example.learningmanagementsystem.service.UserService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.ui.Model;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class AdminControllerTest {

    @InjectMocks
    private AdminController adminController;

    @Mock
    private UserService userService;

    @Mock
    private CourseService courseService;

    @Mock
    private Model model;

    @Mock
    private Authentication authentication;

    @Mock
    private SecurityContext securityContext;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    void testAdminDashboardSuccess() {
        User admin = new User();
        admin.setUsername("admin");
        admin.setRole("ADMIN");

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("admin");

        when(userService.findByUsername("admin")).thenReturn(admin);
        when(userService.getAllUsers()).thenReturn(List.of());
        when(courseService.getAllCourses()).thenReturn(List.of());

        String view = adminController.adminDashboard(model);

        assertEquals("admin-dashboard", view);
        verify(model).addAttribute(eq("adminName"), eq("admin"));
        verify(model).addAttribute(eq("totalUsers"), eq(0));
        verify(model).addAttribute(eq("totalCourses"), eq(0));
    }

    @Test
    void testAdminDashboardNotLoggedIn() {
        when(securityContext.getAuthentication()).thenReturn(null);

        String view = adminController.adminDashboard(model);
        assertEquals("redirect:/login", view);
    }

    @Test
    void testAdminDashboardWrongRole() {
        User user = new User();
        user.setRole("STUDENT");

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(authentication.getName()).thenReturn("user");
        when(userService.findByUsername("user")).thenReturn(user);

        String view = adminController.adminDashboard(model);
        assertEquals("redirect:/login", view);
    }

    @Test
    void testDeleteUser() {
        String result = adminController.deleteUser(1L);

        assertEquals("redirect:/admin/dashboard", result);
        verify(userService).deleteUser(1L);
    }

    @Test
    void testDeleteCourse() {
        String result = adminController.deleteCourse(5L);

        assertEquals("redirect:/admin/dashboard", result);
        verify(courseService).deleteCourse(5L);
    }

    @Test
    void testApproveCourse() {
        String result = adminController.approveCourse(10L);

        assertEquals("redirect:/admin/dashboard", result);
        verify(courseService).approveCourse(10L);
    }
}

