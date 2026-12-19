package com.svalero.warehouse.repository;

import com.svalero.warehouse.domain.Movement;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MovementRepository extends CrudRepository<Movement, Long> {

    List<Movement> findAll();
    boolean existsByProductId(Long productId);
    boolean existsByEmployeeId(Long employeeId);

    // Endpoint con JPQL y parámetros: movimientos entre dos fechas, del más antiguo al más reciente
    @Query("SELECT m FROM movement m WHERE m.date BETWEEN :start AND :end ORDER BY m.date ASC")
    List<Movement> findBetweenDates(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT m FROM movement m WHERE " +
            "(:type IS NULL OR m.type = :type) AND " +
            "(:materialCode IS NULL OR m.product.materialCode = :materialCode) AND " +
            "(:employeeId IS NULL OR m.employee.id = :employeeId)")
    List<Movement> findByFilters(@Param("type") String type,
                                 @Param("materialCode") Long materialCode,
                                 @Param("employeeId") Long employeeId);
}
