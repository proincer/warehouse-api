package com.svalero.warehouse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SupplierOutDto {

    private long id;
    private String supplierCode;
    private String name;
    private String email;
    private String phone;
    private float rating;
    private int deliveryDays;
    private boolean active;
    private LocalDate registrationDate;
    private Double latitude;
    private Double longitude;
}
