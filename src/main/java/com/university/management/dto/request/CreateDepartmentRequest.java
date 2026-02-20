package com.university.management.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateDepartmentRequest {
    
    @NotBlank(message = "Department name is required")
    private String name;
    
    @NotBlank(message = "Department code is required")
    private String code;
    
    private String building;
    private String officeRoom;
    private String headProfessorName;
    private String phoneNumber;
}

