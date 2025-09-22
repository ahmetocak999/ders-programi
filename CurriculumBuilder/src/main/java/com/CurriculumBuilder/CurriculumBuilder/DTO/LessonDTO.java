package com.CurriculumBuilder.CurriculumBuilder.DTO;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class LessonDTO {
    private Long id;
    private String name;
    private int weeklyHours;
    private int maxConsecutiveHours;
    private List<Long> teacherIds;
    private List<Long> classIds;
}

