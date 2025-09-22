package com.CurriculumBuilder.CurriculumBuilder.DTO;

import com.CurriculumBuilder.CurriculumBuilder.Entity.DayOfWeek;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;

@Getter
@Setter
public class DutyScheduleDTO {
    private Long id;
    private Long teacherId;
    private DayOfWeek dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private String area;

}
