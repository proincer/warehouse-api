package com.svalero.warehouse.exception;

public class MovementNotFoundException extends NotFoundException {

    public MovementNotFoundException() {
        super("Movement not found");
    }
}
