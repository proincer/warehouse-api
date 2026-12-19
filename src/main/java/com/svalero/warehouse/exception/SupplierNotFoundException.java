package com.svalero.warehouse.exception;

public class SupplierNotFoundException extends NotFoundException {

    public SupplierNotFoundException() {
        super("Supplier not found");
    }
}
