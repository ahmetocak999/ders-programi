package com.CurriculumBuilder.CurriculumBuilder.DTO;

import com.CurriculumBuilder.CurriculumBuilder.Entity.DayOfWeek;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;

@Getter
@Setter
public class ScheduleDTO {
    private Long id;
    private Long teacherId;
    private Long lessonId;
    private Long classRoomId;
    private DayOfWeek day;

    private int duration;

    private LocalTime startTime;
    private LocalTime endTime;

}
