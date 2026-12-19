package com.svalero.warehouse.repository;

import com.svalero.warehouse.domain.Supplier;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SupplierRepository extends CrudRepository<Supplier, Long> {

    List<Supplier> findAll();
    boolean existsBySupplierCode(String supplierCode);
    boolean existsBySupplierCodeAndIdNot(String supplierCode, Long id);

    @Query("SELECT s FROM supplier s WHERE " +
            "(:name IS NULL OR s.name LIKE CONCAT('%', :name, '%')) AND " +
            "(:active IS NULL OR s.active = :active) AND " +
            "(:maxDeliveryDays IS NULL OR s.deliveryDays <= :maxDeliveryDays)")
    List<Supplier> findByFilters(@Param("name") String name,
                                 @Param("active") Boolean active,
                                 @Param("maxDeliveryDays") Integer maxDeliveryDays);
}
