package com.university.management.dto.request;

import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
public class UpdateStudentRequest {
    private String firstName;
    private String lastName;
    
    @Email(message = "Email should be valid")
    private String email;
    
    private String major;
    private Long departmentId;
}

