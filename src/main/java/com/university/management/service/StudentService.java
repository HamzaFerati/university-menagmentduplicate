package com.university.management.service;

import com.university.management.dto.request.CreateStudentRequest;
import com.university.management.dto.request.UpdateStudentRequest;
import com.university.management.dto.response.StudentResponse;
import com.university.management.entity.Department;
import com.university.management.entity.Student;
import com.university.management.exception.DepartmentNotFoundException;
import com.university.management.exception.StudentNotFoundException;
import com.university.management.entity.Enrollment;
import com.university.management.enums.EnrollmentStatus;
import com.university.management.repository.DepartmentRepository;
import com.university.management.repository.EnrollmentRepository;
import com.university.management.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentService {
    
    // Repository dependencies for data access
    private final StudentRepository studentRepository;
    private final DepartmentRepository departmentRepository;
    private final EnrollmentRepository enrollmentRepository;
    
    @Transactional
    public StudentResponse createStudent(CreateStudentRequest request) {
        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new DepartmentNotFoundException("Department not found with id: " + request.getDepartmentId()));
        
        if (studentRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Student with email already exists: " + request.getEmail());
        }
        
        if (studentRepository.existsByStudentId(request.getStudentId())) {
            throw new RuntimeException("Student with student ID already exists: " + request.getStudentId());
        }
        
        Student student = new Student();
        student.setFirstName(request.getFirstName());
        student.setLastName(request.getLastName());
        student.setEmail(request.getEmail());
        student.setStudentId(request.getStudentId());
        student.setEnrollmentDate(request.getEnrollmentDate() != null ? request.getEnrollmentDate() : LocalDate.now());
        student.setMajor(request.getMajor());
        student.setGpa(0.0);
        student.setDepartment(department);
        
        Student saved = studentRepository.save(student);
        return mapToResponse(saved);
    }
    
    public StudentResponse getStudentById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with id: " + id));
        return mapToResponse(student);
    }
    
    public List<StudentResponse> getAllStudents() {
        return studentRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public StudentResponse updateStudent(Long id, UpdateStudentRequest request) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with id: " + id));
        
        if (request.getFirstName() != null) {
            student.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            student.setLastName(request.getLastName());
        }
        if (request.getEmail() != null) {
            if (studentRepository.existsByEmail(request.getEmail()) && !student.getEmail().equals(request.getEmail())) {
                throw new RuntimeException("Email already exists: " + request.getEmail());
            }
            student.setEmail(request.getEmail());
        }
        if (request.getMajor() != null) {
            student.setMajor(request.getMajor());
        }
        if (request.getDepartmentId() != null) {
            Department department = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new DepartmentNotFoundException("Department not found with id: " + request.getDepartmentId()));
            student.setDepartment(department);
        }
        
        Student updated = studentRepository.save(student);
        return mapToResponse(updated);
    }
    
    @Transactional
    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new StudentNotFoundException("Student not found with id: " + id);
        }
        studentRepository.deleteById(id);
    }
    
    public List<StudentResponse> searchStudentsByName(String name) {
        return studentRepository.findByNameContaining(name).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public List<StudentResponse> getStudentsByDepartment(Long departmentId) {
        return studentRepository.findByDepartmentId(departmentId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public List<StudentResponse> getStudentsByMajor(String major) {
        return studentRepository.findByMajor(major).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public List<StudentResponse> getStudentsByGpaRange(Double minGpa, Double maxGpa) {
        return studentRepository.findByGpaRange(minGpa, maxGpa).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public StudentResponse getStudentByStudentId(String studentId) {
        Student student = studentRepository.findByStudentId(studentId)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with student ID: " + studentId));
        return mapToResponse(student);
    }
    
    public List<StudentResponse> getDeansList() {
        return studentRepository.findDeansList().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public List<StudentResponse> getAcademicProbation() {
        return studentRepository.findAcademicProbation().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    private StudentResponse mapToResponse(Student student) {
        return StudentResponse.builder()
                .id(student.getId())
                .firstName(student.getFirstName())
                .lastName(student.getLastName())
                .email(student.getEmail())
                .studentId(student.getStudentId())
                .enrollmentDate(student.getEnrollmentDate())
                .major(student.getMajor())
                .gpa(student.getGpa())
                .departmentId(student.getDepartment().getId())
                .departmentName(student.getDepartment().getName())
                .build();
    }
    
    public Student getStudentEntity(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with id: " + id));
    }
    
    @Transactional
    public void recalculateGpa(Long studentId) {
        Student student = getStudentEntity(studentId);
        List<Enrollment> completedEnrollments = enrollmentRepository
                .findCompletedEnrollmentsByStudentId(studentId);
        
        if (completedEnrollments.isEmpty()) {
            student.setGpa(0.0);
            studentRepository.save(student);
            return;
        }
        
        double totalPoints = 0.0;
        int totalCredits = 0;
        
        for (Enrollment enrollment : completedEnrollments) {
            if (enrollment.getFinalGrade() != null && enrollment.getStatus() == EnrollmentStatus.COMPLETED) {
                int credits = enrollment.getCourse().getCredits();
                totalPoints += enrollment.getFinalGrade() * credits;
                totalCredits += credits;
            }
        }
        
        double gpa = totalCredits > 0 ? totalPoints / totalCredits : 0.0;
        student.setGpa(Math.round(gpa * 100.0) / 100.0); // Round to 2 decimal places
        studentRepository.save(student);
    }
}

