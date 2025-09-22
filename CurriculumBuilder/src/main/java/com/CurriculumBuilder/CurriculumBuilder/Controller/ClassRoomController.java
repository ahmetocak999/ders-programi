package com.CurriculumBuilder.CurriculumBuilder.Controller;

import com.CurriculumBuilder.CurriculumBuilder.DTO.ClassRoomDTO;
import com.CurriculumBuilder.CurriculumBuilder.Service.ClassRoomService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/classRoom")
public class ClassRoomController {
    private final ClassRoomService classRoomService;

    public ClassRoomController(ClassRoomService classRoomService) {
        this.classRoomService = classRoomService;
    }

    @GetMapping("/getAllClasses")
    public ResponseEntity<List<ClassRoomDTO>> getAllClasses(){
        return ResponseEntity.ok(classRoomService.getAllClasses());
    }

    @PostMapping
    public ResponseEntity<ClassRoomDTO> createClassRoom(@RequestBody ClassRoomDTO dto) {
        ClassRoomDTO savedDto = classRoomService.createClassRoom(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedDto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClassRoomDTO> updateClasses(@PathVariable Long id, @RequestBody ClassRoomDTO classRoomDTO){
        return ResponseEntity.ok(classRoomService.updateClassRoom(id,classRoomDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClasses(@PathVariable Long id){
        classRoomService.deleteClassRoom(id);
        return ResponseEntity.noContent().build();
    }
}
