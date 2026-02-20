package com.university.management.service;

import com.university.management.dto.request.CreateCourseRequest;
import com.university.management.entity.Course;
import com.university.management.entity.Department;
import com.university.management.entity.Professor;
import com.university.management.exception.CourseNotFoundException;
import com.university.management.exception.DepartmentNotFoundException;
import com.university.management.exception.ProfessorNotFoundException;
import com.university.management.repository.CourseRepository;
import com.university.management.repository.DepartmentRepository;
import com.university.management.repository.ProfessorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {
    
    @Mock
    private CourseRepository courseRepository;
    
    @Mock
    private DepartmentRepository departmentRepository;
    
    @Mock
    private ProfessorRepository professorRepository;
    
    @InjectMocks
    private CourseService courseService;
    
    private Department testDepartment;
    private Professor testProfessor;
    private Course testCourse;
    private CreateCourseRequest createRequest;
    
    @BeforeEach
    void setUp() {
        testDepartment = new Department();
        testDepartment.setId(1L);
        testDepartment.setName("Computer Science");
        
        testProfessor = new Professor();
        testProfessor.setId(1L);
        testProfessor.setFirstName("Dr. Jane");
        testProfessor.setLastName("Smith");
        testProfessor.setDepartment(testDepartment);
        
        testCourse = new Course();
        testCourse.setId(1L);
        testCourse.setCourseCode("CS101");
        testCourse.setCourseName("Introduction to Computer Science");
        testCourse.setCredits(3);
        testCourse.setCapacity(30);
        testCourse.setCurrentEnrollment(0);
        testCourse.setSemester("FALL");
        testCourse.setAcademicYear(2024);
        testCourse.setProfessor(testProfessor);
        testCourse.setDepartment(testDepartment);
        
        createRequest = new CreateCourseRequest();
        createRequest.setCourseCode("CS101");
        createRequest.setCourseName("Introduction to Computer Science");
        createRequest.setCredits(3);
        createRequest.setCapacity(30);
        createRequest.setSemester("FALL");
        createRequest.setAcademicYear(2024);
        createRequest.setProfessorId(1L);
        createRequest.setDepartmentId(1L);
    }
    
    @Test
    void testCreateCourse_Success() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(testDepartment));
        when(professorRepository.findById(1L)).thenReturn(Optional.of(testProfessor));
        when(courseRepository.existsByCourseCode(anyString())).thenReturn(false);
        when(courseRepository.save(any(Course.class))).thenReturn(testCourse);
        
        var result = courseService.createCourse(createRequest);
        
        assertNotNull(result);
        assertEquals("CS101", result.getCourseCode());
        assertEquals("Introduction to Computer Science", result.getCourseName());
        assertEquals(30, result.getCapacity());
        verify(courseRepository, times(1)).save(any(Course.class));
    }
    
    @Test
    void testCreateCourse_DepartmentNotFound() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.empty());
        
        assertThrows(DepartmentNotFoundException.class, () -> {
            courseService.createCourse(createRequest);
        });
        
        verify(courseRepository, never()).save(any(Course.class));
    }
    
    @Test
    void testCreateCourse_ProfessorNotFound() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(testDepartment));
        when(professorRepository.findById(1L)).thenReturn(Optional.empty());
        
        assertThrows(ProfessorNotFoundException.class, () -> {
            courseService.createCourse(createRequest);
        });
        
        verify(courseRepository, never()).save(any(Course.class));
    }
    
    @Test
    void testGetCourseById_Success() {
        when(courseRepository.findById(1L)).thenReturn(Optional.of(testCourse));
        
        var result = courseService.getCourseById(1L);
        
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("CS101", result.getCourseCode());
    }
    
    @Test
    void testGetCourseById_NotFound() {
        when(courseRepository.findById(1L)).thenReturn(Optional.empty());
        
        assertThrows(CourseNotFoundException.class, () -> {
            courseService.getCourseById(1L);
        });
    }
    
    @Test
    void testDeleteCourse_Success() {
        when(courseRepository.existsById(1L)).thenReturn(true);
        doNothing().when(courseRepository).deleteById(1L);
        
        assertDoesNotThrow(() -> {
            courseService.deleteCourse(1L);
        });
        
        verify(courseRepository, times(1)).deleteById(1L);
    }
}

