package com.svalero.warehouse.exception;

public class EmployeeNotFoundException extends NotFoundException {

    public EmployeeNotFoundException() {
        super("Employee not found");
    }
}
