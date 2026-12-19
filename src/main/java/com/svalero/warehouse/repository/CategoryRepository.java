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

    @Query("SELECT c FROM category c WHERE " +
            "(:name IS NULL OR c.name LIKE CONCAT('%', :name, '%')) AND " +
            "(:active IS NULL OR c.active = :active) AND " +
            "(:priority IS NULL OR c.priority = :priority)")
    List<Category> findByFilters(@Param("name") String name,
                                 @Param("active") Boolean active,
                                 @Param("priority") Integer priority);
}
