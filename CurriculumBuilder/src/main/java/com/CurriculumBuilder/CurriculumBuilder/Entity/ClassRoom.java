package com.CurriculumBuilder.CurriculumBuilder.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class ClassRoom {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private int dailyTotalHours;

    @ElementCollection
    private List<LocalTime> breaks;

    @ManyToMany(mappedBy = "classes")
    private Set<Teacher> teachers = new HashSet<>();


}
