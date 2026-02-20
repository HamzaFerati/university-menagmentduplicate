package com.university.management.controller;

import com.university.management.dto.request.CreateProfessorRequest;
import com.university.management.dto.response.ProfessorResponse;
import com.university.management.service.ProfessorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/professors")
@RequiredArgsConstructor
public class ProfessorController {
    
    private final ProfessorService professorService;
    
    @PostMapping
    public ResponseEntity<ProfessorResponse> createProfessor(@Valid @RequestBody CreateProfessorRequest request) {
        return new ResponseEntity<>(professorService.createProfessor(request), HttpStatus.CREATED);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ProfessorResponse> getProfessorById(@PathVariable Long id) {
        return ResponseEntity.ok(professorService.getProfessorById(id));
    }
    
    @GetMapping
    public ResponseEntity<List<ProfessorResponse>> getAllProfessors(
            @RequestParam(required = false) Long departmentId) {
        
        if (departmentId != null) {
            return ResponseEntity.ok(professorService.getProfessorsByDepartment(departmentId));
        }
        
        return ResponseEntity.ok(professorService.getAllProfessors());
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ProfessorResponse> updateProfessor(
            @PathVariable Long id,
            @Valid @RequestBody CreateProfessorRequest request) {
        return ResponseEntity.ok(professorService.updateProfessor(id, request));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProfessor(@PathVariable Long id) {
        professorService.deleteProfessor(id);
        return ResponseEntity.noContent().build();
    }
}

