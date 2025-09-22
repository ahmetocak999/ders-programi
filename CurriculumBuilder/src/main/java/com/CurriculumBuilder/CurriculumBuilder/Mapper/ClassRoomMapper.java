package com.CurriculumBuilder.CurriculumBuilder.Mapper;

import com.CurriculumBuilder.CurriculumBuilder.DTO.ClassRoomDTO;
import com.CurriculumBuilder.CurriculumBuilder.Entity.ClassRoom;
import com.CurriculumBuilder.CurriculumBuilder.Entity.Teacher;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.stream.Collectors;

@Component
public class ClassRoomMapper {

    public ClassRoomDTO toDTO(ClassRoom classRoom) {
        if (classRoom == null) return null;

        ClassRoomDTO dto = new ClassRoomDTO();
        dto.setId(classRoom.getId());
        dto.setName(classRoom.getName());
        dto.setDailyTotalHours(classRoom.getDailyTotalHours());
        dto.setBreaks(classRoom.getBreaks());

        if (classRoom.getTeachers() != null) {
            dto.setTeacherIds(
                    classRoom.getTeachers().stream()
                            .map(Teacher::getId)
                            .collect(Collectors.toSet())
            );
        }

        return dto;
    }

    public static ClassRoom toEntity(ClassRoomDTO dto) {
        if (dto == null) return null;

        ClassRoom classRoom = new ClassRoom();
        classRoom.setId(dto.getId());
        classRoom.setName(dto.getName());
        classRoom.setDailyTotalHours(dto.getDailyTotalHours());
        classRoom.setBreaks(dto.getBreaks());

        // ID’lerden entity seti oluşturamıyoruz repo olmadan
        classRoom.setTeachers(new HashSet<>());

        return classRoom;
    }
}
