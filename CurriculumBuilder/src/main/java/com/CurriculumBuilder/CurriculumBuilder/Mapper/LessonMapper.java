package com.CurriculumBuilder.CurriculumBuilder.Mapper;

import com.CurriculumBuilder.CurriculumBuilder.DTO.LessonDTO;
import com.CurriculumBuilder.CurriculumBuilder.Entity.ClassRoom;
import com.CurriculumBuilder.CurriculumBuilder.Entity.Lesson;
import com.CurriculumBuilder.CurriculumBuilder.Entity.Teacher;
import com.CurriculumBuilder.CurriculumBuilder.Repo.TeacherRepo;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
public class LessonMapper {

    public static LessonDTO toDTO(Lesson lesson){
        if(lesson == null){
            return null;
        }
        LessonDTO lessonDTO = new LessonDTO();
        lessonDTO.setId(lesson.getId());
        lessonDTO.setName(lesson.getName());
        lessonDTO.setWeeklyHours(lesson.getWeeklyHours());
        lessonDTO.setMaxConsecutiveHours(lesson.getMaxConsecutiveHours());
        lessonDTO.setTeacherIds(lesson.getTeachers().stream().map(Teacher::getId).toList());
        lessonDTO.setClassIds(lesson.getClasses() != null
                ? lesson.getClasses().stream().map(ClassRoom::getId).toList()
                : new ArrayList<>());
        return lessonDTO;
    }


    public static Lesson toEntity(LessonDTO dto) {
        if (dto == null) {
            return null;
        }
        Lesson lesson = new Lesson();
        lesson.setId(dto.getId());
        lesson.setName(dto.getName());
        lesson.setWeeklyHours(dto.getWeeklyHours());
        lesson.setMaxConsecutiveHours(dto.getMaxConsecutiveHours());
        return lesson;
    }
}
