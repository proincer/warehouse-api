package com.svalero.warehouse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CategoryOutDto {

    private long id;
    private String name;
    private String code;
    private String description;
    private float maxTemperature;
    private int priority;
    private boolean active;
    private LocalDate creationDate;
}
