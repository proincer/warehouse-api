package com.svalero.warehouse.exception;

public class CategoryNotFoundException extends NotFoundException {

    public CategoryNotFoundException() {
        super("Category not found");
    }
}
