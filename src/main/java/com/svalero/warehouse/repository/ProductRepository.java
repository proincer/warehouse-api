package com.svalero.warehouse.repository;

import com.svalero.warehouse.domain.Product;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends CrudRepository<Product, Long> {

    List<Product> findAll();
    Optional<Product> findByMaterialCode(long materialCode);
    boolean existsByMaterialCode(long materialCode);
    boolean existsByMaterialCodeAndIdNot(long materialCode, Long id);
    boolean existsByCategoryId(Long categoryId);
    boolean existsBySupplierId(Long supplierId);
    boolean existsByLocationId(Long locationId);

    // Endpoint con JPQL: productos activos cuyo stock está por debajo del stock mínimo
    @Query("SELECT p FROM product p WHERE p.active = true AND p.stock < p.minStock ORDER BY p.stock ASC")
    List<Product> findLowStock();

    @Query("SELECT p FROM product p WHERE " +
            "(:description IS NULL OR p.description LIKE CONCAT('%', :description, '%')) AND " +
            "(:categoryId IS NULL OR p.category.id = :categoryId) AND " +
            "(:active IS NULL OR p.active = :active)")
    List<Product> findByFilters(@Param("description") String description,
                                @Param("categoryId") Long categoryId,
                                @Param("active") Boolean active);
}
