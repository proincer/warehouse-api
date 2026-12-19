package com.svalero.warehouse.service;

import com.svalero.warehouse.domain.Employee;
import com.svalero.warehouse.dto.EmployeeInDto;
import com.svalero.warehouse.dto.EmployeeOutDto;
import com.svalero.warehouse.dto.EmployeePatchDto;
import com.svalero.warehouse.exception.ConflictException;
import com.svalero.warehouse.exception.EmployeeNotFoundException;
import com.svalero.warehouse.repository.EmployeeRepository;
import com.svalero.warehouse.repository.MovementRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;
    @Autowired
    private MovementRepository movementRepository;
    @Autowired
    private ModelMapper modelMapper;

    public List<EmployeeOutDto> getEmployees(String name, String position, Boolean active) {
        List<Employee> employees = employeeRepository.findByFilters(name, position, active);
        return employees.stream()
                .map(employee -> modelMapper.map(employee, EmployeeOutDto.class))
                .toList();
    }

    public EmployeeOutDto getEmployee(long employeeId) throws EmployeeNotFoundException {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(EmployeeNotFoundException::new);
        return modelMapper.map(employee, EmployeeOutDto.class);
    }

    public EmployeeOutDto addEmployee(EmployeeInDto employeeInDto) throws ConflictException {
        if (employeeRepository.existsByDni(employeeInDto.getDni())) {
            throw new ConflictException("An employee with that DNI already exists");
        }

        Employee employee = modelMapper.map(employeeInDto, Employee.class);
        if (employee.getHireDate() == null) {
            employee.setHireDate(LocalDate.now());
        }
        Employee newEmployee = employeeRepository.save(employee);

        return modelMapper.map(newEmployee, EmployeeOutDto.class);
    }

    public EmployeeOutDto updateEmployee(long employeeId, EmployeeInDto employeeInDto)
            throws EmployeeNotFoundException, ConflictException {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(EmployeeNotFoundException::new);

        if (employeeRepository.existsByDniAndIdNot(employeeInDto.getDni(), employeeId)) {
            throw new ConflictException("An employee with that DNI already exists");
        }

        modelMapper.map(employeeInDto, employee);
        Employee updatedEmployee = employeeRepository.save(employee);

        return modelMapper.map(updatedEmployee, EmployeeOutDto.class);
    }

    public EmployeeOutDto patchEmployee(long employeeId, EmployeePatchDto employeePatchDto)
            throws EmployeeNotFoundException, ConflictException {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(EmployeeNotFoundException::new);

        if (employeePatchDto.getDni() != null
                && employeeRepository.existsByDniAndIdNot(employeePatchDto.getDni(), employeeId)) {
            throw new ConflictException("An employee with that DNI already exists");
        }

        modelMapper.map(employeePatchDto, employee);
        Employee patchedEmployee = employeeRepository.save(employee);

        return modelMapper.map(patchedEmployee, EmployeeOutDto.class);
    }

    public void deleteEmployee(long employeeId) throws EmployeeNotFoundException, ConflictException {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(EmployeeNotFoundException::new);
        if (movementRepository.existsByEmployeeId(employeeId)) {
            throw new ConflictException("The employee has movements and cannot be deleted");
        }
        employeeRepository.delete(employee);
    }
}
