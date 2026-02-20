package com.university.management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TranscriptResponse {
    private Long studentId;
    private String studentName;
    private String studentEmail;
    private String major;
    private Double cumulativeGpa;
    private List<EnrollmentResponse> completedCourses;
    private Integer totalCredits;
}

