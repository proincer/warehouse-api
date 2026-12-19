package com.svalero.warehouse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Resultado del informe de stock por categoría (no es una entidad: lo calcula una consulta SQL nativa)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CategoryStockSummaryDto {

    private long categoryId;
    private String categoryName;
    private long productCount;
    private long totalUnits;
    private double stockValue;
}
