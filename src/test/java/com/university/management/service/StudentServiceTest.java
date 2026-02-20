package com.university.management.service;

import com.university.management.dto.request.CreateStudentRequest;
import com.university.management.entity.Department;
import com.university.management.entity.Student;
import com.university.management.exception.DepartmentNotFoundException;
import com.university.management.exception.StudentNotFoundException;
import com.university.management.repository.DepartmentRepository;
import com.university.management.repository.EnrollmentRepository;
import com.university.management.repository.StudentRepository;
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
class StudentServiceTest {
    
    @Mock
    private StudentRepository studentRepository;
    
    @Mock
    private DepartmentRepository departmentRepository;
    
    @Mock
    private EnrollmentRepository enrollmentRepository;
    
    @InjectMocks
    private StudentService studentService;
    
    private Department testDepartment;
    private Student testStudent;
    private CreateStudentRequest createRequest;
    
    @BeforeEach
    void setUp() {
        testDepartment = new Department();
        testDepartment.setId(1L);
        testDepartment.setName("Computer Science");
        testDepartment.setCode("CS");
        
        testStudent = new Student();
        testStudent.setId(1L);
        testStudent.setFirstName("John");
        testStudent.setLastName("Doe");
        testStudent.setEmail("john.doe@university.edu");
        testStudent.setStudentId("STU001");
        testStudent.setEnrollmentDate(LocalDate.now());
        testStudent.setMajor("Computer Science");
        testStudent.setGpa(3.5);
        testStudent.setDepartment(testDepartment);
        
        createRequest = new CreateStudentRequest();
        createRequest.setFirstName("John");
        createRequest.setLastName("Doe");
        createRequest.setEmail("john.doe@university.edu");
        createRequest.setStudentId("STU001");
        createRequest.setMajor("Computer Science");
        createRequest.setDepartmentId(1L);
    }
    
    @Test
    void testCreateStudent_Success() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(testDepartment));
        when(studentRepository.existsByEmail(anyString())).thenReturn(false);
        when(studentRepository.existsByStudentId(anyString())).thenReturn(false);
        when(studentRepository.save(any(Student.class))).thenReturn(testStudent);
        
        var result = studentService.createStudent(createRequest);
        
        assertNotNull(result);
        assertEquals("John", result.getFirstName());
        assertEquals("Doe", result.getLastName());
        assertEquals("STU001", result.getStudentId());
        verify(studentRepository, times(1)).save(any(Student.class));
    }
    
    @Test
    void testCreateStudent_DepartmentNotFound() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.empty());
        
        assertThrows(DepartmentNotFoundException.class, () -> {
            studentService.createStudent(createRequest);
        });
        
        verify(studentRepository, never()).save(any(Student.class));
    }
    
    @Test
    void testGetStudentById_Success() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(testStudent));
        
        var result = studentService.getStudentById(1L);
        
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("John", result.getFirstName());
    }
    
    @Test
    void testGetStudentById_NotFound() {
        when(studentRepository.findById(1L)).thenReturn(Optional.empty());
        
        assertThrows(StudentNotFoundException.class, () -> {
            studentService.getStudentById(1L);
        });
    }
    
    @Test
    void testDeleteStudent_Success() {
        when(studentRepository.existsById(1L)).thenReturn(true);
        doNothing().when(studentRepository).deleteById(1L);
        
        assertDoesNotThrow(() -> {
            studentService.deleteStudent(1L);
        });
        
        verify(studentRepository, times(1)).deleteById(1L);
    }
    
    @Test
    void testDeleteStudent_NotFound() {
        when(studentRepository.existsById(1L)).thenReturn(false);
        
        assertThrows(StudentNotFoundException.class, () -> {
            studentService.deleteStudent(1L);
        });
        
        verify(studentRepository, never()).deleteById(anyLong());
    }
}

