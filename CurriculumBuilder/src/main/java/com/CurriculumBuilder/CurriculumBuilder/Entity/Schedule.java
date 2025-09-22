package com.CurriculumBuilder.CurriculumBuilder.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Schedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private ClassRoom classRoom;

    @ManyToOne
    private Lesson lesson;

    @ManyToOne
    private Teacher teacher;

    @Enumerated(EnumType.STRING)
    private DayOfWeek day;


    private int duration;

    private LocalTime startTime;
    private LocalTime endTime;
}
