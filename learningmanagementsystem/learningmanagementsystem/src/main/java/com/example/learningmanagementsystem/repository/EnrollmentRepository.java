package com.example.learningmanagementsystem.repository;

import com.example.learningmanagementsystem.entity.Enrollment;
import com.example.learningmanagementsystem.entity.Course;
import com.example.learningmanagementsystem.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    // ✅ Check if a student is already enrolled in a course
    Optional<Enrollment> findByStudent_IdAndCourse_Id(Long studentId, Long courseId);

    // ✅ Get all enrollments for a specific course
    List<Enrollment> findByCourse_Id(Long courseId);

    // ✅ Get all courses a specific student is enrolled in
    @Query("SELECT e.course FROM Enrollment e WHERE e.student.id = :studentId")
    List<Course> findCoursesByStudentId(Long studentId);

    // ✅ Get all students enrolled in a specific course
    @Query("SELECT e.student FROM Enrollment e WHERE e.course.id = :courseId")
    List<User> findStudentsByCourseId(Long courseId);
}
