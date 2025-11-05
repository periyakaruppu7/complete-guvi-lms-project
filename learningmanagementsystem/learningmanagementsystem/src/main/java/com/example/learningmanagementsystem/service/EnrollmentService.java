package com.example.learningmanagementsystem.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.learningmanagementsystem.entity.Course;
import com.example.learningmanagementsystem.entity.Enrollment;
import com.example.learningmanagementsystem.entity.User;
import com.example.learningmanagementsystem.repository.CourseRepository;
import com.example.learningmanagementsystem.repository.EnrollmentRepository;
import com.example.learningmanagementsystem.repository.UserRepository;

@Service
public class EnrollmentService {

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CourseRepository courseRepository;

    /**
     * Returns all students enrolled in a specific course.
     */
    public List<User> getStudentsByCourse(Long courseId) {
        return enrollmentRepository.findStudentsByCourseId(courseId);
    }

    /**
     * Enroll a student if not already enrolled.
     */
    public void enrollStudentInCourse(Long userId, Long courseId) {

        // ✅ Prevent duplicate enrollments
        if (isUserEnrolledInCourse(userId, courseId)) {
            return;
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found with ID: " + courseId));

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(user);   // ✅ Correct
        enrollment.setCourse(course);  // ✅ Correct

        enrollmentRepository.save(enrollment);
    }

    /**
     * Checks if user is already enrolled.
     */
    public boolean isUserEnrolledInCourse(Long userId, Long courseId) {
    return enrollmentRepository.findByStudent_IdAndCourse_Id(userId, courseId).isPresent();
}


    /**
     * Returns all courses user is enrolled in.
     */
    public List<Course> getEnrolledCoursesForUser(Long userId) {
        return enrollmentRepository.findCoursesByStudentId(userId);
    }
}
