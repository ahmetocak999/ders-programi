package com.CurriculumBuilder.CurriculumBuilder.Mapper;


import com.CurriculumBuilder.CurriculumBuilder.DTO.DutyScheduleDTO;
import com.CurriculumBuilder.CurriculumBuilder.Entity.DutySchedule;
import com.CurriculumBuilder.CurriculumBuilder.Entity.Teacher;
import org.springframework.stereotype.Component;

@Component
public class DutyScheduleMapper {

    public static DutyScheduleDTO toDTO(DutySchedule entity) {
        if (entity == null) return null;

        DutyScheduleDTO dto = new DutyScheduleDTO();
        dto.setId(entity.getId());
        dto.setTeacherId(entity.getTeacher() != null ? entity.getTeacher().getId() : null);
        dto.setDayOfWeek(entity.getDay());
        dto.setStartTime(entity.getStartTime());
        dto.setEndTime(entity.getEndTime());
        dto.setArea(entity.getArea());

        return dto;
    }

    public static DutySchedule toEntity(DutyScheduleDTO dto, Teacher teacher) {
        if (dto == null) return null;

        DutySchedule entity = new DutySchedule();
        entity.setId(dto.getId());

        entity.setTeacher(teacher); // doğrudan dışarıdan gelen Teacher objesini kullan

        entity.setDay(dto.getDayOfWeek());
        entity.setStartTime(dto.getStartTime());
        entity.setEndTime(dto.getEndTime());
        entity.setArea(dto.getArea());

        return entity;
    }

}

