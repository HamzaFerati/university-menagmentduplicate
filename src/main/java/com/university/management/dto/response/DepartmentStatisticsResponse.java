package com.university.management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentStatisticsResponse {
    private Long departmentId;
    private String departmentName;
    private Long totalStudents;
    private Long totalProfessors;
    private Long totalCourses;
    private Double averageGpa;
    private Long deansListCount;
}

