package com.svalero.warehouse.service;

import com.svalero.warehouse.domain.Employee;
import com.svalero.warehouse.domain.Movement;
import com.svalero.warehouse.domain.Product;
import com.svalero.warehouse.dto.MovementInDto;
import com.svalero.warehouse.dto.MovementOutDto;
import com.svalero.warehouse.dto.MovementPatchDto;
import com.svalero.warehouse.exception.BadRequestException;
import com.svalero.warehouse.exception.EmployeeNotFoundException;
import com.svalero.warehouse.exception.MovementNotFoundException;
import com.svalero.warehouse.exception.ProductNotFoundException;
import com.svalero.warehouse.repository.EmployeeRepository;
import com.svalero.warehouse.repository.MovementRepository;
import com.svalero.warehouse.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class MovementService {

    @Autowired
    private MovementRepository movementRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private EmployeeRepository employeeRepository;

    public List<MovementOutDto> getMovements(String type, Long materialCode, Long employeeId) {
        List<Movement> movements = movementRepository.findByFilters(type, materialCode, employeeId);
        return movements.stream()
                .map(this::toOutDto)
                .toList();
    }

    // Desde el inicio del día "from" (00:00) hasta el final del día "to" (23:59:59.999...)
    public List<MovementOutDto> getMovementsBetween(LocalDate from, LocalDate to) throws BadRequestException {
        if (from.isAfter(to)) {
            throw new BadRequestException("The 'from' date must be before or equal to the 'to' date");
        }
        List<Movement> movements = movementRepository.findBetweenDates(from.atStartOfDay(), to.atTime(LocalTime.MAX));
        return movements.stream()
                .map(this::toOutDto)
                .toList();
    }

    public MovementOutDto getMovement(long movementId) throws MovementNotFoundException {
        Movement movement = movementRepository.findById(movementId)
                .orElseThrow(MovementNotFoundException::new);
        return toOutDto(movement);
    }

    // @Transactional: el movimiento y el nuevo stock del producto se guardan juntos (o no se guarda ninguno)
    @Transactional
    public MovementOutDto addMovement(MovementInDto movementInDto)
            throws ProductNotFoundException, EmployeeNotFoundException, BadRequestException {
        Product product = productRepository.findByMaterialCode(movementInDto.getMaterialCode())
                .orElseThrow(ProductNotFoundException::new);
        Employee employee = employeeRepository.findById(movementInDto.getEmployeeId())
                .orElseThrow(EmployeeNotFoundException::new);

        int quantity = movementInDto.getQuantity();
        switch (movementInDto.getType()) {
            case "ENTRY" -> {
                checkPositive(quantity);
                product.setStock(product.getStock() + quantity);
            }
            case "EXIT" -> {
                checkPositive(quantity);
                if (quantity > product.getStock()) {
                    throw new BadRequestException("Not enough stock: the product has " + product.getStock() + " units");
                }
                product.setStock(product.getStock() - quantity);
            }
            default -> product.setStock(quantity);    // ADJUSTMENT: el stock pasa a ser la cantidad indicada
        }
        productRepository.save(product);

        Movement movement = new Movement();
        movement.setType(movementInDto.getType());
        movement.setQuantity(quantity);
        movement.setUnitPrice(movementInDto.getUnitPrice() != null ? movementInDto.getUnitPrice() : product.getPrice());
        movement.setReason(movementInDto.getReason());
        if (movementInDto.getConfirmed() != null) movement.setConfirmed(movementInDto.getConfirmed());
        movement.setDate(LocalDateTime.now());
        movement.setProduct(product);
        movement.setEmployee(employee);
        Movement newMovement = movementRepository.save(movement);

        return toOutDto(newMovement);
    }

    // Modificar un movimiento NO recalcula el stock: para corregirlo se registra un ADJUSTMENT
    public MovementOutDto updateMovement(long movementId, MovementInDto movementInDto)
            throws MovementNotFoundException, ProductNotFoundException, EmployeeNotFoundException {
        Movement movement = movementRepository.findById(movementId)
                .orElseThrow(MovementNotFoundException::new);
        Product product = productRepository.findByMaterialCode(movementInDto.getMaterialCode())
                .orElseThrow(ProductNotFoundException::new);
        Employee employee = employeeRepository.findById(movementInDto.getEmployeeId())
                .orElseThrow(EmployeeNotFoundException::new);

        movement.setType(movementInDto.getType());
        movement.setQuantity(movementInDto.getQuantity());
        if (movementInDto.getUnitPrice() != null) movement.setUnitPrice(movementInDto.getUnitPrice());
        if (movementInDto.getReason() != null) movement.setReason(movementInDto.getReason());
        if (movementInDto.getConfirmed() != null) movement.setConfirmed(movementInDto.getConfirmed());
        movement.setProduct(product);
        movement.setEmployee(employee);
        Movement updatedMovement = movementRepository.save(movement);

        return toOutDto(updatedMovement);
    }

    // Igual que el PUT: modificar un movimiento NO recalcula el stock
    public MovementOutDto patchMovement(long movementId, MovementPatchDto movementPatchDto)
            throws MovementNotFoundException, ProductNotFoundException, EmployeeNotFoundException {
        Movement movement = movementRepository.findById(movementId)
                .orElseThrow(MovementNotFoundException::new);

        if (movementPatchDto.getMaterialCode() != null) {
            movement.setProduct(productRepository.findByMaterialCode(movementPatchDto.getMaterialCode())
                    .orElseThrow(ProductNotFoundException::new));
        }
        if (movementPatchDto.getEmployeeId() != null) {
            movement.setEmployee(employeeRepository.findById(movementPatchDto.getEmployeeId())
                    .orElseThrow(EmployeeNotFoundException::new));
        }
        if (movementPatchDto.getType() != null) movement.setType(movementPatchDto.getType());
        if (movementPatchDto.getQuantity() != null) movement.setQuantity(movementPatchDto.getQuantity());
        if (movementPatchDto.getUnitPrice() != null) movement.setUnitPrice(movementPatchDto.getUnitPrice());
        if (movementPatchDto.getReason() != null) movement.setReason(movementPatchDto.getReason());
        if (movementPatchDto.getConfirmed() != null) movement.setConfirmed(movementPatchDto.getConfirmed());
        Movement patchedMovement = movementRepository.save(movement);

        return toOutDto(patchedMovement);
    }

    // Borrar un movimiento tampoco recalcula el stock
    public void deleteMovement(long movementId) throws MovementNotFoundException {
        Movement movement = movementRepository.findById(movementId)
                .orElseThrow(MovementNotFoundException::new);
        movementRepository.delete(movement);
    }

    private void checkPositive(int quantity) throws BadRequestException {
        if (quantity < 1) {
            throw new BadRequestException("Quantity must be greater than 0 for ENTRY and EXIT movements");
        }
    }

    private MovementOutDto toOutDto(Movement movement) {
        MovementOutDto movementOutDto = new MovementOutDto();
        movementOutDto.setId(movement.getId());
        movementOutDto.setType(movement.getType());
        movementOutDto.setQuantity(movement.getQuantity());
        movementOutDto.setUnitPrice(movement.getUnitPrice());
        movementOutDto.setReason(movement.getReason());
        movementOutDto.setConfirmed(movement.isConfirmed());
        movementOutDto.setDate(movement.getDate());
        movementOutDto.setProductId(movement.getProduct().getId());
        movementOutDto.setMaterialCode(movement.getProduct().getMaterialCode());
        movementOutDto.setProductDescription(movement.getProduct().getDescription());
        movementOutDto.setProductStock(movement.getProduct().getStock());
        movementOutDto.setEmployeeId(movement.getEmployee().getId());
        movementOutDto.setEmployeeName(movement.getEmployee().getName());
        return movementOutDto;
    }
}
