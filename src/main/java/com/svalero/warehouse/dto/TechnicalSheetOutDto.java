package com.svalero.warehouse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TechnicalSheetOutDto {

    private long id;
    private float lengthCm;
    private float widthCm;
    private float heightCm;
    private float weightKg;
    private String color;
    private String material;
    private boolean fragile;
    private int maxStackable;
    private LocalDate revisionDate;
    private long productId;
    private long materialCode;
    private String productDescription;
}
