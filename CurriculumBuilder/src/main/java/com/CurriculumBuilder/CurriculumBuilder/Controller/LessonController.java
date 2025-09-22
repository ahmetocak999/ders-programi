package com.CurriculumBuilder.CurriculumBuilder.Controller;

import com.CurriculumBuilder.CurriculumBuilder.DTO.LessonDTO;
import com.CurriculumBuilder.CurriculumBuilder.Service.LessonService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/lesson")
public class LessonController {
    private final LessonService lessonService;

    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    @GetMapping("/getAllLessons")
    public ResponseEntity<List<LessonDTO>> getAllLessons(){
        return ResponseEntity.ok(lessonService.getAllLessons());
    }

    @PostMapping
    public ResponseEntity<LessonDTO> addLesson(@RequestBody LessonDTO dto){
        LessonDTO savedDto = lessonService.createLesson(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedDto);

    }

    @PutMapping("/{id}")
    public ResponseEntity<LessonDTO> updateLesson(@PathVariable Long id, @RequestBody LessonDTO dto){
        return ResponseEntity.ok(lessonService.updateLesson(id,dto));
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void> deleteLesson(@PathVariable Long id){
        lessonService.deleteLesson(id);
        return ResponseEntity.noContent().build();
    }

}
