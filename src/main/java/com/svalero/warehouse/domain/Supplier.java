package com.svalero.warehouse.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity(name = "supplier")
@Table(name = "suppliers")
public class Supplier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "supplier_code", nullable = false, unique = true, length = 20)
    private String supplierCode;
    @Column(nullable = false, length = 100)
    private String name;
    @Column
    private String email;
    @Column(length = 9)
    private String phone;
    @Column
    private float rating = 3.0f;
    @Column(name = "delivery_days")
    private int deliveryDays = 7;
    @Column
    private boolean active = true;
    @Column(name = "registration_date")
    private LocalDate registrationDate;
    @Column
    private Double latitude;
    @Column
    private Double longitude;
}
