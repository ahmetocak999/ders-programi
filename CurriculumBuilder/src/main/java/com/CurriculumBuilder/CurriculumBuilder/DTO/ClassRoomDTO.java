package com.CurriculumBuilder.CurriculumBuilder.DTO;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;
import java.util.List;
import java.util.Set;

@Getter
@Setter
public class ClassRoomDTO {

    private Long id;
    private String name;
    private int dailyTotalHours;
    private List<LocalTime> breaks;

    private Set<Long> teacherIds;
}
