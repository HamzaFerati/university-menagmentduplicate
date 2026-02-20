package com.university.management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseResponse {
    private Long id;
    private String courseCode;
    private String courseName;
    private String description;
    private Integer credits;
    private Integer capacity;
    private Integer currentEnrollment;
    private Integer availableSeats;
    private String semester;
    private Integer academicYear;
    private Long professorId;
    private String professorName;
    private Long departmentId;
    private String departmentName;
}

