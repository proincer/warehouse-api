package com.svalero.warehouse.controller;

import com.svalero.warehouse.dto.TechnicalSheetInDto;
import com.svalero.warehouse.dto.TechnicalSheetOutDto;
import com.svalero.warehouse.dto.TechnicalSheetPatchDto;
import com.svalero.warehouse.exception.ConflictException;
import com.svalero.warehouse.exception.ProductNotFoundException;
import com.svalero.warehouse.exception.TechnicalSheetNotFoundException;
import com.svalero.warehouse.service.TechnicalSheetService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class TechnicalSheetController {

    private final Logger logger = LoggerFactory.getLogger(TechnicalSheetController.class);

    @Autowired
    private TechnicalSheetService technicalSheetService;

    @GetMapping("/technical-sheets")
    public ResponseEntity<List<TechnicalSheetOutDto>> getTechnicalSheets(@RequestParam(required = false) Boolean fragile,
                                                                         @RequestParam(required = false) String material,
                                                                         @RequestParam(required = false) String color) {
        logger.info("GET /technical-sheets (fragile={}, material={}, color={})", fragile, material, color);
        List<TechnicalSheetOutDto> technicalSheets = technicalSheetService.getTechnicalSheets(fragile, material, color);
        return new ResponseEntity<>(technicalSheets, HttpStatus.OK);
    }

    @GetMapping("/technical-sheets/{technicalSheetId}")
    public ResponseEntity<TechnicalSheetOutDto> getTechnicalSheet(@PathVariable long technicalSheetId)
            throws TechnicalSheetNotFoundException {
        logger.info("GET /technical-sheets/{}", technicalSheetId);
        TechnicalSheetOutDto technicalSheet = technicalSheetService.getTechnicalSheet(technicalSheetId);
        return new ResponseEntity<>(technicalSheet, HttpStatus.OK);
    }

    @PostMapping("/technical-sheets")
    public ResponseEntity<TechnicalSheetOutDto> addTechnicalSheet(@Valid @RequestBody TechnicalSheetInDto technicalSheetInDto)
            throws ProductNotFoundException, ConflictException {
        logger.info("POST /technical-sheets (productId={})", technicalSheetInDto.getProductId());
        TechnicalSheetOutDto newTechnicalSheet = technicalSheetService.addTechnicalSheet(technicalSheetInDto);
        return new ResponseEntity<>(newTechnicalSheet, HttpStatus.CREATED);
    }

    @PutMapping("/technical-sheets/{technicalSheetId}")
    public ResponseEntity<TechnicalSheetOutDto> updateTechnicalSheet(@PathVariable long technicalSheetId,
                                                                     @Valid @RequestBody TechnicalSheetInDto technicalSheetInDto)
            throws TechnicalSheetNotFoundException, ProductNotFoundException, ConflictException {
        logger.info("PUT /technical-sheets/{}", technicalSheetId);
        TechnicalSheetOutDto updatedTechnicalSheet = technicalSheetService.updateTechnicalSheet(technicalSheetId, technicalSheetInDto);
        return new ResponseEntity<>(updatedTechnicalSheet, HttpStatus.OK);
    }

    @PatchMapping("/technical-sheets/{technicalSheetId}")
    public ResponseEntity<TechnicalSheetOutDto> patchTechnicalSheet(@PathVariable long technicalSheetId,
            @Valid @RequestBody TechnicalSheetPatchDto technicalSheetPatchDto)
            throws TechnicalSheetNotFoundException, ProductNotFoundException, ConflictException {
        logger.info("PATCH /technical-sheets/{} ({})", technicalSheetId, technicalSheetPatchDto);
        TechnicalSheetOutDto patchedTechnicalSheet = technicalSheetService.patchTechnicalSheet(technicalSheetId, technicalSheetPatchDto);
        return new ResponseEntity<>(patchedTechnicalSheet, HttpStatus.OK);
    }

    @DeleteMapping("/technical-sheets/{technicalSheetId}")
    public ResponseEntity<Void> deleteTechnicalSheet(@PathVariable long technicalSheetId)
            throws TechnicalSheetNotFoundException {
        logger.info("DELETE /technical-sheets/{}", technicalSheetId);
        technicalSheetService.deleteTechnicalSheet(technicalSheetId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
