package com.CurriculumBuilder.CurriculumBuilder.Controller;

import com.CurriculumBuilder.CurriculumBuilder.DTO.ScheduleDTO;
import com.CurriculumBuilder.CurriculumBuilder.Entity.ClassRoom;
import com.CurriculumBuilder.CurriculumBuilder.Entity.Lesson;
import com.CurriculumBuilder.CurriculumBuilder.Entity.Teacher;
import com.CurriculumBuilder.CurriculumBuilder.Repo.ClassRoomRepo;
import com.CurriculumBuilder.CurriculumBuilder.Repo.LessonRepo;
import com.CurriculumBuilder.CurriculumBuilder.Repo.TeacherRepo;
import com.CurriculumBuilder.CurriculumBuilder.Service.ScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/schedules")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService scheduleService;
    private final TeacherRepo teacherRepo;
    private final ClassRoomRepo classRoomRepo;
    private final LessonRepo lessonRepo;

    @GetMapping("/getAllSchedules")
    public ResponseEntity<List<ScheduleDTO>> getAllSchedules() {
        return ResponseEntity.ok(scheduleService.getAllSchedules());
    }

    @PostMapping("/addManual")
    public ResponseEntity<ScheduleDTO> createManual(@RequestBody ScheduleDTO dto) {
        ScheduleDTO savedSchedule = scheduleService.createManualSchedule(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedSchedule);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSchedule(@PathVariable Long id) {
        scheduleService.deleteSchedule(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/generate")
    public ResponseEntity<List<ScheduleDTO>> generateSchedule(
            @RequestParam(defaultValue = "false") boolean saveToDb) {

        List<Teacher> teachers = teacherRepo.findAll();
        List<ClassRoom> classRooms = classRoomRepo.findAll();
        List<Lesson> lessons = lessonRepo.findAll();

        List<ScheduleDTO> schedules = scheduleService.generateSchedule(teachers, classRooms, lessons, saveToDb);
        return ResponseEntity.ok(schedules);
    }


}
