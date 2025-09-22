package com.CurriculumBuilder.CurriculumBuilder.DTO;

import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class TeacherDTO {

    private Long id;
    private String firstName;
    private String lastName;
    private String subject;

    private int dailyMaxHours;
    private int weeklyMaxHours;

    private Set<Long> lessonIds;
    private Set<Long> classIds;

    private Set<DutyScheduleDTO> dutySchedules;



    private Set<AvailabilityDTO> availabilities;
}
