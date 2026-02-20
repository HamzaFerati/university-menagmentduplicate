package com.university.management.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GradeSubmissionRequest {
    
    @NotNull(message = "Enrollment ID is required")
    private Long enrollmentId;
    
    @Min(value = 0, message = "Grade must be at least 0")
    @Max(value = 4, message = "Grade cannot exceed 4.0")
    private Double midtermGrade;
    
    @Min(value = 0, message = "Grade must be at least 0")
    @Max(value = 4, message = "Grade cannot exceed 4.0")
    private Double finalGrade;
    
    @Min(value = 0, message = "Attendance must be at least 0")
    @Max(value = 100, message = "Attendance cannot exceed 100")
    private Double attendancePercentage;
}

