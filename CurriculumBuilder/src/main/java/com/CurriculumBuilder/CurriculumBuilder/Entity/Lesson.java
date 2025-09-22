package com.CurriculumBuilder.CurriculumBuilder.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Lesson {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private int weeklyHours;
    private int maxConsecutiveHours;

    @ManyToMany(mappedBy = "lessons")
    private List<Teacher> teachers;

    @ManyToMany
    private List<ClassRoom> classes;
}
