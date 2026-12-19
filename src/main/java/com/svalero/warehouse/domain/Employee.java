package com.svalero.warehouse.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity(name = "employee")
@Table(name = "employees")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100)
    private String name;
    @Column(nullable = false, unique = true, length = 9)
    private String dni;
    @Column
    private String email;
    @Column(length = 50)
    private String position;
    @Column
    private float salary;
    @Column(name = "access_level")
    private int accessLevel = 1;
    @Column
    private boolean active = true;
    @Column(name = "hire_date")
    private LocalDate hireDate;
}
