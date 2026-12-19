package com.svalero.warehouse.exception;

public class TechnicalSheetNotFoundException extends NotFoundException {

    public TechnicalSheetNotFoundException() {
        super("Technical sheet not found");
    }
}
