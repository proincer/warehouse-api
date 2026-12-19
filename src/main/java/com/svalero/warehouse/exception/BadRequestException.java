package com.svalero.warehouse.exception;

// Petición correcta en formato pero que no cumple una regla de negocio (por ejemplo, no hay stock suficiente)
public class BadRequestException extends Exception {

    public BadRequestException(String message) {
        super(message);
    }
}
