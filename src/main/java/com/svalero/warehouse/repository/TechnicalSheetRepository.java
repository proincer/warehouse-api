package com.svalero.warehouse.repository;

import com.svalero.warehouse.domain.TechnicalSheet;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TechnicalSheetRepository extends CrudRepository<TechnicalSheet, Long> {

    List<TechnicalSheet> findAll();
    Optional<TechnicalSheet> findByProductId(Long productId);
    boolean existsByProductId(Long productId);
    boolean existsByProductIdAndIdNot(Long productId, Long id);

    @Query("SELECT t FROM technicalSheet t WHERE " +
            "(:fragile IS NULL OR t.fragile = :fragile) AND " +
            "(:material IS NULL OR t.material LIKE CONCAT('%', :material, '%')) AND " +
            "(:color IS NULL OR t.color LIKE CONCAT('%', :color, '%'))")
    List<TechnicalSheet> findByFilters(@Param("fragile") Boolean fragile,
                                       @Param("material") String material,
                                       @Param("color") String color);
}
