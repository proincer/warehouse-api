package com.svalero.warehouse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeOutDto {

    private long id;
    private String name;
    private String dni;
    private String email;
    private String position;
    private float salary;
    private int accessLevel;
    private boolean active;
    private LocalDate hireDate;
}
