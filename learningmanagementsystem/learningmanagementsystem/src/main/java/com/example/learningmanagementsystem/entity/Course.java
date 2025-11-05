package com.example.learningmanagementsystem.entity;

import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "courses")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(length = 2000) // 🟢 Allow long descriptions
    private String description;

    @Column(length = 5000) // 🟢 Long URL or Base64 string for PDF
    private String pdffile;

    @Column(length = 5000) // 🟢 Long YouTube or video URL
    private String videourl;

    @ManyToOne
    @JoinColumn(name = "instructor_id")
    private User instructor;

    private boolean approved = false;

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Lesson> lessons = new ArrayList<>();
}
