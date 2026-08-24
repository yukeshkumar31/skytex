package com.skytex.repository;

import com.skytex.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    List<Employee> findAllByOrderByNameAsc();

    List<Employee> findByActiveTrueOrderByNameAsc();

    List<Employee> findByRoleOrderByNameAsc(String role);
}
