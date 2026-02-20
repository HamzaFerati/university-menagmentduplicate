package com.university.management.service;

import com.university.management.dto.request.EnrollmentRequest;
import com.university.management.entity.Course;
import com.university.management.entity.Department;
import com.university.management.entity.Enrollment;
import com.university.management.entity.Professor;
import com.university.management.entity.Student;
import com.university.management.enums.EnrollmentStatus;
import com.university.management.exception.CourseFullException;
import com.university.management.exception.DuplicateEnrollmentException;
import com.university.management.repository.EnrollmentRepository;
import com.university.management.repository.CourseRepository;  // ← ADD THIS IMPORT
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private CourseRepository courseRepository;  // ← ADD THIS

    @Mock
    private StudentService studentService;

    @Mock
    private CourseService courseService;

    @InjectMocks
    private EnrollmentService enrollmentService;

    private Student testStudent;
    private Course testCourse;
    private Enrollment testEnrollment;
    private EnrollmentRequest enrollmentRequest;

    @BeforeEach
    void setUp() {
        Department department = new Department();
        department.setId(1L);
        department.setName("Computer Science");

        testStudent = new Student();
        testStudent.setId(1L);
        testStudent.setFirstName("John");
        testStudent.setLastName("Doe");
        testStudent.setEmail("john.doe@university.edu");
        testStudent.setStudentId("STU001");
        testStudent.setDepartment(department);

        Professor professor = new Professor();
        professor.setId(1L);
        professor.setFirstName("Dr. Jane");
        professor.setLastName("Smith");

        testCourse = new Course();
        testCourse.setId(1L);
        testCourse.setCourseCode("CS101");
        testCourse.setCourseName("Introduction to Computer Science");
        testCourse.setCredits(3);
        testCourse.setCapacity(30);
        testCourse.setCurrentEnrollment(15);
        testCourse.setProfessor(professor);
        testCourse.setDepartment(department);

        testEnrollment = new Enrollment();
        testEnrollment.setId(1L);
        testEnrollment.setStudent(testStudent);
        testEnrollment.setCourse(testCourse);
        testEnrollment.setEnrollmentDate(LocalDate.now());
        testEnrollment.setStatus(EnrollmentStatus.ENROLLED);

        enrollmentRequest = new EnrollmentRequest();
        enrollmentRequest.setStudentId(1L);
        enrollmentRequest.setCourseId(1L);
    }

    @Test
    void testEnrollStudent_Success() {
        when(studentService.getStudentEntity(1L)).thenReturn(testStudent);
        when(courseService.getCourseEntity(1L)).thenReturn(testCourse);
        when(enrollmentRepository.existsByStudentIdAndCourseId(1L, 1L)).thenReturn(false);
        when(enrollmentRepository.save(any(Enrollment.class))).thenReturn(testEnrollment);
        when(courseRepository.save(any(Course.class))).thenReturn(testCourse);  // ← ADD THIS

        var result = enrollmentService.enrollStudent(enrollmentRequest);

        assertNotNull(result);
        assertEquals(EnrollmentStatus.ENROLLED, result.getStatus());
        verify(enrollmentRepository, times(1)).save(any(Enrollment.class));
        verify(courseRepository, times(1)).save(any(Course.class));  // ← ADD THIS
    }

    @Test
    void testEnrollStudent_CourseFull() {
        testCourse.setCurrentEnrollment(30); // Course is full
        when(studentService.getStudentEntity(1L)).thenReturn(testStudent);
        when(courseService.getCourseEntity(1L)).thenReturn(testCourse);
        when(enrollmentRepository.existsByStudentIdAndCourseId(1L, 1L)).thenReturn(false);

        assertThrows(CourseFullException.class, () -> {
            enrollmentService.enrollStudent(enrollmentRequest);
        });

        verify(enrollmentRepository, never()).save(any(Enrollment.class));
        verify(courseRepository, never()).save(any(Course.class));  // ← ADD THIS
    }

    @Test
    void testEnrollStudent_DuplicateEnrollment() {
        testEnrollment.setStatus(EnrollmentStatus.ENROLLED);
        when(studentService.getStudentEntity(1L)).thenReturn(testStudent);
        when(courseService.getCourseEntity(1L)).thenReturn(testCourse);
        when(enrollmentRepository.existsByStudentIdAndCourseId(1L, 1L)).thenReturn(true);
        when(enrollmentRepository.findByStudentIdAndCourseId(1L, 1L)).thenReturn(Optional.of(testEnrollment));

        assertThrows(DuplicateEnrollmentException.class, () -> {
            enrollmentService.enrollStudent(enrollmentRequest);
        });

        verify(enrollmentRepository, never()).save(any(Enrollment.class));
        verify(courseRepository, never()).save(any(Course.class));  // ← ADD THIS
    }
}