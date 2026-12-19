package com.svalero.warehouse.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity(name = "category")
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 50)
    private String name;
    @Column(nullable = false, length = 3)
    private String code;
    @Column
    private String description;
    @Column(name = "max_temperature")
    private float maxTemperature = 25.0f;
    @Column
    private int priority = 3;
    @Column
    private boolean active = true;
    @Column(name = "creation_date")
    private LocalDate creationDate;
}