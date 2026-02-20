package com.university.management.controller;

import com.university.management.dto.request.CreateCourseRequest;
import com.university.management.dto.response.CourseResponse;
import com.university.management.service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Course management operations
 * Handles HTTP requests for course CRUD operations
 */
@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {
    
    private final CourseService courseService;
    
    @PostMapping
    public ResponseEntity<CourseResponse> createCourse(@Valid @RequestBody CreateCourseRequest request) {
        return new ResponseEntity<>(courseService.createCourse(request), HttpStatus.CREATED);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<CourseResponse> getCourseById(@PathVariable Long id) {
        return ResponseEntity.ok(courseService.getCourseById(id));
    }
    
    @GetMapping
    public ResponseEntity<List<CourseResponse>> getAllCourses(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long professorId,
            @RequestParam(required = false) String semester,
            @RequestParam(required = false) Integer academicYear,
            @RequestParam(required = false) Boolean availableSeats,
            @RequestParam(required = false) String courseCode) {
        
        if (courseCode != null) {
            return ResponseEntity.ok(List.of(courseService.getCourseByCode(courseCode)));
        }
        if (search != null) {
            return ResponseEntity.ok(courseService.searchCourses(search));
        }
        if (departmentId != null) {
            return ResponseEntity.ok(courseService.getCoursesByDepartment(departmentId));
        }
        if (professorId != null) {
            return ResponseEntity.ok(courseService.getCoursesByProfessor(professorId));
        }
        if (semester != null && academicYear != null) {
            return ResponseEntity.ok(courseService.getCoursesBySemester(semester, academicYear));
        }
        if (availableSeats != null && availableSeats) {
            return ResponseEntity.ok(courseService.getCoursesWithAvailableSeats());
        }
        
        return ResponseEntity.ok(courseService.getAllCourses());
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<CourseResponse> updateCourse(
            @PathVariable Long id,
            @Valid @RequestBody CreateCourseRequest request) {
        return ResponseEntity.ok(courseService.updateCourse(id, request));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.noContent().build();
    }
}

