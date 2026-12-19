package com.svalero.warehouse.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TechnicalSheetInDto {

    @NotNull(message = "Length is required")
    @Positive(message = "Length must be greater than 0")
    private Float lengthCm;
    @NotNull(message = "Width is required")
    @Positive(message = "Width must be greater than 0")
    private Float widthCm;
    @NotNull(message = "Height is required")
    @Positive(message = "Height must be greater than 0")
    private Float heightCm;
    @NotNull(message = "Weight is required")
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
    @NotNull(message = "Product id is required")
    private Long productId;
}
