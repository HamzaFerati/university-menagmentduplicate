package com.university.management.repository;

import com.university.management.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Course entity
 * Provides data access methods for course operations
 */
@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    Optional<Course> findByCourseCode(String courseCode);
    List<Course> findByDepartmentId(Long departmentId);
    List<Course> findByProfessorId(Long professorId);
    List<Course> findBySemesterAndAcademicYear(String semester, Integer academicYear);
    
    @Query("SELECT c FROM Course c WHERE c.courseCode LIKE %:search% OR c.courseName LIKE %:search%")
    List<Course> findByCourseCodeOrNameContaining(@Param("search") String search);
    
    @Query("SELECT c FROM Course c WHERE c.currentEnrollment < c.capacity")
    List<Course> findCoursesWithAvailableSeats();
    
    @Query("SELECT c FROM Course c WHERE c.professor.id = :professorId AND c.semester = :semester AND c.academicYear = :academicYear")
    List<Course> findByProfessorAndSemester(@Param("professorId") Long professorId, 
                                             @Param("semester") String semester, 
                                             @Param("academicYear") Integer academicYear);
    
    boolean existsByCourseCode(String courseCode);
}

