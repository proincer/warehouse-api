package com.svalero.warehouse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LocationOutDto {

    private long id;
    private String code;
    private int aisle;
    private int shelf;
    private int level;
    private float maxLoadKg;
    private float maxHeightCm;
    private boolean available;
    private LocalDate revisionDate;
}
