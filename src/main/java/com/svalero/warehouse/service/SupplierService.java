package com.svalero.warehouse.service;

import com.svalero.warehouse.domain.Supplier;
import com.svalero.warehouse.dto.SupplierInDto;
import com.svalero.warehouse.dto.SupplierOutDto;
import com.svalero.warehouse.dto.SupplierPatchDto;
import com.svalero.warehouse.exception.ConflictException;
import com.svalero.warehouse.exception.SupplierNotFoundException;
import com.svalero.warehouse.repository.SupplierRepository;
import com.svalero.warehouse.repository.ProductRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class SupplierService {

    @Autowired
    private SupplierRepository supplierRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private ModelMapper modelMapper;

    public List<SupplierOutDto> getSuppliers(String name, Boolean active, Integer maxDeliveryDays) {
        List<Supplier> suppliers = supplierRepository.findByFilters(name, active, maxDeliveryDays);
        return suppliers.stream()
                .map(supplier -> modelMapper.map(supplier, SupplierOutDto.class))
                .toList();
    }

    public SupplierOutDto getSupplier(long supplierId) throws SupplierNotFoundException {
        Supplier supplier = supplierRepository.findById(supplierId)
                .orElseThrow(SupplierNotFoundException::new);
        return modelMapper.map(supplier, SupplierOutDto.class);
    }

    public SupplierOutDto addSupplier(SupplierInDto supplierInDto) throws ConflictException {
        if (supplierRepository.existsBySupplierCode(supplierInDto.getSupplierCode())) {
            throw new ConflictException("A supplier with that code already exists");
        }

        Supplier supplier = modelMapper.map(supplierInDto, Supplier.class);
        supplier.setRegistrationDate(LocalDate.now());
        Supplier newSupplier = supplierRepository.save(supplier);

        return modelMapper.map(newSupplier, SupplierOutDto.class);
    }

    public SupplierOutDto updateSupplier(long supplierId, SupplierInDto supplierInDto)
            throws SupplierNotFoundException, ConflictException {
        Supplier supplier = supplierRepository.findById(supplierId)
                .orElseThrow(SupplierNotFoundException::new);

        if (supplierRepository.existsBySupplierCodeAndIdNot(supplierInDto.getSupplierCode(), supplierId)) {
            throw new ConflictException("A supplier with that code already exists");
        }

        modelMapper.map(supplierInDto, supplier);
        Supplier updatedSupplier = supplierRepository.save(supplier);

        return modelMapper.map(updatedSupplier, SupplierOutDto.class);
    }

    public SupplierOutDto patchSupplier(long supplierId, SupplierPatchDto supplierPatchDto)
            throws SupplierNotFoundException, ConflictException {
        Supplier supplier = supplierRepository.findById(supplierId)
                .orElseThrow(SupplierNotFoundException::new);

        if (supplierPatchDto.getSupplierCode() != null
                && supplierRepository.existsBySupplierCodeAndIdNot(supplierPatchDto.getSupplierCode(), supplierId)) {
            throw new ConflictException("A supplier with that code already exists");
        }

        modelMapper.map(supplierPatchDto, supplier);
        Supplier patchedSupplier = supplierRepository.save(supplier);

        return modelMapper.map(patchedSupplier, SupplierOutDto.class);
    }

    public void deleteSupplier(long supplierId) throws SupplierNotFoundException, ConflictException {
        Supplier supplier = supplierRepository.findById(supplierId)
                .orElseThrow(SupplierNotFoundException::new);
        if (productRepository.existsBySupplierId(supplierId)) {
            throw new ConflictException("The supplier has products and cannot be deleted");
        }
        supplierRepository.delete(supplier);
    }
}
