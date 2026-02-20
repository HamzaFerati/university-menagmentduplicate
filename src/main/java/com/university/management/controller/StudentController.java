package com.university.management.controller;

import com.university.management.dto.request.CreateStudentRequest;
import com.university.management.dto.request.UpdateStudentRequest;
import com.university.management.dto.response.StudentResponse;
import com.university.management.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Student management operations
 * Handles HTTP requests for student CRUD operations
 */
@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {
    
    private final StudentService studentService;
    
    @PostMapping
    public ResponseEntity<StudentResponse> createStudent(@Valid @RequestBody CreateStudentRequest request) {
        return new ResponseEntity<>(studentService.createStudent(request), HttpStatus.CREATED);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<StudentResponse> getStudentById(@PathVariable Long id) {
        return ResponseEntity.ok(studentService.getStudentById(id));
    }
    
    @GetMapping
    public ResponseEntity<List<StudentResponse>> getAllStudents(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String major,
            @RequestParam(required = false) Double minGpa,
            @RequestParam(required = false) Double maxGpa,
            @RequestParam(required = false) String studentId) {
        
        if (studentId != null) {
            return ResponseEntity.ok(List.of(studentService.getStudentByStudentId(studentId)));
        }
        if (name != null) {
            return ResponseEntity.ok(studentService.searchStudentsByName(name));
        }
        if (departmentId != null) {
            return ResponseEntity.ok(studentService.getStudentsByDepartment(departmentId));
        }
        if (major != null) {
            return ResponseEntity.ok(studentService.getStudentsByMajor(major));
        }
        if (minGpa != null && maxGpa != null) {
            return ResponseEntity.ok(studentService.getStudentsByGpaRange(minGpa, maxGpa));
        }
        
        return ResponseEntity.ok(studentService.getAllStudents());
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<StudentResponse> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStudentRequest request) {
        return ResponseEntity.ok(studentService.updateStudent(id, request));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/deans-list")
    public ResponseEntity<List<StudentResponse>> getDeansList() {
        return ResponseEntity.ok(studentService.getDeansList());
    }
    
    @GetMapping("/academic-probation")
    public ResponseEntity<List<StudentResponse>> getAcademicProbation() {
        return ResponseEntity.ok(studentService.getAcademicProbation());
    }
}

