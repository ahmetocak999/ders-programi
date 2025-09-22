package com.CurriculumBuilder.CurriculumBuilder.Controller;

import com.CurriculumBuilder.CurriculumBuilder.DTO.AvailabilityDTO;
import com.CurriculumBuilder.CurriculumBuilder.Service.AvailabilityService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/availability")
public class AvailabilityController {

    private final AvailabilityService service;

    public AvailabilityController(AvailabilityService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<AvailabilityDTO>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AvailabilityDTO> getById(@PathVariable Long id) {
        AvailabilityDTO dto = service.getById(id);
        return dto != null ? ResponseEntity.ok(dto) : ResponseEntity.notFound().build();
    }

    @GetMapping("/teacher/{teacherId}")
    public ResponseEntity<List<AvailabilityDTO>> getByTeacher(@PathVariable Long teacherId) {
        return ResponseEntity.ok(service.getByTeacher(teacherId));
    }

    @PostMapping
    public ResponseEntity<AvailabilityDTO> create(@RequestBody AvailabilityDTO dto) {
        return ResponseEntity.ok(service.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AvailabilityDTO> update(@PathVariable Long id, @RequestBody AvailabilityDTO dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
