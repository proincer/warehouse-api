package com.svalero.warehouse.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity(name = "technicalSheet")
@Table(name = "technical_sheets")
public class TechnicalSheet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "length_cm", nullable = false)
    private float lengthCm;
    @Column(name = "width_cm", nullable = false)
    private float widthCm;
    @Column(name = "height_cm", nullable = false)
    private float heightCm;
    @Column(name = "weight_kg", nullable = false)
    private float weightKg;
    @Column(length = 30)
    private String color;
    @Column(length = 50)
    private String material;
    @Column
    private boolean fragile;
    @Column(name = "max_stackable")
    private int maxStackable = 1;
    @Column(name = "revision_date")
    private LocalDate revisionDate;

    @OneToOne
    @JoinColumn(name = "product_id", nullable = false, unique = true)
    private Product product;
}
