package com.svalero.warehouse.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MovementPatchDto {

    @Pattern(regexp = "^(ENTRY|EXIT|ADJUSTMENT)$", message = "Type must be ENTRY, EXIT or ADJUSTMENT")
    private String type;
    @Min(value = 0, message = "Quantity cannot be negative")
    private Integer quantity;
    @PositiveOrZero(message = "Unit price cannot be negative")
    private Float unitPrice;
    @Size(max = 255, message = "Reason must have at most 255 characters")
    private String reason;
    private Boolean confirmed;
    @Min(value = 1000000000L, message = "Material code must have at least 10 digits")
    private Long materialCode;
    private Long employeeId;
}
