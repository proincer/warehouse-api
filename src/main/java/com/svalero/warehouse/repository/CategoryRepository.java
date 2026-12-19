package com.svalero.warehouse.repository;

import com.svalero.warehouse.domain.Category;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends CrudRepository<Category, Long> {

    List<Category> findAll();
    boolean existsByName(String name);
    boolean existsByNameAndIdNot(String name, Long id);

    // Endpoint con SQL nativo: por cada categoría, número de productos activos, unidades en stock y valor del stock.
    // Usa nombres de TABLAS y COLUMNAS (categories, products, category_id...), no de entidades.
    // LEFT JOIN para que también salgan las categorías sin productos (con 0)
    @Query(value = "SELECT c.id, c.name, COUNT(p.id), COALESCE(SUM(p.stock), 0), COALESCE(SUM(p.stock * p.price), 0) AS stock_value " +
            "FROM categories c " +
            "LEFT JOIN products p ON p.category_id = c.id AND p.active = true " +
            "GROUP BY c.id, c.name " +
            "ORDER BY stock_value DESC", nativeQuery = true)
    List<Object[]> getStockSummary();

    @Query("SELECT c FROM category c WHERE " +
            "(:name IS NULL OR c.name LIKE CONCAT('%', :name, '%')) AND " +
            "(:active IS NULL OR c.active = :active) AND " +
            "(:priority IS NULL OR c.priority = :priority)")
    List<Category> findByFilters(@Param("name") String name,
                                 @Param("active") Boolean active,
                                 @Param("priority") Integer priority);
}
