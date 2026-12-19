package com.svalero.warehouse.controller;

import com.svalero.warehouse.dto.MovementInDto;
import com.svalero.warehouse.dto.MovementOutDto;
import com.svalero.warehouse.dto.MovementPatchDto;
import com.svalero.warehouse.exception.BadRequestException;
import com.svalero.warehouse.exception.EmployeeNotFoundException;
import com.svalero.warehouse.exception.MovementNotFoundException;
import com.svalero.warehouse.exception.ProductNotFoundException;
import com.svalero.warehouse.service.MovementService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
public class MovementController {

    private final Logger logger = LoggerFactory.getLogger(MovementController.class);

    @Autowired
    private MovementService movementService;

    @GetMapping("/movements")
    public ResponseEntity<List<MovementOutDto>> getMovements(@RequestParam(required = false) String type,
                                                             @RequestParam(required = false) Long materialCode,
                                                             @RequestParam(required = false) Long employeeId) {
        logger.info("GET /movements (type={}, materialCode={}, employeeId={})", type, materialCode, employeeId);
        List<MovementOutDto> movements = movementService.getMovements(type, materialCode, employeeId);
        return new ResponseEntity<>(movements, HttpStatus.OK);
    }

    @GetMapping("/movements/between")
    public ResponseEntity<List<MovementOutDto>> getMovementsBetween(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to)
            throws BadRequestException {
        logger.info("GET /movements/between (from={}, to={})", from, to);
        List<MovementOutDto> movements = movementService.getMovementsBetween(from, to);
        return new ResponseEntity<>(movements, HttpStatus.OK);
    }

    @GetMapping("/movements/{movementId}")
    public ResponseEntity<MovementOutDto> getMovement(@PathVariable long movementId) throws MovementNotFoundException {
        logger.info("GET /movements/{}", movementId);
        MovementOutDto movement = movementService.getMovement(movementId);
        return new ResponseEntity<>(movement, HttpStatus.OK);
    }

    @PostMapping("/movements")
    public ResponseEntity<MovementOutDto> addMovement(@Valid @RequestBody MovementInDto movementInDto)
            throws ProductNotFoundException, EmployeeNotFoundException, BadRequestException {
        logger.info("POST /movements (type={}, quantity={}, materialCode={})",
                movementInDto.getType(), movementInDto.getQuantity(), movementInDto.getMaterialCode());
        MovementOutDto newMovement = movementService.addMovement(movementInDto);
        return new ResponseEntity<>(newMovement, HttpStatus.CREATED);
    }

    @PutMapping("/movements/{movementId}")
    public ResponseEntity<MovementOutDto> updateMovement(@PathVariable long movementId,
                                                         @Valid @RequestBody MovementInDto movementInDto)
            throws MovementNotFoundException, ProductNotFoundException, EmployeeNotFoundException {
        logger.info("PUT /movements/{}", movementId);
        MovementOutDto updatedMovement = movementService.updateMovement(movementId, movementInDto);
        return new ResponseEntity<>(updatedMovement, HttpStatus.OK);
    }

    @PatchMapping("/movements/{movementId}")
    public ResponseEntity<MovementOutDto> patchMovement(@PathVariable long movementId,
            @Valid @RequestBody MovementPatchDto movementPatchDto)
            throws MovementNotFoundException, ProductNotFoundException, EmployeeNotFoundException {
        logger.info("PATCH /movements/{} ({})", movementId, movementPatchDto);
        MovementOutDto patchedMovement = movementService.patchMovement(movementId, movementPatchDto);
        return new ResponseEntity<>(patchedMovement, HttpStatus.OK);
    }

    @DeleteMapping("/movements/{movementId}")
    public ResponseEntity<Void> deleteMovement(@PathVariable long movementId) throws MovementNotFoundException {
        logger.info("DELETE /movements/{}", movementId);
        movementService.deleteMovement(movementId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
