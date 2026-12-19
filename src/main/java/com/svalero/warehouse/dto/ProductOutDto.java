package com.svalero.warehouse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductOutDto {

    private long id;
    private long materialCode;
    private String description;
    private String unitOfMeasure;
    private float price;
    private int stock;
    private int minStock;
    private boolean active;
    private LocalDate registrationDate;
    private long categoryId;
    private String categoryName;
    private long supplierId;
    private String supplierName;
    private long locationId;
    private String locationCode;
}
