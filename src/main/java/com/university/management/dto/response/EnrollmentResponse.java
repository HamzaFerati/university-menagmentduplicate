package com.university.management.dto.response;

import com.university.management.enums.EnrollmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnrollmentResponse {
    private Long id;
    private Long studentId;
    private String studentName;
    private String studentEmail;
    private Long courseId;
    private String courseCode;
    private String courseName;
    private LocalDate enrollmentDate;
    private EnrollmentStatus status;
    private Double midtermGrade;
    private Double finalGrade;
    private Double attendancePercentage;
}

