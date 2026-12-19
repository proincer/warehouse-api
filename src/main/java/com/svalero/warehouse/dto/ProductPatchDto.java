package com.svalero.warehouse.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductPatchDto {

    @Min(value = 1000000000L, message = "Material code must have at least 10 digits")
    private Long materialCode;
    @Size(min = 1, max = 255, message = "Description must have between 1 and 255 characters")
    private String description;
    @Pattern(regexp = "^(UD|CAJA|KG|M)$", message = "Unit of measure must be UD, CAJA, KG or M")
    private String unitOfMeasure;
    @PositiveOrZero(message = "Price cannot be negative")
    private Float price;
    @Min(value = 0, message = "Stock cannot be negative")
    private Integer stock;
    @Min(value = 0, message = "Minimum stock cannot be negative")
    private Integer minStock;
    private Boolean active;
    private Long categoryId;
    private Long supplierId;
    private Long locationId;
}
