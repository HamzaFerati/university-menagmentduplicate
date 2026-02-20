package com.university.management.service;

import com.university.management.dto.request.CreateProfessorRequest;
import com.university.management.dto.response.ProfessorResponse;
import com.university.management.entity.Department;
import com.university.management.entity.Professor;
import com.university.management.exception.DepartmentNotFoundException;
import com.university.management.exception.ProfessorNotFoundException;
import com.university.management.repository.DepartmentRepository;
import com.university.management.repository.ProfessorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProfessorService {
    
    private final ProfessorRepository professorRepository;
    private final DepartmentRepository departmentRepository;
    
    @Transactional
    public ProfessorResponse createProfessor(CreateProfessorRequest request) {
        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new DepartmentNotFoundException("Department not found with id: " + request.getDepartmentId()));
        
        if (professorRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Professor with email already exists: " + request.getEmail());
        }
        
        Professor professor = new Professor();
        professor.setFirstName(request.getFirstName());
        professor.setLastName(request.getLastName());
        professor.setEmail(request.getEmail());
        professor.setTitle(request.getTitle());
        professor.setSpecialization(request.getSpecialization());
        professor.setHireDate(request.getHireDate());
        professor.setOfficeRoom(request.getOfficeRoom());
        professor.setDepartment(department);
        
        Professor saved = professorRepository.save(professor);
        return mapToResponse(saved);
    }
    
    public ProfessorResponse getProfessorById(Long id) {
        Professor professor = professorRepository.findById(id)
                .orElseThrow(() -> new ProfessorNotFoundException("Professor not found with id: " + id));
        return mapToResponse(professor);
    }
    
    public List<ProfessorResponse> getAllProfessors() {
        return professorRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public ProfessorResponse updateProfessor(Long id, CreateProfessorRequest request) {
        Professor professor = professorRepository.findById(id)
                .orElseThrow(() -> new ProfessorNotFoundException("Professor not found with id: " + id));
        
        if (request.getFirstName() != null) {
            professor.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            professor.setLastName(request.getLastName());
        }
        if (request.getEmail() != null) {
            if (professorRepository.existsByEmail(request.getEmail()) && !professor.getEmail().equals(request.getEmail())) {
                throw new RuntimeException("Email already exists: " + request.getEmail());
            }
            professor.setEmail(request.getEmail());
        }
        if (request.getTitle() != null) {
            professor.setTitle(request.getTitle());
        }
        if (request.getSpecialization() != null) {
            professor.setSpecialization(request.getSpecialization());
        }
        if (request.getOfficeRoom() != null) {
            professor.setOfficeRoom(request.getOfficeRoom());
        }
        if (request.getDepartmentId() != null) {
            Department department = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new DepartmentNotFoundException("Department not found with id: " + request.getDepartmentId()));
            professor.setDepartment(department);
        }
        
        Professor updated = professorRepository.save(professor);
        return mapToResponse(updated);
    }
    
    @Transactional
    public void deleteProfessor(Long id) {
        if (!professorRepository.existsById(id)) {
            throw new ProfessorNotFoundException("Professor not found with id: " + id);
        }
        professorRepository.deleteById(id);
    }
    
    public List<ProfessorResponse> getProfessorsByDepartment(Long departmentId) {
        return professorRepository.findByDepartmentId(departmentId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    private ProfessorResponse mapToResponse(Professor professor) {
        return ProfessorResponse.builder()
                .id(professor.getId())
                .firstName(professor.getFirstName())
                .lastName(professor.getLastName())
                .email(professor.getEmail())
                .title(professor.getTitle())
                .specialization(professor.getSpecialization())
                .hireDate(professor.getHireDate())
                .officeRoom(professor.getOfficeRoom())
                .departmentId(professor.getDepartment().getId())
                .departmentName(professor.getDepartment().getName())
                .build();
    }
}

