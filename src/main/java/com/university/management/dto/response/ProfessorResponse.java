package com.university.management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfessorResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String title;
    private String specialization;
    private LocalDate hireDate;
    private String officeRoom;
    private Long departmentId;
    private String departmentName;
}

