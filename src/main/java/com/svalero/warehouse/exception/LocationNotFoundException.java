package com.svalero.warehouse.exception;

public class LocationNotFoundException extends NotFoundException {

    public LocationNotFoundException() {
        super("Location not found");
    }
}
