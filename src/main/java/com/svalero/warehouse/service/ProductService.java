package com.svalero.warehouse.service;

import com.svalero.warehouse.domain.Category;
import com.svalero.warehouse.domain.Location;
import com.svalero.warehouse.domain.Product;
import com.svalero.warehouse.domain.Supplier;
import com.svalero.warehouse.dto.ProductInDto;
import com.svalero.warehouse.dto.ProductOutDto;
import com.svalero.warehouse.dto.ProductPatchDto;
import com.svalero.warehouse.exception.*;
import com.svalero.warehouse.repository.CategoryRepository;
import com.svalero.warehouse.repository.LocationRepository;
import com.svalero.warehouse.repository.MovementRepository;
import com.svalero.warehouse.repository.ProductRepository;
import com.svalero.warehouse.repository.SupplierRepository;
import com.svalero.warehouse.repository.TechnicalSheetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private SupplierRepository supplierRepository;
    @Autowired
    private LocationRepository locationRepository;
    @Autowired
    private TechnicalSheetRepository technicalSheetRepository;
    @Autowired
    private MovementRepository movementRepository;

    public List<ProductOutDto> getLowStockProducts() {
        List<Product> products = productRepository.findLowStock();
        return products.stream()
                .map(this::toOutDto)
                .toList();
    }

    public List<ProductOutDto> getProducts(String description, Long categoryId, Boolean active) {
        List<Product> products = productRepository.findByFilters(description, categoryId, active);
        return products.stream()
                .map(this::toOutDto)
                .toList();
    }

    public ProductOutDto getProduct(long productId) throws ProductNotFoundException {
        Product product = productRepository.findById(productId)
                .orElseThrow(ProductNotFoundException::new);
        return toOutDto(product);
    }

    public ProductOutDto addProduct(ProductInDto productInDto)
            throws ConflictException, CategoryNotFoundException, SupplierNotFoundException, LocationNotFoundException {
        if (productRepository.existsByMaterialCode(productInDto.getMaterialCode())) {
            throw new ConflictException("A product with that material code already exists");
        }

        Product product = new Product();
        copyFields(productInDto, product);
        product.setRegistrationDate(LocalDate.now());
        Product newProduct = productRepository.save(product);

        return toOutDto(newProduct);
    }

    public ProductOutDto updateProduct(long productId, ProductInDto productInDto)
            throws ProductNotFoundException, ConflictException, CategoryNotFoundException,
            SupplierNotFoundException, LocationNotFoundException {
        Product product = productRepository.findById(productId)
                .orElseThrow(ProductNotFoundException::new);

        if (productRepository.existsByMaterialCodeAndIdNot(productInDto.getMaterialCode(), productId)) {
            throw new ConflictException("A product with that material code already exists");
        }

        copyFields(productInDto, product);
        Product updatedProduct = productRepository.save(product);

        return toOutDto(updatedProduct);
    }

    public ProductOutDto patchProduct(long productId, ProductPatchDto productPatchDto)
            throws ProductNotFoundException, ConflictException, CategoryNotFoundException,
            SupplierNotFoundException, LocationNotFoundException {
        Product product = productRepository.findById(productId)
                .orElseThrow(ProductNotFoundException::new);

        if (productPatchDto.getMaterialCode() != null
                && productRepository.existsByMaterialCodeAndIdNot(productPatchDto.getMaterialCode(), productId)) {
            throw new ConflictException("A product with that material code already exists");
        }

        // Solo se cambian los campos que vienen en el JSON (los que no son null)
        if (productPatchDto.getMaterialCode() != null) product.setMaterialCode(productPatchDto.getMaterialCode());
        if (productPatchDto.getDescription() != null) product.setDescription(productPatchDto.getDescription());
        if (productPatchDto.getUnitOfMeasure() != null) product.setUnitOfMeasure(productPatchDto.getUnitOfMeasure());
        if (productPatchDto.getPrice() != null) product.setPrice(productPatchDto.getPrice());
        if (productPatchDto.getStock() != null) product.setStock(productPatchDto.getStock());
        if (productPatchDto.getMinStock() != null) product.setMinStock(productPatchDto.getMinStock());
        if (productPatchDto.getActive() != null) product.setActive(productPatchDto.getActive());
        if (productPatchDto.getCategoryId() != null) {
            product.setCategory(categoryRepository.findById(productPatchDto.getCategoryId())
                    .orElseThrow(CategoryNotFoundException::new));
        }
        if (productPatchDto.getSupplierId() != null) {
            product.setSupplier(supplierRepository.findById(productPatchDto.getSupplierId())
                    .orElseThrow(SupplierNotFoundException::new));
        }
        if (productPatchDto.getLocationId() != null) {
            product.setLocation(locationRepository.findById(productPatchDto.getLocationId())
                    .orElseThrow(LocationNotFoundException::new));
        }
        Product patchedProduct = productRepository.save(product);

        return toOutDto(patchedProduct);
    }

    @Transactional
    public void deleteProduct(long productId) throws ProductNotFoundException, ConflictException {
        Product product = productRepository.findById(productId)
                .orElseThrow(ProductNotFoundException::new);
        if (movementRepository.existsByProductId(productId)) {
            throw new ConflictException("The product has movements and cannot be deleted");
        }
        // Su ficha técnica no tiene sentido sin el producto: se borra con él
        technicalSheetRepository.findByProductId(productId)
                .ifPresent(technicalSheet -> technicalSheetRepository.delete(technicalSheet));
        productRepository.delete(product);
    }

    // Copia los datos del DTO en la entidad. Los campos opcionales que llegan a null no se tocan
    // y las relaciones se buscan por su id (404 si no existen)
    private void copyFields(ProductInDto productInDto, Product product)
            throws CategoryNotFoundException, SupplierNotFoundException, LocationNotFoundException {
        Category category = categoryRepository.findById(productInDto.getCategoryId())
                .orElseThrow(CategoryNotFoundException::new);
        Supplier supplier = supplierRepository.findById(productInDto.getSupplierId())
                .orElseThrow(SupplierNotFoundException::new);
        Location location = locationRepository.findById(productInDto.getLocationId())
                .orElseThrow(LocationNotFoundException::new);

        product.setMaterialCode(productInDto.getMaterialCode());
        product.setDescription(productInDto.getDescription());
        if (productInDto.getUnitOfMeasure() != null) product.setUnitOfMeasure(productInDto.getUnitOfMeasure());
        if (productInDto.getPrice() != null) product.setPrice(productInDto.getPrice());
        if (productInDto.getStock() != null) product.setStock(productInDto.getStock());
        if (productInDto.getMinStock() != null) product.setMinStock(productInDto.getMinStock());
        if (productInDto.getActive() != null) product.setActive(productInDto.getActive());
        product.setCategory(category);
        product.setSupplier(supplier);
        product.setLocation(location);
    }

    // Convierte la entidad en el DTO de salida: un JSON "plano" con los datos básicos de sus relaciones
    private ProductOutDto toOutDto(Product product) {
        ProductOutDto productOutDto = new ProductOutDto();
        productOutDto.setId(product.getId());
        productOutDto.setMaterialCode(product.getMaterialCode());
        productOutDto.setDescription(product.getDescription());
        productOutDto.setUnitOfMeasure(product.getUnitOfMeasure());
        productOutDto.setPrice(product.getPrice());
        productOutDto.setStock(product.getStock());
        productOutDto.setMinStock(product.getMinStock());
        productOutDto.setActive(product.isActive());
        productOutDto.setRegistrationDate(product.getRegistrationDate());
        productOutDto.setCategoryId(product.getCategory().getId());
        productOutDto.setCategoryName(product.getCategory().getName());
        productOutDto.setSupplierId(product.getSupplier().getId());
        productOutDto.setSupplierName(product.getSupplier().getName());
        productOutDto.setLocationId(product.getLocation().getId());
        productOutDto.setLocationCode(product.getLocation().getCode());
        return productOutDto;
    }
}
