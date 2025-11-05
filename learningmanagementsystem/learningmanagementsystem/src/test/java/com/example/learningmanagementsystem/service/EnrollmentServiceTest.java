package com.example.learningmanagementsystem.service;


import com.example.learningmanagementsystem.entity.Course;
import com.example.learningmanagementsystem.entity.Enrollment;
import com.example.learningmanagementsystem.entity.User;
import com.example.learningmanagementsystem.repository.CourseRepository;
import com.example.learningmanagementsystem.repository.EnrollmentRepository;
import com.example.learningmanagementsystem.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EnrollmentServiceTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private EnrollmentService enrollmentService;

    private User user;
    private Course course;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        user = new User();
        user.setId(1L);

        course = new Course();
        course.setId(10L);
    }

    @Test
    void testGetStudentsByCourse() {
        List<User> mockStudents = List.of(user);

        when(enrollmentRepository.findStudentsByCourseId(10L)).thenReturn(mockStudents);

        List<User> result = enrollmentService.getStudentsByCourse(10L);

        assertEquals(1, result.size());
        assertEquals(user, result.get(0));
    }

    @Test
    void testEnrollStudentInCourse_Success() {
        when(enrollmentRepository.findByStudent_IdAndCourse_Id(1L, 10L)).thenReturn(Optional.empty());
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(courseRepository.findById(10L)).thenReturn(Optional.of(course));

        enrollmentService.enrollStudentInCourse(1L, 10L);

        // Verify enrollment saved
        verify(enrollmentRepository, times(1)).save(any(Enrollment.class));
    }

    @Test
    void testEnrollStudentInCourse_AlreadyEnrolled() {
        when(enrollmentRepository.findByStudent_IdAndCourse_Id(1L, 10L))
                .thenReturn(Optional.of(new Enrollment()));

        enrollmentService.enrollStudentInCourse(1L, 10L);

        // Should NOT save again
        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void testIsUserEnrolledInCourse_True() {
        when(enrollmentRepository.findByStudent_IdAndCourse_Id(1L, 10L))
                .thenReturn(Optional.of(new Enrollment()));

        assertTrue(enrollmentService.isUserEnrolledInCourse(1L, 10L));
    }

    @Test
    void testIsUserEnrolledInCourse_False() {
        when(enrollmentRepository.findByStudent_IdAndCourse_Id(1L, 10L))
                .thenReturn(Optional.empty());

        assertFalse(enrollmentService.isUserEnrolledInCourse(1L, 10L));
    }

    @Test
    void testGetEnrolledCoursesForUser() {
        List<Course> mockCourses = List.of(course);
        when(enrollmentRepository.findCoursesByStudentId(1L)).thenReturn(mockCourses);

        List<Course> result = enrollmentService.getEnrolledCoursesForUser(1L);

        assertEquals(1, result.size());
        assertEquals(course, result.get(0));
    }
}

