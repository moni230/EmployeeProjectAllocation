package com.example.employeemanager.repository;

import com.example.employeemanager.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    Optional<Employee> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    @Query("select e from Employee e where not exists " +
            "(select a.id from ProjectAssignment a where a.employee = e) order by lower(e.name)")
    List<Employee> findAllUnassigned();

    List<Employee> findAllByOrderByNameAsc();
}

