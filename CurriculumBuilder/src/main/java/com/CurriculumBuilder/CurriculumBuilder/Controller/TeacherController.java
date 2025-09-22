package com.CurriculumBuilder.CurriculumBuilder.Controller;

import com.CurriculumBuilder.CurriculumBuilder.DTO.TeacherDTO;
import com.CurriculumBuilder.CurriculumBuilder.Service.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/teacher")
public class TeacherController {
    @Autowired
    private TeacherService teacherService;

    @GetMapping("/getAllTeachers")
    public ResponseEntity<List<TeacherDTO>> getAllTeachers(){
        return ResponseEntity.ok(teacherService.getAllTeachers());
    }

    @PostMapping("/addTeacher")
    public ResponseEntity<TeacherDTO> addTeacher(@RequestBody TeacherDTO dto){
        TeacherDTO savedDto = teacherService.createTeacher(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedDto);

    }
    @PutMapping("/{id}")
    public ResponseEntity<TeacherDTO> updateTeacher(@PathVariable Long id, @RequestBody TeacherDTO dto){
        return ResponseEntity.ok(teacherService.updateTeacher(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTeacher(@PathVariable Long id){
        teacherService.deleteTeacher(id);
        return ResponseEntity.noContent().build();
    }

}
