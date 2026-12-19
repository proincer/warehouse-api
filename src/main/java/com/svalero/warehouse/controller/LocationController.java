package com.svalero.warehouse.controller;

import com.svalero.warehouse.dto.LocationInDto;
import com.svalero.warehouse.dto.LocationOutDto;
import com.svalero.warehouse.dto.LocationPatchDto;
import com.svalero.warehouse.exception.ConflictException;
import com.svalero.warehouse.exception.LocationNotFoundException;
import com.svalero.warehouse.service.LocationService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class LocationController {

    private final Logger logger = LoggerFactory.getLogger(LocationController.class);

    @Autowired
    private LocationService locationService;

    @GetMapping("/locations")
    public ResponseEntity<List<LocationOutDto>> getLocations(@RequestParam(required = false) Integer aisle,
                                                             @RequestParam(required = false) Integer shelf,
                                                             @RequestParam(required = false) Boolean available) {
        logger.info("GET /locations (aisle={}, shelf={}, available={})", aisle, shelf, available);
        List<LocationOutDto> locations = locationService.getLocations(aisle, shelf, available);
        return new ResponseEntity<>(locations, HttpStatus.OK);
    }

    @GetMapping("/locations/{locationId}")
    public ResponseEntity<LocationOutDto> getLocation(@PathVariable long locationId) throws LocationNotFoundException {
        logger.info("GET /locations/{}", locationId);
        LocationOutDto location = locationService.getLocation(locationId);
        return new ResponseEntity<>(location, HttpStatus.OK);
    }

    @PostMapping("/locations")
    public ResponseEntity<LocationOutDto> addLocation(@Valid @RequestBody LocationInDto locationInDto)
            throws ConflictException {
        logger.info("POST /locations (code={})", locationInDto.getCode());
        LocationOutDto newLocation = locationService.addLocation(locationInDto);
        return new ResponseEntity<>(newLocation, HttpStatus.CREATED);
    }

    @PutMapping("/locations/{locationId}")
    public ResponseEntity<LocationOutDto> updateLocation(@PathVariable long locationId,
                                                         @Valid @RequestBody LocationInDto locationInDto)
            throws LocationNotFoundException, ConflictException {
        logger.info("PUT /locations/{}", locationId);
        LocationOutDto updatedLocation = locationService.updateLocation(locationId, locationInDto);
        return new ResponseEntity<>(updatedLocation, HttpStatus.OK);
    }

    @PatchMapping("/locations/{locationId}")
    public ResponseEntity<LocationOutDto> patchLocation(@PathVariable long locationId,
            @Valid @RequestBody LocationPatchDto locationPatchDto)
            throws LocationNotFoundException, ConflictException {
        logger.info("PATCH /locations/{} ({})", locationId, locationPatchDto);
        LocationOutDto patchedLocation = locationService.patchLocation(locationId, locationPatchDto);
        return new ResponseEntity<>(patchedLocation, HttpStatus.OK);
    }

    @DeleteMapping("/locations/{locationId}")
    public ResponseEntity<Void> deleteLocation(@PathVariable long locationId)
            throws LocationNotFoundException, ConflictException {
        logger.info("DELETE /locations/{}", locationId);
        locationService.deleteLocation(locationId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
