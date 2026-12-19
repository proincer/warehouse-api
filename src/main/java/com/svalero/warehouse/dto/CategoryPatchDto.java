package com.svalero.warehouse.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CategoryPatchDto {

    @Size(min = 1, max = 50, message = "Name must have between 1 and 50 characters")
    private String name;
    @Pattern(regexp = "^[A-Z]{3}$", message = "Code must be 3 uppercase letters")
    private String code;
    @Size(max = 255, message = "Description must have at most 255 characters")
    private String description;
    @DecimalMin(value = "-30", message = "Max temperature must be between -30 and 50")
    @DecimalMax(value = "50", message = "Max temperature must be between -30 and 50")
    private Float maxTemperature;
    @Min(value = 1, message = "Priority must be between 1 and 5")
    @Max(value = 5, message = "Priority must be between 1 and 5")
    private Integer priority;
    private Boolean active;
}
