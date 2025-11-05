package com.example.learningmanagementsystem.service;

import com.example.learningmanagementsystem.entity.Course;
import com.example.learningmanagementsystem.entity.Enrollment; // ✅ Fixed import
import com.example.learningmanagementsystem.repository.CourseRepository;
import com.example.learningmanagementsystem.repository.EnrollmentRepository; // ✅ Fixed import
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class CourseService {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository; // ✅ Fixed

    // ✅ Add a new course
    public String addCourse(Course course) {
        if (course.getTitle() == null || course.getTitle().isEmpty()) {
            return "Course title cannot be empty!";
        }
        courseRepository.save(course);
        return "Course added successfully!";
    }

    // ✅ Get all courses
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    // ✅ Get a specific course by ID
    public Course getCourseById(Long id) {
        Optional<Course> course = courseRepository.findById(id);
        return course.orElse(null);
    }

    // ✅ Update existing course
    public String updateCourse(Long id, Course updatedCourse) {
        Optional<Course> existingCourseOpt = courseRepository.findById(id);
        if (existingCourseOpt.isEmpty()) {
            return "Course not found!";
        }

        Course existingCourse = existingCourseOpt.get();
        existingCourse.setTitle(updatedCourse.getTitle());
        existingCourse.setDescription(updatedCourse.getDescription());

        courseRepository.save(existingCourse);
        return "Course updated successfully!";
    }

    // ✅ Delete a course by ID (safe delete)
    @Transactional
public String deleteCourse(Long id) {
    if (!courseRepository.existsById(id)) {
        return "Course not found!";
    }

    // ✅ Step 1: Delete all enrollments where course.id = id
    List<Enrollment> enrollments = enrollmentRepository.findByCourse_Id(id);
    enrollmentRepository.deleteAll(enrollments);

    // ✅ Step 2: Delete the course
    courseRepository.deleteById(id);

    return "Course deleted successfully!";
}


    // ✅ Approve a course
    public void approveCourse(Long id) {
        Course course = courseRepository.findById(id).orElse(null);
        if (course != null) {
            course.setApproved(true);
            courseRepository.save(course);
        }
    }

    // ✅ Get all courses by instructor
    public List<Course> getCoursesByInstructor(Long instructorId) {
        return courseRepository.findByInstructorId(instructorId);
    }
}