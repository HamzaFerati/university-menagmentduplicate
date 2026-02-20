package com.university.management.service;

import com.university.management.dto.request.EnrollmentRequest;
import com.university.management.dto.request.GradeSubmissionRequest;
import com.university.management.dto.response.EnrollmentResponse;
import com.university.management.entity.Course;
import com.university.management.entity.Enrollment;
import com.university.management.entity.Student;
import com.university.management.enums.EnrollmentStatus;
import com.university.management.exception.CourseFullException;
import com.university.management.exception.CourseNotFoundException;
import com.university.management.exception.DuplicateEnrollmentException;
import com.university.management.exception.EnrollmentNotFoundException;
import com.university.management.exception.StudentNotFoundException;
import com.university.management.repository.CourseRepository;
import com.university.management.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for managing student enrollments
 * Handles enrollment validation, capacity checks, and grade submission
 */
@Service
@RequiredArgsConstructor
public class EnrollmentService {
    
    private final EnrollmentRepository enrollmentRepository;
    private final StudentService studentService;
    private final CourseService courseService;
    private final CourseRepository courseRepository;
    
    @Transactional
    public EnrollmentResponse enrollStudent(EnrollmentRequest request) {
        Student student = studentService.getStudentEntity(request.getStudentId());
        Course course = courseService.getCourseEntity(request.getCourseId());
        
        // Check if already enrolled
        if (enrollmentRepository.existsByStudentIdAndCourseId(request.getStudentId(), request.getCourseId())) {
            Enrollment existing = enrollmentRepository.findByStudentIdAndCourseId(request.getStudentId(), request.getCourseId())
                    .orElseThrow();
            if (existing.getStatus() == EnrollmentStatus.ENROLLED || existing.getStatus() == EnrollmentStatus.COMPLETED) {
                throw new DuplicateEnrollmentException("Student is already enrolled or has completed this course");
            }
        }
        
        // Check course capacity
        if (course.getCurrentEnrollment() >= course.getCapacity()) {
            throw new CourseFullException("Course is full. No available seats.");
        }
        
        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setEnrollmentDate(LocalDate.now());
        enrollment.setStatus(EnrollmentStatus.ENROLLED);
        enrollment.setAttendancePercentage(0.0);
        
        Enrollment saved = enrollmentRepository.save(enrollment);
        
        // Update course enrollment count
        course.setCurrentEnrollment(course.getCurrentEnrollment() + 1);
        courseRepository.save(course);
        
        return mapToResponse(saved);
    }
    
    @Transactional
    public EnrollmentResponse dropEnrollment(Long enrollmentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new EnrollmentNotFoundException("Enrollment not found with id: " + enrollmentId));
        
        if (enrollment.getStatus() != EnrollmentStatus.ENROLLED) {
            throw new RuntimeException("Can only drop enrolled courses");
        }
        
        enrollment.setStatus(EnrollmentStatus.DROPPED);
        Enrollment updated = enrollmentRepository.save(enrollment);
        
        // Update course enrollment count
        Course course = enrollment.getCourse();
        course.setCurrentEnrollment(Math.max(0, course.getCurrentEnrollment() - 1));
        courseRepository.save(course);
        
        return mapToResponse(updated);
    }
    
    @Transactional
    public EnrollmentResponse withdrawEnrollment(Long enrollmentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new EnrollmentNotFoundException("Enrollment not found with id: " + enrollmentId));
        
        if (enrollment.getStatus() != EnrollmentStatus.ENROLLED) {
            throw new RuntimeException("Can only withdraw from enrolled courses");
        }
        
        enrollment.setStatus(EnrollmentStatus.WITHDRAWN);
        Enrollment updated = enrollmentRepository.save(enrollment);
        
        // Update course enrollment count
        Course course = enrollment.getCourse();
        course.setCurrentEnrollment(Math.max(0, course.getCurrentEnrollment() - 1));
        courseRepository.save(course);
        
        return mapToResponse(updated);
    }
    
    @Transactional
    public EnrollmentResponse submitGrades(GradeSubmissionRequest request) {
        Enrollment enrollment = enrollmentRepository.findById(request.getEnrollmentId())
                .orElseThrow(() -> new EnrollmentNotFoundException("Enrollment not found with id: " + request.getEnrollmentId()));
        
        if (request.getMidtermGrade() != null) {
            enrollment.setMidtermGrade(request.getMidtermGrade());
        }
        if (request.getFinalGrade() != null) {
            enrollment.setFinalGrade(request.getFinalGrade());
            enrollment.setStatus(EnrollmentStatus.COMPLETED);
        }
        if (request.getAttendancePercentage() != null) {
            enrollment.setAttendancePercentage(request.getAttendancePercentage());
        }
        
        Enrollment updated = enrollmentRepository.save(enrollment);
        
        // Recalculate student GPA
        studentService.recalculateGpa(enrollment.getStudent().getId());
        
        return mapToResponse(updated);
    }
    
    public List<EnrollmentResponse> getStudentEnrollments(Long studentId) {
        return enrollmentRepository.findByStudentId(studentId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public List<EnrollmentResponse> getCurrentEnrollments(Long studentId) {
        return enrollmentRepository.findCurrentEnrollmentsByStudentId(studentId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public List<EnrollmentResponse> getCompletedEnrollments(Long studentId) {
        return enrollmentRepository.findCompletedEnrollmentsByStudentId(studentId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public List<EnrollmentResponse> getCourseRoster(Long courseId) {
        return enrollmentRepository.findEnrolledStudentsByCourseId(courseId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public List<EnrollmentResponse> getEnrollmentsByStatus(EnrollmentStatus status) {
        return enrollmentRepository.findByStatus(status).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public EnrollmentResponse getEnrollmentById(Long id) {
        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new EnrollmentNotFoundException("Enrollment not found with id: " + id));
        return mapToResponse(enrollment);
    }
    
    private EnrollmentResponse mapToResponse(Enrollment enrollment) {
        return EnrollmentResponse.builder()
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
                .build();
    }
}

