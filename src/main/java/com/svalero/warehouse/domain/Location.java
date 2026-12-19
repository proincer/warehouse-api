package com.svalero.warehouse.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity(name = "location")
@Table(name = "locations")
public class Location {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 10)
    private String code;
    @Column(nullable = false)
    private int aisle;
    @Column(nullable = false)
    private int shelf;
    @Column(name = "storage_level", nullable = false)
    private int level;
    @Column(name = "max_load_kg")
    private float maxLoadKg = 500.0f;
    @Column(name = "max_height_cm")
    private float maxHeightCm = 50.0f;
    @Column
    private boolean available = true;
    @Column(name = "revision_date")
    private LocalDate revisionDate;
}
