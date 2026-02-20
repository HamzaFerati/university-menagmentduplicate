package com.university.management.service;

import com.university.management.dto.response.EnrollmentResponse;
import com.university.management.dto.response.TranscriptResponse;
import com.university.management.entity.Student;
import com.university.management.enums.EnrollmentStatus;
import com.university.management.exception.StudentNotFoundException;
import com.university.management.repository.EnrollmentRepository;
import com.university.management.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for generating student academic transcripts
 * Calculates cumulative GPA and lists completed courses
 */
@Service
@RequiredArgsConstructor
public class TranscriptService {
    
    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    
    public TranscriptResponse getStudentTranscript(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with id: " + studentId));
        
        List<EnrollmentResponse> completedCourses = enrollmentRepository
                .findCompletedEnrollmentsByStudentId(studentId)
                .stream()
                .map(enrollment -> EnrollmentResponse.builder()
                        .id(enrollment.getId())
                        .studentId(enrollment.getStudent().getId())
                        .studentName(enrollment.getStudent().getFirstName() + " " + enrollment.getStudent().getLastName())
                        .studentEmail(enrollment.getStudent().getEmail())
                        .courseId(enrollment.getCourse().getId())
                        .courseCode(enrollment.getCourse().getCourseCode())
                        .courseName(enrollment.getCourse().getCourseName())
                        .enrollmentDate(enrollment.getEnrollmentDate())
                        .status(enrollment.getStatus())
                        .midtermGrade(enrollment.getMidtermGrade())
                        .finalGrade(enrollment.getFinalGrade())
                        .attendancePercentage(enrollment.getAttendancePercentage())
                        .build())
                .collect(Collectors.toList());
        
        int totalCredits = completedCourses.stream()
                .mapToInt(course -> {
                    // Get credits from enrollment's course
                    return enrollmentRepository.findById(course.getId())
                            .map(e -> e.getCourse().getCredits())
                            .orElse(0);
                })
                .sum();
        
        return TranscriptResponse.builder()
                .studentId(student.getId())
                .studentName(student.getFirstName() + " " + student.getLastName())
                .studentEmail(student.getEmail())
                .major(student.getMajor())
                .cumulativeGpa(student.getGpa())
                .completedCourses(completedCourses)
                .totalCredits(totalCredits)
                .build();
    }
}

