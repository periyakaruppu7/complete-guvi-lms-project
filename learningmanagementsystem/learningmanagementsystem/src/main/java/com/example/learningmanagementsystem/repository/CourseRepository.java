package com.example.learningmanagementsystem.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.learningmanagementsystem.entity.Course;

@Repository
public interface CourseRepository extends JpaRepository<Course,Long> {

    List<Course> findByInstructorId(Long instructorId);

    
}
