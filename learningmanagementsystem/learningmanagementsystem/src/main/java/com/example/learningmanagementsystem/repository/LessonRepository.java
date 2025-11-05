package com.example.learningmanagementsystem.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.learningmanagementsystem.entity.Lesson;
@Repository
public interface LessonRepository extends JpaRepository<Lesson,Long> {

    List<Lesson> findByCourseId(Long courseId);
    
}
