package com.svalero.warehouse.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity(name = "product")
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "material_code", nullable = false, unique = true)
    private long materialCode;
    @Column(nullable = false)
    private String description;
    @Column(name = "unit_of_measure", length = 4)
    private String unitOfMeasure = "UD";
    @Column
    private float price;
    @Column
    private int stock;
    @Column(name = "min_stock")
    private int minStock;
    @Column
    private boolean active = true;
    @Column(name = "registration_date")
    private LocalDate registrationDate;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;
    @ManyToOne
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;
    @ManyToOne
    @JoinColumn(name = "location_id", nullable = false)
    private Location location;
}
