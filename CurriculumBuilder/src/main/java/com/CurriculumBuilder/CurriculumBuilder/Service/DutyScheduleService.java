package com.CurriculumBuilder.CurriculumBuilder.Service;

import com.CurriculumBuilder.CurriculumBuilder.DTO.DutyScheduleDTO;
import com.CurriculumBuilder.CurriculumBuilder.Entity.DayOfWeek;
import com.CurriculumBuilder.CurriculumBuilder.Entity.DutySchedule;
import com.CurriculumBuilder.CurriculumBuilder.Entity.Teacher;
import com.CurriculumBuilder.CurriculumBuilder.Mapper.DutyScheduleMapper;
import com.CurriculumBuilder.CurriculumBuilder.Repo.DutyScheduleRepo;
import com.CurriculumBuilder.CurriculumBuilder.Repo.TeacherRepo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DutyScheduleService {

    private final DutyScheduleRepo repository;
    private final TeacherRepo teacherRepo;

    public DutyScheduleService(DutyScheduleRepo repository, TeacherRepo teacherRepo) {
        this.repository = repository;
        this.teacherRepo = teacherRepo;
    }

    public List<DutyScheduleDTO> getAllDTOs() {
        return repository.findAll().stream()
                .map(DutyScheduleMapper::toDTO)
                .toList();
    }

    public DutyScheduleDTO getByIdDTO(Long id) {
        return repository.findById(id)
                .map(DutyScheduleMapper::toDTO)
                .orElse(null);
    }

    public DutyScheduleDTO create(DutyScheduleDTO dto) {
        Teacher teacher = teacherRepo.findById(dto.getTeacherId())
                .orElseThrow(() -> new RuntimeException("Teacher not found"));

        DutySchedule entity = DutyScheduleMapper.toEntity(dto, teacher);
        return DutyScheduleMapper.toDTO(repository.save(entity));
    }


    public void delete(Long id) {
        repository.deleteById(id);
    }

    public List<DutyScheduleDTO> getByTeacher(Long teacherId) {
        return repository.findByTeacherId(teacherId).stream()
                .map(DutyScheduleMapper::toDTO)
                .toList();
    }

    public List<DutyScheduleDTO> getByDay(DayOfWeek day) {
        return repository.findByDay(day).stream()
                .map(DutyScheduleMapper::toDTO)
                .toList();
    }
}
