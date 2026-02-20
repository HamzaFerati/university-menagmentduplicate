package com.university.management.controller;

import com.university.management.dto.request.EnrollmentRequest;
import com.university.management.dto.request.GradeSubmissionRequest;
import com.university.management.dto.response.EnrollmentResponse;
import com.university.management.enums.EnrollmentStatus;
import com.university.management.service.EnrollmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Enrollment management
 * Handles student enrollment, drop, withdraw, and grade submission
 */
@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {
    
    private final EnrollmentService enrollmentService;
    
    @PostMapping
    public ResponseEntity<EnrollmentResponse> enrollStudent(@Valid @RequestBody EnrollmentRequest request) {
        return new ResponseEntity<>(enrollmentService.enrollStudent(request), HttpStatus.CREATED);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<EnrollmentResponse> getEnrollmentById(@PathVariable Long id) {
        return ResponseEntity.ok(enrollmentService.getEnrollmentById(id));
    }
    
    @GetMapping
    public ResponseEntity<List<EnrollmentResponse>> getEnrollments(
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) EnrollmentStatus status,
            @RequestParam(required = false) Boolean current,
            @RequestParam(required = false) Boolean completed,
            @RequestParam(required = false) Boolean roster) {
        
        if (roster != null && roster && courseId != null) {
            return ResponseEntity.ok(enrollmentService.getCourseRoster(courseId));
        }
        if (current != null && current && studentId != null) {
            return ResponseEntity.ok(enrollmentService.getCurrentEnrollments(studentId));
        }
        if (completed != null && completed && studentId != null) {
            return ResponseEntity.ok(enrollmentService.getCompletedEnrollments(studentId));
        }
        if (studentId != null) {
            return ResponseEntity.ok(enrollmentService.getStudentEnrollments(studentId));
        }
        if (courseId != null) {
            return ResponseEntity.ok(enrollmentService.getCourseRoster(courseId));
        }
        if (status != null) {
            return ResponseEntity.ok(enrollmentService.getEnrollmentsByStatus(status));
        }
        
        return ResponseEntity.ok(List.of());
    }
    
    @PostMapping("/{id}/drop")
    public ResponseEntity<EnrollmentResponse> dropEnrollment(@PathVariable Long id) {
        return ResponseEntity.ok(enrollmentService.dropEnrollment(id));
    }
    
    @PostMapping("/{id}/withdraw")
    public ResponseEntity<EnrollmentResponse> withdrawEnrollment(@PathVariable Long id) {
        return ResponseEntity.ok(enrollmentService.withdrawEnrollment(id));
    }
    
    @PostMapping("/grades")
    public ResponseEntity<EnrollmentResponse> submitGrades(@Valid @RequestBody GradeSubmissionRequest request) {
        return ResponseEntity.ok(enrollmentService.submitGrades(request));
    }
}

