package com.svalero.warehouse.controller;

import com.svalero.warehouse.dto.SupplierInDto;
import com.svalero.warehouse.dto.SupplierOutDto;
import com.svalero.warehouse.dto.SupplierPatchDto;
import com.svalero.warehouse.exception.ConflictException;
import com.svalero.warehouse.exception.SupplierNotFoundException;
import com.svalero.warehouse.service.SupplierService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class SupplierController {

    private final Logger logger = LoggerFactory.getLogger(SupplierController.class);

    @Autowired
    private SupplierService supplierService;

    @GetMapping("/suppliers")
    public ResponseEntity<List<SupplierOutDto>> getSuppliers(@RequestParam(required = false) String name,
                                                             @RequestParam(required = false) Boolean active,
                                                             @RequestParam(required = false) Integer maxDeliveryDays) {
        logger.info("GET /suppliers (name={}, active={}, maxDeliveryDays={})", name, active, maxDeliveryDays);
        List<SupplierOutDto> suppliers = supplierService.getSuppliers(name, active, maxDeliveryDays);
        return new ResponseEntity<>(suppliers, HttpStatus.OK);
    }

    @GetMapping("/suppliers/{supplierId}")
    public ResponseEntity<SupplierOutDto> getSupplier(@PathVariable long supplierId) throws SupplierNotFoundException {
        logger.info("GET /suppliers/{}", supplierId);
        SupplierOutDto supplier = supplierService.getSupplier(supplierId);
        return new ResponseEntity<>(supplier, HttpStatus.OK);
    }

    @PostMapping("/suppliers")
    public ResponseEntity<SupplierOutDto> addSupplier(@Valid @RequestBody SupplierInDto supplierInDto)
            throws ConflictException {
        logger.info("POST /suppliers (supplierCode={})", supplierInDto.getSupplierCode());
        SupplierOutDto newSupplier = supplierService.addSupplier(supplierInDto);
        return new ResponseEntity<>(newSupplier, HttpStatus.CREATED);
    }

    @PutMapping("/suppliers/{supplierId}")
    public ResponseEntity<SupplierOutDto> updateSupplier(@PathVariable long supplierId,
                                                         @Valid @RequestBody SupplierInDto supplierInDto)
            throws SupplierNotFoundException, ConflictException {
        logger.info("PUT /suppliers/{}", supplierId);
        SupplierOutDto updatedSupplier = supplierService.updateSupplier(supplierId, supplierInDto);
        return new ResponseEntity<>(updatedSupplier, HttpStatus.OK);
    }

    @PatchMapping("/suppliers/{supplierId}")
    public ResponseEntity<SupplierOutDto> patchSupplier(@PathVariable long supplierId,
            @Valid @RequestBody SupplierPatchDto supplierPatchDto)
            throws SupplierNotFoundException, ConflictException {
        logger.info("PATCH /suppliers/{} ({})", supplierId, supplierPatchDto);
        SupplierOutDto patchedSupplier = supplierService.patchSupplier(supplierId, supplierPatchDto);
        return new ResponseEntity<>(patchedSupplier, HttpStatus.OK);
    }

    @DeleteMapping("/suppliers/{supplierId}")
    public ResponseEntity<Void> deleteSupplier(@PathVariable long supplierId)
            throws SupplierNotFoundException, ConflictException {
        logger.info("DELETE /suppliers/{}", supplierId);
        supplierService.deleteSupplier(supplierId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
