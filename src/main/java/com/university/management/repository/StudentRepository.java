package com.university.management.repository;

import com.university.management.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Student entity
 * Provides data access methods for student operations
 */
@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByEmail(String email);
    Optional<Student> findByStudentId(String studentId);
    List<Student> findByDepartmentId(Long departmentId);
    List<Student> findByMajor(String major);
    
    @Query("SELECT s FROM Student s WHERE s.firstName LIKE %:name% OR s.lastName LIKE %:name%")
    List<Student> findByNameContaining(@Param("name") String name);
    
    @Query("SELECT s FROM Student s WHERE s.gpa >= :minGpa AND s.gpa <= :maxGpa")
    List<Student> findByGpaRange(@Param("minGpa") Double minGpa, @Param("maxGpa") Double maxGpa);
    
    @Query("SELECT s FROM Student s WHERE s.gpa > 3.5 ORDER BY s.gpa DESC")
    List<Student> findDeansList();
    
    @Query("SELECT s FROM Student s WHERE s.gpa < 2.0")
    List<Student> findAcademicProbation();
    
    boolean existsByEmail(String email);
    boolean existsByStudentId(String studentId);
}

