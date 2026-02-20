package com.university.management.service;

import com.university.management.dto.request.CreateDepartmentRequest;
import com.university.management.dto.response.DepartmentResponse;
import com.university.management.dto.response.DepartmentStatisticsResponse;
import com.university.management.entity.Department;
import com.university.management.exception.DepartmentNotFoundException;
import com.university.management.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DepartmentService {
    
    private final DepartmentRepository departmentRepository;
    private final StudentService studentService;
    
    @Transactional
    public DepartmentResponse createDepartment(CreateDepartmentRequest request) {
        if (departmentRepository.existsByName(request.getName())) {
            throw new RuntimeException("Department with name already exists: " + request.getName());
        }
        
        if (departmentRepository.existsByCode(request.getCode())) {
            throw new RuntimeException("Department with code already exists: " + request.getCode());
        }
        
        Department department = new Department();
        department.setName(request.getName());
        department.setCode(request.getCode());
        department.setBuilding(request.getBuilding());
        department.setOfficeRoom(request.getOfficeRoom());
        department.setHeadProfessorName(request.getHeadProfessorName());
        department.setPhoneNumber(request.getPhoneNumber());
        
        Department saved = departmentRepository.save(department);
        return mapToResponse(saved);
    }
    
    public DepartmentResponse getDepartmentById(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new DepartmentNotFoundException("Department not found with id: " + id));
        return mapToResponse(department);
    }
    
    public List<DepartmentResponse> getAllDepartments() {
        return departmentRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public DepartmentResponse updateDepartment(Long id, CreateDepartmentRequest request) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new DepartmentNotFoundException("Department not found with id: " + id));
        
        if (request.getName() != null) {
            department.setName(request.getName());
        }
        if (request.getCode() != null) {
            department.setCode(request.getCode());
        }
        if (request.getBuilding() != null) {
            department.setBuilding(request.getBuilding());
        }
        if (request.getOfficeRoom() != null) {
            department.setOfficeRoom(request.getOfficeRoom());
        }
        if (request.getHeadProfessorName() != null) {
            department.setHeadProfessorName(request.getHeadProfessorName());
        }
        if (request.getPhoneNumber() != null) {
            department.setPhoneNumber(request.getPhoneNumber());
        }
        
        Department updated = departmentRepository.save(department);
        return mapToResponse(updated);
    }
    
    @Transactional
    public void deleteDepartment(Long id) {
        if (!departmentRepository.existsById(id)) {
            throw new DepartmentNotFoundException("Department not found with id: " + id);
        }
        departmentRepository.deleteById(id);
    }
    
    public DepartmentStatisticsResponse getDepartmentStatistics(Long departmentId) {
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new DepartmentNotFoundException("Department not found with id: " + departmentId));
        
        long totalStudents = department.getStudents().size();
        long totalProfessors = department.getProfessors().size();
        long totalCourses = department.getCourses().size();
        
        double averageGpa = department.getStudents().stream()
                .filter(s -> s.getGpa() != null && s.getGpa() > 0)
                .mapToDouble(s -> s.getGpa())
                .average()
                .orElse(0.0);
        
        long deansListCount = department.getStudents().stream()
                .filter(s -> s.getGpa() != null && s.getGpa() > 3.5)
                .count();
        
        return DepartmentStatisticsResponse.builder()
                .departmentId(department.getId())
                .departmentName(department.getName())
                .totalStudents(totalStudents)
                .totalProfessors(totalProfessors)
                .totalCourses(totalCourses)
                .averageGpa(Math.round(averageGpa * 100.0) / 100.0)
                .deansListCount(deansListCount)
                .build();
    }
    
    private DepartmentResponse mapToResponse(Department department) {
        return DepartmentResponse.builder()
                .id(department.getId())
                .name(department.getName())
                .code(department.getCode())
                .building(department.getBuilding())
                .officeRoom(department.getOfficeRoom())
                .headProfessorName(department.getHeadProfessorName())
                .phoneNumber(department.getPhoneNumber())
                .build();
    }
}

