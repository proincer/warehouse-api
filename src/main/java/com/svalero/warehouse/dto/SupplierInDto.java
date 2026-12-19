package com.svalero.warehouse.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SupplierInDto {

    @NotBlank(message = "Supplier code is required")
    @Pattern(regexp = "^[A-Z0-9]{10,20}$", message = "Supplier code must have 10 to 20 uppercase letters and digits")
    private String supplierCode;
    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must have at most 100 characters")
    private String name;
    @Email(message = "Email must be a valid email address")
    private String email;
    @Pattern(regexp = "^[0-9]{9}$", message = "Phone must have 9 digits")
    private String phone;
    @DecimalMin(value = "0", message = "Rating must be between 0 and 5")
    @DecimalMax(value = "5", message = "Rating must be between 0 and 5")
    private Float rating;
    @Min(value = 1, message = "Delivery days must be at least 1")
    private Integer deliveryDays;
    private Boolean active;
    @DecimalMin(value = "-90", message = "Latitude must be between -90 and 90")
    @DecimalMax(value = "90", message = "Latitude must be between -90 and 90")
    private Double latitude;
    @DecimalMin(value = "-180", message = "Longitude must be between -180 and 180")
    @DecimalMax(value = "180", message = "Longitude must be between -180 and 180")
    private Double longitude;
}
