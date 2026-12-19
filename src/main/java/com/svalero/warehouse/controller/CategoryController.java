package com.svalero.warehouse.controller;

import com.svalero.warehouse.dto.CategoryInDto;
import com.svalero.warehouse.dto.CategoryOutDto;
import com.svalero.warehouse.dto.CategoryPatchDto;
import com.svalero.warehouse.dto.CategoryStockSummaryDto;
import com.svalero.warehouse.exception.CategoryNotFoundException;
import com.svalero.warehouse.exception.ConflictException;
import com.svalero.warehouse.service.CategoryService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class CategoryController {

    private final Logger logger = LoggerFactory.getLogger(CategoryController.class);

    @Autowired
    private CategoryService categoryService;

    @GetMapping("/categories")
    public ResponseEntity<List<CategoryOutDto>> getCategories(@RequestParam(required = false) String name,
                                                              @RequestParam(required = false) Boolean active,
                                                              @RequestParam(required = false) Integer priority) {
        logger.info("GET /categories (name={}, active={}, priority={})", name, active, priority);
        List<CategoryOutDto> categories = categoryService.getCategories(name, active, priority);
        return new ResponseEntity<>(categories, HttpStatus.OK);
    }

    @GetMapping("/categories/stock-summary")
    public ResponseEntity<List<CategoryStockSummaryDto>> getStockSummary() {
        logger.info("GET /categories/stock-summary");
        List<CategoryStockSummaryDto> summary = categoryService.getStockSummary();
        return new ResponseEntity<>(summary, HttpStatus.OK);
    }

    @GetMapping("/categories/{categoryId}")
    public ResponseEntity<CategoryOutDto> getCategory(@PathVariable long categoryId) throws CategoryNotFoundException {
        logger.info("GET /categories/{}", categoryId);
        CategoryOutDto category = categoryService.getCategory(categoryId);
        return new ResponseEntity<>(category, HttpStatus.OK);
    }

    @PostMapping("/categories")
    public ResponseEntity<CategoryOutDto> addCategory(@Valid @RequestBody CategoryInDto categoryInDto)
            throws ConflictException {
        logger.info("POST /categories (name={})", categoryInDto.getName());
        CategoryOutDto newCategory = categoryService.addCategory(categoryInDto);
        return new ResponseEntity<>(newCategory, HttpStatus.CREATED);
    }

    @PutMapping("/categories/{categoryId}")
    public ResponseEntity<CategoryOutDto> updateCategory(@PathVariable long categoryId,
                                                         @Valid @RequestBody CategoryInDto categoryInDto)
            throws CategoryNotFoundException, ConflictException {
        logger.info("PUT /categories/{}", categoryId);
        CategoryOutDto updatedCategory = categoryService.updateCategory(categoryId, categoryInDto);
        return new ResponseEntity<>(updatedCategory, HttpStatus.OK);
    }

    @PatchMapping("/categories/{categoryId}")
    public ResponseEntity<CategoryOutDto> patchCategory(@PathVariable long categoryId,
                                                        @Valid @RequestBody CategoryPatchDto categoryPatchDto)
            throws CategoryNotFoundException, ConflictException {
        logger.info("PATCH /categories/{} ({})", categoryId, categoryPatchDto);
        CategoryOutDto patchedCategory = categoryService.patchCategory(categoryId, categoryPatchDto);
        return new ResponseEntity<>(patchedCategory, HttpStatus.OK);
    }

    @DeleteMapping("/categories/{categoryId}")
    public ResponseEntity<Void> deleteCategory(@PathVariable long categoryId)
            throws CategoryNotFoundException, ConflictException {
        logger.info("DELETE /categories/{}", categoryId);
        categoryService.deleteCategory(categoryId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
