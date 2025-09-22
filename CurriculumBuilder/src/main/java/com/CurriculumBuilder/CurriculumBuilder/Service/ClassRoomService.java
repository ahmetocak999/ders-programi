package com.CurriculumBuilder.CurriculumBuilder.Service;

import com.CurriculumBuilder.CurriculumBuilder.DTO.ClassRoomDTO;
import com.CurriculumBuilder.CurriculumBuilder.Entity.ClassRoom;
import com.CurriculumBuilder.CurriculumBuilder.Mapper.ClassRoomMapper;
import com.CurriculumBuilder.CurriculumBuilder.Repo.ClassRoomRepo;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClassRoomService {
    private final ClassRoomRepo classRoomRepo;
    private final ClassRoomMapper classRoomMapper;

    public ClassRoomService(ClassRoomRepo classRoomRepo, ClassRoomMapper classRoomMapper) {
        this.classRoomRepo = classRoomRepo;
        this.classRoomMapper = classRoomMapper;
    }

    public List<ClassRoomDTO> getAllClasses() {
        return classRoomRepo.findAll()
                .stream()
                .map(classRoomMapper::toDTO)
                .collect(Collectors.toList());
    }

    public ClassRoomDTO createClassRoom(ClassRoomDTO classRoomDTO) {

        ClassRoom classRoom = ClassRoomMapper.toEntity(classRoomDTO);

        ClassRoom saved = classRoomRepo.save(classRoom);
        
        return classRoomMapper.toDTO(saved);

    }

    public ClassRoomDTO updateClassRoom(Long id, ClassRoomDTO classRoomDTO) {
        ClassRoom classRoom = classRoomRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("ClassRoom not found"));
        
        classRoom.setName(classRoomDTO.getName());
        classRoom.setBreaks(classRoomDTO.getBreaks());
        classRoom.setDailyTotalHours(classRoomDTO.getDailyTotalHours());
        
        ClassRoom updated = classRoomRepo.save(classRoom);
        return classRoomMapper.toDTO(updated);
                
    }

    public void deleteClassRoom(Long id) {
        classRoomRepo.deleteById(id);
    }
}
