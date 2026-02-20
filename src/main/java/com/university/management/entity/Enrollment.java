package com.university.management.entity;

import com.university.management.enums.EnrollmentStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "enrollments", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"student_id", "course_id"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Enrollment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "Student is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;
    
    @NotNull(message = "Course is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;
    
    @Column(name = "enrollment_date")
    private LocalDate enrollmentDate;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EnrollmentStatus status = EnrollmentStatus.ENROLLED;
    
    @Min(value = 0, message = "Grade must be at least 0")
    @Max(value = 4, message = "Grade cannot exceed 4.0")
    @Column(name = "midterm_grade")
    private Double midtermGrade;
    
    @Min(value = 0, message = "Grade must be at least 0")
    @Max(value = 4, message = "Grade cannot exceed 4.0")
    @Column(name = "final_grade")
    private Double finalGrade;
    
    @Min(value = 0, message = "Attendance must be at least 0")
    @Max(value = 100, message = "Attendance cannot exceed 100")
    @Column(name = "attendance_percentage")
    private Double attendancePercentage = 0.0;
}

