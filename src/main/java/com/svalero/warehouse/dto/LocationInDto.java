package com.svalero.warehouse.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LocationInDto {

    @NotBlank(message = "Code is required")
    @Pattern(regexp = "^A[0-9]{2}-S[0-9]{2}-L[0-9]{1,2}$", message = "Code must have the format A01-S03-L2")
    private String code;
    @NotNull(message = "Aisle is required")
    @Min(value = 1, message = "Aisle must be between 1 and 99")
    @Max(value = 99, message = "Aisle must be between 1 and 99")
    private Integer aisle;
    @NotNull(message = "Shelf is required")
    @Min(value = 1, message = "Shelf must be between 1 and 99")
    @Max(value = 99, message = "Shelf must be between 1 and 99")
    private Integer shelf;
    @NotNull(message = "Level is required")
    @Min(value = 1, message = "Level must be between 1 and 10")
    @Max(value = 10, message = "Level must be between 1 and 10")
    private Integer level;
    @Positive(message = "Max load must be greater than 0")
    private Float maxLoadKg;
    @Positive(message = "Max height must be greater than 0")
    private Float maxHeightCm;
    private Boolean available;
    @PastOrPresent(message = "Revision date cannot be in the future")
    private LocalDate revisionDate;
}
