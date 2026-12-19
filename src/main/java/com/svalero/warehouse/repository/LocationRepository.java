package com.svalero.warehouse.repository;

import com.svalero.warehouse.domain.Location;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LocationRepository extends CrudRepository<Location, Long> {

    List<Location> findAll();
    boolean existsByCode(String code);
    boolean existsByCodeAndIdNot(String code, Long id);

    @Query("SELECT l FROM location l WHERE " +
            "(:aisle IS NULL OR l.aisle = :aisle) AND " +
            "(:shelf IS NULL OR l.shelf = :shelf) AND " +
            "(:available IS NULL OR l.available = :available)")
    List<Location> findByFilters(@Param("aisle") Integer aisle,
                                 @Param("shelf") Integer shelf,
                                 @Param("available") Boolean available);
}
