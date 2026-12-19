package com.svalero.warehouse.controller;

import com.svalero.warehouse.dto.ProductInDto;
import com.svalero.warehouse.dto.ProductOutDto;
import com.svalero.warehouse.dto.ProductPatchDto;
import com.svalero.warehouse.exception.*;
import com.svalero.warehouse.service.ProductService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ProductController {

    private final Logger logger = LoggerFactory.getLogger(ProductController.class);

    @Autowired
    private ProductService productService;

    @GetMapping("/products")
    public ResponseEntity<List<ProductOutDto>> getProducts(@RequestParam(required = false) String description,
                                                           @RequestParam(required = false) Long categoryId,
                                                           @RequestParam(required = false) Boolean active) {
        logger.info("GET /products (description={}, categoryId={}, active={})", description, categoryId, active);
        List<ProductOutDto> products = productService.getProducts(description, categoryId, active);
        return new ResponseEntity<>(products, HttpStatus.OK);
    }

    @GetMapping("/products/low-stock")
    public ResponseEntity<List<ProductOutDto>> getLowStockProducts() {
        logger.info("GET /products/low-stock");
        List<ProductOutDto> products = productService.getLowStockProducts();
        return new ResponseEntity<>(products, HttpStatus.OK);
    }

    @GetMapping("/products/{productId}")
    public ResponseEntity<ProductOutDto> getProduct(@PathVariable long productId) throws ProductNotFoundException {
        logger.info("GET /products/{}", productId);
        ProductOutDto product = productService.getProduct(productId);
        return new ResponseEntity<>(product, HttpStatus.OK);
    }

    @PostMapping("/products")
    public ResponseEntity<ProductOutDto> addProduct(@Valid @RequestBody ProductInDto productInDto)
            throws ConflictException, CategoryNotFoundException, SupplierNotFoundException, LocationNotFoundException {
        logger.info("POST /products (materialCode={})", productInDto.getMaterialCode());
        ProductOutDto newProduct = productService.addProduct(productInDto);
        return new ResponseEntity<>(newProduct, HttpStatus.CREATED);
    }

    @PutMapping("/products/{productId}")
    public ResponseEntity<ProductOutDto> updateProduct(@PathVariable long productId,
                                                       @Valid @RequestBody ProductInDto productInDto)
            throws ProductNotFoundException, ConflictException, CategoryNotFoundException,
            SupplierNotFoundException, LocationNotFoundException {
        logger.info("PUT /products/{}", productId);
        ProductOutDto updatedProduct = productService.updateProduct(productId, productInDto);
        return new ResponseEntity<>(updatedProduct, HttpStatus.OK);
    }

    @PatchMapping("/products/{productId}")
    public ResponseEntity<ProductOutDto> patchProduct(@PathVariable long productId,
            @Valid @RequestBody ProductPatchDto productPatchDto)
            throws ProductNotFoundException, ConflictException, CategoryNotFoundException,
            SupplierNotFoundException, LocationNotFoundException {
        logger.info("PATCH /products/{} ({})", productId, productPatchDto);
        ProductOutDto patchedProduct = productService.patchProduct(productId, productPatchDto);
        return new ResponseEntity<>(patchedProduct, HttpStatus.OK);
    }

    @DeleteMapping("/products/{productId}")
    public ResponseEntity<Void> deleteProduct(@PathVariable long productId)
            throws ProductNotFoundException, ConflictException {
        logger.info("DELETE /products/{}", productId);
        productService.deleteProduct(productId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
