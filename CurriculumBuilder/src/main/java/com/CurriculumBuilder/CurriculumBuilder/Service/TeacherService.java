package com.CurriculumBuilder.CurriculumBuilder.Service;

import com.CurriculumBuilder.CurriculumBuilder.DTO.TeacherDTO;
import com.CurriculumBuilder.CurriculumBuilder.Entity.ClassRoom;
import com.CurriculumBuilder.CurriculumBuilder.Entity.Lesson;
import com.CurriculumBuilder.CurriculumBuilder.Entity.Teacher;
import com.CurriculumBuilder.CurriculumBuilder.Mapper.AvailabilityMapper;
import com.CurriculumBuilder.CurriculumBuilder.Mapper.DutyScheduleMapper;
import com.CurriculumBuilder.CurriculumBuilder.Mapper.TeacherMapper;
import com.CurriculumBuilder.CurriculumBuilder.Repo.ClassRoomRepo;
import com.CurriculumBuilder.CurriculumBuilder.Repo.LessonRepo;
import com.CurriculumBuilder.CurriculumBuilder.Repo.TeacherRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class TeacherService {

    private final TeacherRepo teacherRepo;
    private final LessonRepo lessonRepo;
    private final ClassRoomRepo classRoomRepo;
    private final TeacherMapper teacherMapper;

    public TeacherService(TeacherRepo teacherRepo, LessonRepo lessonRepo,
                          ClassRoomRepo classRoomRepo, TeacherMapper teacherMapper) {
        this.teacherRepo = teacherRepo;
        this.lessonRepo = lessonRepo;
        this.classRoomRepo = classRoomRepo;
        this.teacherMapper = teacherMapper;
    }

    public List<TeacherDTO> getAllTeachers() {
        return teacherRepo.findAll().stream()
                .map(teacherMapper::toDTO)
                .collect(Collectors.toList());
    }

    public TeacherDTO createTeacher(TeacherDTO dto) {
        // Mapper sadece temel alanları dolduruyor
        Teacher teacher = TeacherMapper.toEntity(dto);

        // Lessons set et ve join tablosunu doldur
        if (dto.getLessonIds() != null) {
            Set<Lesson> lessons = lessonRepo.findAllById(dto.getLessonIds()).stream().collect(Collectors.toSet());
            teacher.setLessons(lessons);
        }

        // Classes set et ve join tablosunu doldur
        if (dto.getClassIds() != null) {
            Set<ClassRoom> classes = classRoomRepo.findAllById(dto.getClassIds()).stream().collect(Collectors.toSet());
            teacher.setClasses(classes);
        }

        Teacher saved = teacherRepo.save(teacher); // artık join tablolar dolacak
        return teacherMapper.toDTO(saved);
    }



    public TeacherDTO updateTeacher(Long id, TeacherDTO dto) {
        Teacher existing = teacherRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        // Temel alanları güncelle
        existing.setFirstName(dto.getFirstName());
        existing.setLastName(dto.getLastName());
        existing.setSubject(dto.getSubject());
        existing.setDailyMaxHours(dto.getDailyMaxHours());
        existing.setWeeklyMaxHours(dto.getWeeklyMaxHours());

        // Lessons merge
        Set<Lesson> newLessons = dto.getLessonIds() == null ? Collections.emptySet() :
                dto.getLessonIds().stream()
                        .map(lid -> lessonRepo.findById(lid)
                                .orElseThrow(() -> new RuntimeException("Lesson not found: " + lid)))
                        .collect(Collectors.toSet());
        existing.getLessons().clear();
        existing.getLessons().addAll(newLessons);

        // Classes merge
        Set<ClassRoom> newClasses = dto.getClassIds() == null ? Collections.emptySet() :
                dto.getClassIds().stream()
                        .map(cid -> classRoomRepo.findById(cid)
                                .orElseThrow(() -> new RuntimeException("ClassRoom not found: " + cid)))
                        .collect(Collectors.toSet());
        existing.getClasses().clear();
        existing.getClasses().addAll(newClasses);

        // DutySchedules merge
        if (dto.getDutySchedules() != null) {
            existing.getDutySchedules().clear();
            existing.getDutySchedules().addAll(
                    dto.getDutySchedules().stream()
                            .map(dsDto -> DutyScheduleMapper.toEntity(dsDto, existing))
                            .collect(Collectors.toSet())
            );
        }

        // Availabilities merge
        if (dto.getAvailabilities() != null) {
            existing.getAvailabilities().clear();
            existing.getAvailabilities().addAll(
                    dto.getAvailabilities().stream()
                            .map(avDto -> AvailabilityMapper.toEntity(avDto, existing))
                            .collect(Collectors.toSet())
            );
        }

        // Kaydet ve DTO’ya çevir
        Teacher saved = teacherRepo.save(existing);
        return teacherMapper.toDTO(saved);
    }

    public void deleteTeacher(Long id) {
        teacherRepo.deleteById(id);
    }
}

