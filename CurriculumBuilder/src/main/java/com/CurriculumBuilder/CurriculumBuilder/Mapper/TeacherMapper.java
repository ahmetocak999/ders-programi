package com.CurriculumBuilder.CurriculumBuilder.Mapper;

import com.CurriculumBuilder.CurriculumBuilder.DTO.TeacherDTO;
import com.CurriculumBuilder.CurriculumBuilder.Entity.*;


import org.springframework.stereotype.Component;


import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class TeacherMapper {

    public TeacherDTO toDTO(Teacher teacher) {
        if (teacher == null) return null;

        TeacherDTO dto = new TeacherDTO();
        dto.setId(teacher.getId());
        dto.setFirstName(teacher.getFirstName());
        dto.setLastName(teacher.getLastName());
        dto.setSubject(teacher.getSubject());
        dto.setDailyMaxHours(teacher.getDailyMaxHours());
        dto.setWeeklyMaxHours(teacher.getWeeklyMaxHours());

        if (teacher.getLessons() != null) {
            dto.setLessonIds(
                    teacher.getLessons().stream()
                            .map(Lesson::getId)
                            .collect(Collectors.toSet())
            );
        }

        if (teacher.getClasses() != null) {
            dto.setClassIds(
                    teacher.getClasses().stream()
                            .map(ClassRoom::getId)
                            .collect(Collectors.toSet())
            );
        }

        if (teacher.getDutySchedules() != null) {
            dto.setDutySchedules(
                    teacher.getDutySchedules().stream()
                            .map(DutyScheduleMapper::toDTO)
                            .collect(Collectors.toSet())
            );
        }

        if (teacher.getAvailabilities() != null) {
            dto.setAvailabilities(
                    teacher.getAvailabilities().stream()
                            .map(AvailabilityMapper::toDTO)
                            .collect(Collectors.toSet())
            );
        }

        return dto;
    }

    public static Teacher toEntity(TeacherDTO dto) {
        if (dto == null) return null;

        Teacher teacher = new Teacher();
        teacher.setId(dto.getId());
        teacher.setFirstName(dto.getFirstName());
        teacher.setLastName(dto.getLastName());
        teacher.setSubject(dto.getSubject());
        teacher.setDailyMaxHours(dto.getDailyMaxHours());
        teacher.setWeeklyMaxHours(dto.getWeeklyMaxHours());

        // ID listelerini boş entity setleri olarak oluşturuyoruz
        teacher.setLessons(new HashSet<>()); // repo olmadan dolduramayız
        teacher.setClasses(new HashSet<>());

        // DutySchedules ve Availabilities
        teacher.setDutySchedules(
                Optional.ofNullable(dto.getDutySchedules())
                        .orElse(Collections.emptySet())
                        .stream()
                        .map(dsDto -> DutyScheduleMapper.toEntity(dsDto, teacher))
                        .collect(Collectors.toSet())
        );

        teacher.setAvailabilities(
                Optional.ofNullable(dto.getAvailabilities())
                        .orElse(Collections.emptySet())
                        .stream()
                        .map(avDto -> AvailabilityMapper.toEntity(avDto, teacher))
                        .collect(Collectors.toSet())
        );

        return teacher;
    }
}








