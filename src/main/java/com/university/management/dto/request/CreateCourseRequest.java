package com.university.management.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateCourseRequest {
    
    @NotBlank(message = "Course code is required")
    private String courseCode;
    
    @NotBlank(message = "Course name is required")
    private String courseName;
    
    private String description;
    
    @Min(value = 1, message = "Credits must be at least 1")
    @Max(value = 6, message = "Credits cannot exceed 6")
    @NotNull(message = "Credits are required")
    private Integer credits;
    
    @Min(value = 1, message = "Capacity must be at least 1")
    @NotNull(message = "Capacity is required")
    private Integer capacity;
    
    @NotBlank(message = "Semester is required")
    private String semester;
    
    @NotNull(message = "Academic year is required")
    private Integer academicYear;
    
    @NotNull(message = "Professor ID is required")
    private Long professorId;
    
    @NotNull(message = "Department ID is required")
    private Long departmentId;
}

