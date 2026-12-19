package com.svalero.warehouse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MovementOutDto {

    private long id;
    private String type;
    private int quantity;
    private float unitPrice;
    private String reason;
    private boolean confirmed;
    private LocalDateTime date;
    private long productId;
    private long materialCode;
    private String productDescription;
    private int productStock;
    private long employeeId;
    private String employeeName;
}
