package com.CurriculumBuilder.CurriculumBuilder.Mapper;

import com.CurriculumBuilder.CurriculumBuilder.DTO.ScheduleDTO;
import com.CurriculumBuilder.CurriculumBuilder.Entity.ClassRoom;
import com.CurriculumBuilder.CurriculumBuilder.Entity.Lesson;
import com.CurriculumBuilder.CurriculumBuilder.Entity.Schedule;
import com.CurriculumBuilder.CurriculumBuilder.Entity.Teacher;

import org.springframework.stereotype.Component;


@Component
public class ScheduleMapper {

    public static Schedule toEntity(ScheduleDTO dto) {
        if (dto == null) return null;

        Schedule schedule = new Schedule();
        schedule.setId(dto.getId());
        schedule.setDay(dto.getDay());

        schedule.setDuration(dto.getDuration());
        schedule.setStartTime(dto.getStartTime());
        schedule.setEndTime(dto.getEndTime());



        if (dto.getTeacherId() != null) {
            Teacher teacher = new Teacher();
            teacher.setId(dto.getTeacherId());
            schedule.setTeacher(teacher);
        }

        if (dto.getLessonId() != null) {
            Lesson lesson = new Lesson();
            lesson.setId(dto.getLessonId());
            schedule.setLesson(lesson);
        }

        if (dto.getClassRoomId() != null) {
            ClassRoom classRoom = new ClassRoom();
            classRoom.setId(dto.getClassRoomId());
            schedule.setClassRoom(classRoom);
        }

        return schedule;
    }


    public ScheduleDTO toDTO(Schedule schedule) {
        ScheduleDTO dto = new ScheduleDTO();

        dto.setId(schedule.getId());
        dto.setTeacherId(schedule.getTeacher().getId());
        dto.setLessonId(schedule.getLesson().getId());
        dto.setClassRoomId(schedule.getClassRoom().getId());
        dto.setDay(schedule.getDay());

        dto.setDuration(schedule.getDuration());
        dto.setStartTime(schedule.getStartTime());
        dto.setEndTime(schedule.getEndTime());


        return dto;
    }


}
