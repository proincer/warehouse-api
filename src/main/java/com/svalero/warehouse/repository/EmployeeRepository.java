package com.svalero.warehouse.repository;

import com.svalero.warehouse.domain.Employee;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeeRepository extends CrudRepository<Employee, Long> {

    List<Employee> findAll();
    boolean existsByDni(String dni);
    boolean existsByDniAndIdNot(String dni, Long id);

    @Query("SELECT e FROM employee e WHERE " +
            "(:name IS NULL OR e.name LIKE CONCAT('%', :name, '%')) AND " +
            "(:position IS NULL OR e.position LIKE CONCAT('%', :position, '%')) AND " +
            "(:active IS NULL OR e.active = :active)")
    List<Employee> findByFilters(@Param("name") String name,
                                 @Param("position") String position,
                                 @Param("active") Boolean active);
}
