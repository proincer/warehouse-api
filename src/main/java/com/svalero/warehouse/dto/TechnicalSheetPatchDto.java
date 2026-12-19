package com.svalero.warehouse.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TechnicalSheetPatchDto {

    @Positive(message = "Length must be greater than 0")
    private Float lengthCm;
    @Positive(message = "Width must be greater than 0")
    private Float widthCm;
    @Positive(message = "Height must be greater than 0")
    private Float heightCm;
    @Positive(message = "Weight must be greater than 0")
    private Float weightKg;
    @Size(max = 30, message = "Color must have at most 30 characters")
    private String color;
    @Size(max = 50, message = "Material must have at most 50 characters")
    private String material;
    private Boolean fragile;
    @Min(value = 1, message = "Max stackable must be at least 1")
    private Integer maxStackable;
    @PastOrPresent(message = "Revision date cannot be in the future")
    private LocalDate revisionDate;
    private Long productId;
}
