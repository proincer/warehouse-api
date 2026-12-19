package com.svalero.warehouse.repository;

import com.svalero.warehouse.domain.Movement;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovementRepository extends CrudRepository<Movement, Long> {

    List<Movement> findAll();
    boolean existsByProductId(Long productId);
    boolean existsByEmployeeId(Long employeeId);

    @Query("SELECT m FROM movement m WHERE " +
            "(:type IS NULL OR m.type = :type) AND " +
            "(:materialCode IS NULL OR m.product.materialCode = :materialCode) AND " +
            "(:employeeId IS NULL OR m.employee.id = :employeeId)")
    List<Movement> findByFilters(@Param("type") String type,
                                 @Param("materialCode") Long materialCode,
                                 @Param("employeeId") Long employeeId);
}
