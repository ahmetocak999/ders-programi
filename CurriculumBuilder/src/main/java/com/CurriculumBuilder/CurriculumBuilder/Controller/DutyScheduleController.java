package com.CurriculumBuilder.CurriculumBuilder.Controller;

import com.CurriculumBuilder.CurriculumBuilder.DTO.DutyScheduleDTO;
import com.CurriculumBuilder.CurriculumBuilder.Mapper.DutyScheduleMapper;
import com.CurriculumBuilder.CurriculumBuilder.Service.DutyScheduleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/duty-schedules")
public class DutyScheduleController {

    private final DutyScheduleService service;

    public DutyScheduleController(DutyScheduleService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<DutyScheduleDTO>> getAll() {
        List<DutyScheduleDTO> list = service.getAllDTOs();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DutyScheduleDTO> getById(@PathVariable Long id) {
        DutyScheduleDTO dto = service.getByIdDTO(id);
        if (dto == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(dto);
    }

    @PostMapping
    public ResponseEntity<DutyScheduleDTO> create(@RequestBody DutyScheduleDTO dto) {
        DutyScheduleDTO saved = service.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
