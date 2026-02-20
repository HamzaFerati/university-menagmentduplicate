package com.university.management.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateStudentRequest {
    
    @NotBlank(message = "First name is required")
    private String firstName;
    
    @NotBlank(message = "Last name is required")
    private String lastName;
    
    @Email(message = "Email should be valid")
    @NotBlank(message = "Email is required")
    private String email;
    
    @NotBlank(message = "Student ID is required")
    private String studentId;
    
    private LocalDate enrollmentDate;
    
    @NotBlank(message = "Major is required")
    private String major;
    
    @NotNull(message = "Department ID is required")
    private Long departmentId;
}

