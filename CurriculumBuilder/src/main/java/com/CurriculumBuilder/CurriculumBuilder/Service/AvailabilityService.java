package com.CurriculumBuilder.CurriculumBuilder.Service;

import com.CurriculumBuilder.CurriculumBuilder.DTO.AvailabilityDTO;
import com.CurriculumBuilder.CurriculumBuilder.Entity.Availability;
import com.CurriculumBuilder.CurriculumBuilder.Entity.Teacher;
import com.CurriculumBuilder.CurriculumBuilder.Mapper.AvailabilityMapper;
import com.CurriculumBuilder.CurriculumBuilder.Repo.AvailabilityRepo;
import com.CurriculumBuilder.CurriculumBuilder.Repo.TeacherRepo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AvailabilityService {

    private final AvailabilityRepo repo;
    private final TeacherRepo teacherRepo;

    public AvailabilityService(AvailabilityRepo repo, TeacherRepo teacherRepo) {
        this.repo = repo;
        this.teacherRepo = teacherRepo;
    }

    public List<AvailabilityDTO> getAll() {
        return repo.findAll().stream()
                .map(AvailabilityMapper::toDTO)
                .toList();
    }

    public AvailabilityDTO getById(Long id) {
        return repo.findById(id)
                .map(AvailabilityMapper::toDTO)
                .orElse(null);
    }

    public List<AvailabilityDTO> getByTeacher(Long teacherId) {
        return repo.findByTeacherId(teacherId).stream()
                .map(AvailabilityMapper::toDTO)
                .toList();
    }

    public AvailabilityDTO create(AvailabilityDTO dto) {
        Teacher teacher = teacherRepo.findById(dto.getTeacherId())
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
        Availability entity = AvailabilityMapper.toEntity(dto, teacher);
        return AvailabilityMapper.toDTO(repo.save(entity));
    }

    public AvailabilityDTO update(Long id, AvailabilityDTO dto) {
        Availability existing = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Availability not found"));
        Teacher teacher = teacherRepo.findById(dto.getTeacherId())
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
        existing.setTeacher(teacher);
        existing.setDay(dto.getDayOfWeek());
        existing.setStartTime(dto.getStartTime());
        existing.setEndTime(dto.getEndTime());
        return AvailabilityMapper.toDTO(repo.save(existing));
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }
}

