package com.CurriculumBuilder.CurriculumBuilder.Mapper;

import com.CurriculumBuilder.CurriculumBuilder.DTO.AvailabilityDTO;
import com.CurriculumBuilder.CurriculumBuilder.Entity.Availability;
import com.CurriculumBuilder.CurriculumBuilder.Entity.Teacher;
import org.springframework.stereotype.Component;

@Component
public class AvailabilityMapper {

    public static AvailabilityDTO toDTO(Availability entity) {
        AvailabilityDTO dto = new AvailabilityDTO();
        dto.setId(entity.getId());
        dto.setTeacherId(entity.getTeacher() != null ? entity.getTeacher().getId() : null);
        dto.setDayOfWeek(entity.getDay());
        dto.setStartTime(entity.getStartTime());
        dto.setEndTime(entity.getEndTime());
        return dto;
    }

    public static Availability toEntity(AvailabilityDTO dto, Teacher teacher) {
        Availability entity = new Availability();
        entity.setId(dto.getId());
        entity.setTeacher(teacher);
        entity.setDay(dto.getDayOfWeek());
        entity.setStartTime(dto.getStartTime());
        entity.setEndTime(dto.getEndTime());
        return entity;
    }
}

