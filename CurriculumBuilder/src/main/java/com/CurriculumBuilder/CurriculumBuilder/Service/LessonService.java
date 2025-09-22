package com.CurriculumBuilder.CurriculumBuilder.Service;

import com.CurriculumBuilder.CurriculumBuilder.DTO.LessonDTO;
import com.CurriculumBuilder.CurriculumBuilder.Entity.Lesson;
import com.CurriculumBuilder.CurriculumBuilder.Mapper.LessonMapper;
import com.CurriculumBuilder.CurriculumBuilder.Repo.ClassRoomRepo;
import com.CurriculumBuilder.CurriculumBuilder.Repo.LessonRepo;
import com.CurriculumBuilder.CurriculumBuilder.Repo.TeacherRepo;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


@Service
public class LessonService {

    private final LessonRepo lessonRepo;
    private final TeacherRepo teacherRepo;
    private final ClassRoomRepo classRoomRepo;

    public LessonService(LessonRepo lessonRepo, TeacherRepo teacherRepo, ClassRoomRepo classRoomRepo) {
        this.lessonRepo = lessonRepo;
        this.teacherRepo = teacherRepo;
        this.classRoomRepo = classRoomRepo;
    }

    public List<LessonDTO> getAllLessons() {
        return lessonRepo.findAll()
                .stream()
                .map(LessonMapper::toDTO)
                .collect(Collectors.toList());
    }

    public LessonDTO createLesson(LessonDTO dto) {
        Lesson lesson = LessonMapper.toEntity(dto);

        if(dto.getTeacherIds() != null){
            lesson.setTeachers(teacherRepo.findAllById(dto.getTeacherIds()));
        }
        if(dto.getClassIds() != null){
            lesson.setClasses(classRoomRepo.findAllById(dto.getClassIds()));
        }
        Lesson saved = lessonRepo.save(lesson);
        return LessonMapper.toDTO(saved);

    }

    public LessonDTO updateLesson(Long id, LessonDTO dto) {
        Lesson lesson = lessonRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Lesson not found"));

        lesson.setName(dto.getName());
        lesson.setWeeklyHours(dto.getWeeklyHours());
        lesson.setMaxConsecutiveHours(dto.getMaxConsecutiveHours());

        if(dto.getTeacherIds() != null){
            lesson.setTeachers(teacherRepo.findAllById(dto.getTeacherIds()));
        }
        if(dto.getClassIds() != null){
            lesson.setClasses(classRoomRepo.findAllById(dto.getClassIds()));
        }
        Lesson updated = lessonRepo.save(lesson);
        return LessonMapper.toDTO(updated);
    }

    public void deleteLesson(Long id) {
        lessonRepo.deleteById(id);
    }
}
