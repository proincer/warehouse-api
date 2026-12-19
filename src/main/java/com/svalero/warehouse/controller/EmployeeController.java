package com.svalero.warehouse.controller;

import com.svalero.warehouse.dto.EmployeeInDto;
import com.svalero.warehouse.dto.EmployeeOutDto;
import com.svalero.warehouse.dto.EmployeePatchDto;
import com.svalero.warehouse.exception.ConflictException;
import com.svalero.warehouse.exception.EmployeeNotFoundException;
import com.svalero.warehouse.service.EmployeeService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class EmployeeController {

    private final Logger logger = LoggerFactory.getLogger(EmployeeController.class);

    @Autowired
    private EmployeeService employeeService;

    @GetMapping("/employees")
    public ResponseEntity<List<EmployeeOutDto>> getEmployees(@RequestParam(required = false) String name,
                                                             @RequestParam(required = false) String position,
                                                             @RequestParam(required = false) Boolean active) {
        logger.info("GET /employees (name={}, position={}, active={})", name, position, active);
        List<EmployeeOutDto> employees = employeeService.getEmployees(name, position, active);
        return new ResponseEntity<>(employees, HttpStatus.OK);
    }

    @GetMapping("/employees/{employeeId}")
    public ResponseEntity<EmployeeOutDto> getEmployee(@PathVariable long employeeId) throws EmployeeNotFoundException {
        logger.info("GET /employees/{}", employeeId);
        EmployeeOutDto employee = employeeService.getEmployee(employeeId);
        return new ResponseEntity<>(employee, HttpStatus.OK);
    }

    @PostMapping("/employees")
    public ResponseEntity<EmployeeOutDto> addEmployee(@Valid @RequestBody EmployeeInDto employeeInDto)
            throws ConflictException {
        logger.info("POST /employees (dni={})", employeeInDto.getDni());
        EmployeeOutDto newEmployee = employeeService.addEmployee(employeeInDto);
        return new ResponseEntity<>(newEmployee, HttpStatus.CREATED);
    }

    @PutMapping("/employees/{employeeId}")
    public ResponseEntity<EmployeeOutDto> updateEmployee(@PathVariable long employeeId,
                                                         @Valid @RequestBody EmployeeInDto employeeInDto)
            throws EmployeeNotFoundException, ConflictException {
        logger.info("PUT /employees/{}", employeeId);
        EmployeeOutDto updatedEmployee = employeeService.updateEmployee(employeeId, employeeInDto);
        return new ResponseEntity<>(updatedEmployee, HttpStatus.OK);
    }

    @PatchMapping("/employees/{employeeId}")
    public ResponseEntity<EmployeeOutDto> patchEmployee(@PathVariable long employeeId,
            @Valid @RequestBody EmployeePatchDto employeePatchDto)
            throws EmployeeNotFoundException, ConflictException {
        logger.info("PATCH /employees/{} ({})", employeeId, employeePatchDto);
        EmployeeOutDto patchedEmployee = employeeService.patchEmployee(employeeId, employeePatchDto);
        return new ResponseEntity<>(patchedEmployee, HttpStatus.OK);
    }

    @DeleteMapping("/employees/{employeeId}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable long employeeId)
            throws EmployeeNotFoundException, ConflictException {
        logger.info("DELETE /employees/{}", employeeId);
        employeeService.deleteEmployee(employeeId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
