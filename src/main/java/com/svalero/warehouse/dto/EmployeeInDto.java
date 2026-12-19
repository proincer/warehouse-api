package com.svalero.warehouse.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeInDto {

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must have at most 100 characters")
    private String name;
    @NotBlank(message = "DNI is required")
    @Pattern(regexp = "^[0-9]{8}[A-Z]$", message = "DNI must have 8 digits and a capital letter")
    private String dni;
    @Email(message = "Email must be a valid email address")
    private String email;
    @Size(max = 50, message = "Position must have at most 50 characters")
    private String position;
    @Positive(message = "Salary must be greater than 0")
    private Float salary;
    @Min(value = 1, message = "Access level must be between 1 and 3")
    @Max(value = 3, message = "Access level must be between 1 and 3")
    private Integer accessLevel;
    private Boolean active;
    @PastOrPresent(message = "Hire date cannot be in the future")
    private LocalDate hireDate;
}
