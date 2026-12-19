package com.svalero.warehouse.service;

import com.svalero.warehouse.domain.Product;
import com.svalero.warehouse.domain.TechnicalSheet;
import com.svalero.warehouse.dto.TechnicalSheetInDto;
import com.svalero.warehouse.dto.TechnicalSheetOutDto;
import com.svalero.warehouse.dto.TechnicalSheetPatchDto;
import com.svalero.warehouse.exception.ConflictException;
import com.svalero.warehouse.exception.ProductNotFoundException;
import com.svalero.warehouse.exception.TechnicalSheetNotFoundException;
import com.svalero.warehouse.repository.ProductRepository;
import com.svalero.warehouse.repository.TechnicalSheetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class TechnicalSheetService {

    @Autowired
    private TechnicalSheetRepository technicalSheetRepository;
    @Autowired
    private ProductRepository productRepository;

    public List<TechnicalSheetOutDto> getTechnicalSheets(Boolean fragile, String material, String color) {
        List<TechnicalSheet> technicalSheets = technicalSheetRepository.findByFilters(fragile, material, color);
        return technicalSheets.stream()
                .map(this::toOutDto)
                .toList();
    }

    public TechnicalSheetOutDto getTechnicalSheet(long technicalSheetId) throws TechnicalSheetNotFoundException {
        TechnicalSheet technicalSheet = technicalSheetRepository.findById(technicalSheetId)
                .orElseThrow(TechnicalSheetNotFoundException::new);
        return toOutDto(technicalSheet);
    }

    public TechnicalSheetOutDto addTechnicalSheet(TechnicalSheetInDto technicalSheetInDto)
            throws ProductNotFoundException, ConflictException {
        Product product = productRepository.findById(technicalSheetInDto.getProductId())
                .orElseThrow(ProductNotFoundException::new);
        if (technicalSheetRepository.existsByProductId(product.getId())) {
            throw new ConflictException("The product already has a technical sheet");
        }

        TechnicalSheet technicalSheet = new TechnicalSheet();
        copyFields(technicalSheetInDto, technicalSheet);
        technicalSheet.setProduct(product);
        if (technicalSheet.getRevisionDate() == null) {
            technicalSheet.setRevisionDate(LocalDate.now());
        }
        TechnicalSheet newTechnicalSheet = technicalSheetRepository.save(technicalSheet);

        return toOutDto(newTechnicalSheet);
    }

    public TechnicalSheetOutDto updateTechnicalSheet(long technicalSheetId, TechnicalSheetInDto technicalSheetInDto)
            throws TechnicalSheetNotFoundException, ProductNotFoundException, ConflictException {
        TechnicalSheet technicalSheet = technicalSheetRepository.findById(technicalSheetId)
                .orElseThrow(TechnicalSheetNotFoundException::new);
        Product product = productRepository.findById(technicalSheetInDto.getProductId())
                .orElseThrow(ProductNotFoundException::new);
        if (technicalSheetRepository.existsByProductIdAndIdNot(product.getId(), technicalSheetId)) {
            throw new ConflictException("The product already has a technical sheet");
        }

        copyFields(technicalSheetInDto, technicalSheet);
        technicalSheet.setProduct(product);
        TechnicalSheet updatedTechnicalSheet = technicalSheetRepository.save(technicalSheet);

        return toOutDto(updatedTechnicalSheet);
    }

    public TechnicalSheetOutDto patchTechnicalSheet(long technicalSheetId, TechnicalSheetPatchDto technicalSheetPatchDto)
            throws TechnicalSheetNotFoundException, ProductNotFoundException, ConflictException {
        TechnicalSheet technicalSheet = technicalSheetRepository.findById(technicalSheetId)
                .orElseThrow(TechnicalSheetNotFoundException::new);

        if (technicalSheetPatchDto.getProductId() != null) {
            Product product = productRepository.findById(technicalSheetPatchDto.getProductId())
                    .orElseThrow(ProductNotFoundException::new);
            if (technicalSheetRepository.existsByProductIdAndIdNot(product.getId(), technicalSheetId)) {
                throw new ConflictException("The product already has a technical sheet");
            }
            technicalSheet.setProduct(product);
        }

        // Solo se cambian los campos que vienen en el JSON (los que no son null)
        if (technicalSheetPatchDto.getLengthCm() != null) technicalSheet.setLengthCm(technicalSheetPatchDto.getLengthCm());
        if (technicalSheetPatchDto.getWidthCm() != null) technicalSheet.setWidthCm(technicalSheetPatchDto.getWidthCm());
        if (technicalSheetPatchDto.getHeightCm() != null) technicalSheet.setHeightCm(technicalSheetPatchDto.getHeightCm());
        if (technicalSheetPatchDto.getWeightKg() != null) technicalSheet.setWeightKg(technicalSheetPatchDto.getWeightKg());
        if (technicalSheetPatchDto.getColor() != null) technicalSheet.setColor(technicalSheetPatchDto.getColor());
        if (technicalSheetPatchDto.getMaterial() != null) technicalSheet.setMaterial(technicalSheetPatchDto.getMaterial());
        if (technicalSheetPatchDto.getFragile() != null) technicalSheet.setFragile(technicalSheetPatchDto.getFragile());
        if (technicalSheetPatchDto.getMaxStackable() != null) technicalSheet.setMaxStackable(technicalSheetPatchDto.getMaxStackable());
        if (technicalSheetPatchDto.getRevisionDate() != null) technicalSheet.setRevisionDate(technicalSheetPatchDto.getRevisionDate());
        TechnicalSheet patchedTechnicalSheet = technicalSheetRepository.save(technicalSheet);

        return toOutDto(patchedTechnicalSheet);
    }

    public void deleteTechnicalSheet(long technicalSheetId) throws TechnicalSheetNotFoundException {
        TechnicalSheet technicalSheet = technicalSheetRepository.findById(technicalSheetId)
                .orElseThrow(TechnicalSheetNotFoundException::new);
        technicalSheetRepository.delete(technicalSheet);
    }

    // Copia los datos del DTO en la entidad (los opcionales que llegan a null no se tocan)
    private void copyFields(TechnicalSheetInDto technicalSheetInDto, TechnicalSheet technicalSheet) {
        technicalSheet.setLengthCm(technicalSheetInDto.getLengthCm());
        technicalSheet.setWidthCm(technicalSheetInDto.getWidthCm());
        technicalSheet.setHeightCm(technicalSheetInDto.getHeightCm());
        technicalSheet.setWeightKg(technicalSheetInDto.getWeightKg());
        if (technicalSheetInDto.getColor() != null) technicalSheet.setColor(technicalSheetInDto.getColor());
        if (technicalSheetInDto.getMaterial() != null) technicalSheet.setMaterial(technicalSheetInDto.getMaterial());
        if (technicalSheetInDto.getFragile() != null) technicalSheet.setFragile(technicalSheetInDto.getFragile());
        if (technicalSheetInDto.getMaxStackable() != null) technicalSheet.setMaxStackable(technicalSheetInDto.getMaxStackable());
        if (technicalSheetInDto.getRevisionDate() != null) technicalSheet.setRevisionDate(technicalSheetInDto.getRevisionDate());
    }

    private TechnicalSheetOutDto toOutDto(TechnicalSheet technicalSheet) {
        TechnicalSheetOutDto technicalSheetOutDto = new TechnicalSheetOutDto();
        technicalSheetOutDto.setId(technicalSheet.getId());
        technicalSheetOutDto.setLengthCm(technicalSheet.getLengthCm());
        technicalSheetOutDto.setWidthCm(technicalSheet.getWidthCm());
        technicalSheetOutDto.setHeightCm(technicalSheet.getHeightCm());
        technicalSheetOutDto.setWeightKg(technicalSheet.getWeightKg());
        technicalSheetOutDto.setColor(technicalSheet.getColor());
        technicalSheetOutDto.setMaterial(technicalSheet.getMaterial());
        technicalSheetOutDto.setFragile(technicalSheet.isFragile());
        technicalSheetOutDto.setMaxStackable(technicalSheet.getMaxStackable());
        technicalSheetOutDto.setRevisionDate(technicalSheet.getRevisionDate());
        technicalSheetOutDto.setProductId(technicalSheet.getProduct().getId());
        technicalSheetOutDto.setMaterialCode(technicalSheet.getProduct().getMaterialCode());
        technicalSheetOutDto.setProductDescription(technicalSheet.getProduct().getDescription());
        return technicalSheetOutDto;
    }
}
