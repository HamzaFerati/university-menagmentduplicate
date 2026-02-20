package com.university.management.service;

import com.university.management.dto.request.CreateCourseRequest;
import com.university.management.dto.response.CourseResponse;
import com.university.management.entity.Course;
import com.university.management.entity.Department;
import com.university.management.entity.Professor;
import com.university.management.exception.CourseNotFoundException;
import com.university.management.exception.DepartmentNotFoundException;
import com.university.management.exception.ProfessorNotFoundException;
import com.university.management.repository.CourseRepository;
import com.university.management.repository.DepartmentRepository;
import com.university.management.repository.ProfessorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseService {
    
    // Repository dependencies for course data management
    private final CourseRepository courseRepository;
    private final DepartmentRepository departmentRepository;
    private final ProfessorRepository professorRepository;
    
    @Transactional
    public CourseResponse createCourse(CreateCourseRequest request) {
        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new DepartmentNotFoundException("Department not found with id: " + request.getDepartmentId()));
        
        Professor professor = professorRepository.findById(request.getProfessorId())
                .orElseThrow(() -> new ProfessorNotFoundException("Professor not found with id: " + request.getProfessorId()));
        
        if (courseRepository.existsByCourseCode(request.getCourseCode())) {
            throw new RuntimeException("Course with code already exists: " + request.getCourseCode());
        }
        
        Course course = new Course();
        course.setCourseCode(request.getCourseCode());
        course.setCourseName(request.getCourseName());
        course.setDescription(request.getDescription());
        course.setCredits(request.getCredits());
        course.setCapacity(request.getCapacity());
        course.setCurrentEnrollment(0);
        course.setSemester(request.getSemester());
        course.setAcademicYear(request.getAcademicYear());
        course.setProfessor(professor);
        course.setDepartment(department);
        
        Course saved = courseRepository.save(course);
        return mapToResponse(saved);
    }
    
    public CourseResponse getCourseById(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException("Course not found with id: " + id));
        return mapToResponse(course);
    }
    
    public List<CourseResponse> getAllCourses() {
        return courseRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public CourseResponse updateCourse(Long id, CreateCourseRequest request) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException("Course not found with id: " + id));
        
        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new DepartmentNotFoundException("Department not found with id: " + request.getDepartmentId()));
        
        Professor professor = professorRepository.findById(request.getProfessorId())
                .orElseThrow(() -> new ProfessorNotFoundException("Professor not found with id: " + request.getProfessorId()));
        
        course.setCourseName(request.getCourseName());
        course.setDescription(request.getDescription());
        course.setCredits(request.getCredits());
        course.setCapacity(request.getCapacity());
        course.setSemester(request.getSemester());
        course.setAcademicYear(request.getAcademicYear());
        course.setProfessor(professor);
        course.setDepartment(department);
        
        Course updated = courseRepository.save(course);
        return mapToResponse(updated);
    }
    
    @Transactional
    public void deleteCourse(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new CourseNotFoundException("Course not found with id: " + id);
        }
        courseRepository.deleteById(id);
    }
    
    public List<CourseResponse> searchCourses(String search) {
        return courseRepository.findByCourseCodeOrNameContaining(search).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public List<CourseResponse> getCoursesByDepartment(Long departmentId) {
        return courseRepository.findByDepartmentId(departmentId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public List<CourseResponse> getCoursesByProfessor(Long professorId) {
        return courseRepository.findByProfessorId(professorId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public List<CourseResponse> getCoursesBySemester(String semester, Integer academicYear) {
        return courseRepository.findBySemesterAndAcademicYear(semester, academicYear).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public List<CourseResponse> getCoursesWithAvailableSeats() {
        return courseRepository.findCoursesWithAvailableSeats().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    public CourseResponse getCourseByCode(String courseCode) {
        Course course = courseRepository.findByCourseCode(courseCode)
                .orElseThrow(() -> new CourseNotFoundException("Course not found with code: " + courseCode));
        return mapToResponse(course);
    }
    
    private CourseResponse mapToResponse(Course course) {
        return CourseResponse.builder()
                .id(course.getId())
                .courseCode(course.getCourseCode())
                .courseName(course.getCourseName())
                .description(course.getDescription())
                .credits(course.getCredits())
                .capacity(course.getCapacity())
                .currentEnrollment(course.getCurrentEnrollment())
                .availableSeats(course.getCapacity() - course.getCurrentEnrollment())
                .semester(course.getSemester())
                .academicYear(course.getAcademicYear())
                .professorId(course.getProfessor().getId())
                .professorName(course.getProfessor().getFirstName() + " " + course.getProfessor().getLastName())
                .departmentId(course.getDepartment().getId())
                .departmentName(course.getDepartment().getName())
                .build();
    }
    
    public Course getCourseEntity(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException("Course not found with id: " + id));
    }
}

