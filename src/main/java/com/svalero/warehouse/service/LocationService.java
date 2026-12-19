package com.svalero.warehouse.service;

import com.svalero.warehouse.domain.Location;
import com.svalero.warehouse.dto.LocationInDto;
import com.svalero.warehouse.dto.LocationOutDto;
import com.svalero.warehouse.dto.LocationPatchDto;
import com.svalero.warehouse.exception.ConflictException;
import com.svalero.warehouse.exception.LocationNotFoundException;
import com.svalero.warehouse.repository.LocationRepository;
import com.svalero.warehouse.repository.ProductRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class LocationService {

    @Autowired
    private LocationRepository locationRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private ModelMapper modelMapper;

    public List<LocationOutDto> getLocations(Integer aisle, Integer shelf, Boolean available) {
        List<Location> locations = locationRepository.findByFilters(aisle, shelf, available);
        return locations.stream()
                .map(location -> modelMapper.map(location, LocationOutDto.class))
                .toList();
    }

    public LocationOutDto getLocation(long locationId) throws LocationNotFoundException {
        Location location = locationRepository.findById(locationId)
                .orElseThrow(LocationNotFoundException::new);
        return modelMapper.map(location, LocationOutDto.class);
    }

    public LocationOutDto addLocation(LocationInDto locationInDto) throws ConflictException {
        if (locationRepository.existsByCode(locationInDto.getCode())) {
            throw new ConflictException("A location with that code already exists");
        }

        Location location = modelMapper.map(locationInDto, Location.class);
        if (location.getRevisionDate() == null) {
            location.setRevisionDate(LocalDate.now());
        }
        Location newLocation = locationRepository.save(location);

        return modelMapper.map(newLocation, LocationOutDto.class);
    }

    public LocationOutDto updateLocation(long locationId, LocationInDto locationInDto)
            throws LocationNotFoundException, ConflictException {
        Location location = locationRepository.findById(locationId)
                .orElseThrow(LocationNotFoundException::new);

        if (locationRepository.existsByCodeAndIdNot(locationInDto.getCode(), locationId)) {
            throw new ConflictException("A location with that code already exists");
        }

        modelMapper.map(locationInDto, location);
        Location updatedLocation = locationRepository.save(location);

        return modelMapper.map(updatedLocation, LocationOutDto.class);
    }

    public LocationOutDto patchLocation(long locationId, LocationPatchDto locationPatchDto)
            throws LocationNotFoundException, ConflictException {
        Location location = locationRepository.findById(locationId)
                .orElseThrow(LocationNotFoundException::new);

        if (locationPatchDto.getCode() != null
                && locationRepository.existsByCodeAndIdNot(locationPatchDto.getCode(), locationId)) {
            throw new ConflictException("A location with that code already exists");
        }

        modelMapper.map(locationPatchDto, location);
        Location patchedLocation = locationRepository.save(location);

        return modelMapper.map(patchedLocation, LocationOutDto.class);
    }

    public void deleteLocation(long locationId) throws LocationNotFoundException, ConflictException {
        Location location = locationRepository.findById(locationId)
                .orElseThrow(LocationNotFoundException::new);
        if (productRepository.existsByLocationId(locationId)) {
            throw new ConflictException("The location has products and cannot be deleted");
        }
        locationRepository.delete(location);
    }
}
