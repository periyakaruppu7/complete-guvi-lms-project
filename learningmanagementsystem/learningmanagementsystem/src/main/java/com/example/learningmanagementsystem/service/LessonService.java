package com.example.learningmanagementsystem.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.learningmanagementsystem.entity.Course;
import com.example.learningmanagementsystem.entity.Lesson;
import com.example.learningmanagementsystem.repository.CourseRepository;
import com.example.learningmanagementsystem.repository.LessonRepository;

@Service
public class LessonService {
    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private CourseRepository courseRepository;

    public void addLesson(Long courseId, Lesson lesson) {
        Course course = courseRepository.findById(courseId).orElse(null);
        if (course != null) {
            lesson.setCourse(course);
            lessonRepository.save(lesson);
        }
    }

    public List<Lesson> getLessonsByCourse(Long courseId) {
        return lessonRepository.findByCourseId(courseId);
    }

    public LessonService(LessonRepository lessonRepository, CourseRepository courseRepository) {
        this.lessonRepository = lessonRepository;
        this.courseRepository = courseRepository;
    }

    public void addLesson(Long courseId, String title, String content, String pdfUrl, String videoUrl) {
        Lesson lesson = new Lesson();
        lesson.setTitle(title);
        lesson.setContent(content);
        lesson.setPdfPath(pdfUrl);
        lesson.setVideoUrl(videoUrl); // ✅ Fixed: setVideoUrl instead of setVideoUrl

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid course ID"));
        lesson.setCourse(course);

        lessonRepository.save(lesson);
    }
}