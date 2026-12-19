package com.svalero.warehouse.exception;

public class ProductNotFoundException extends NotFoundException {

    public ProductNotFoundException() {
        super("Product not found");
    }
}
