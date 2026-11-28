package com.example.EmployeeManagement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.EmployeeManagement.entity.Employee;

@Repository 
public interface EmployeeRepository extends JpaRepository<Employee, Integer> {
    
    // Derived query methods based on relationship properties
    List<Employee> findByDepartmentName(String department);

    List<Employee> findByNameContaining(String name);

    List<Employee> findByDepartmentNameAndSalary(String department, Double salary);

    // JPQL query methods

    @Query(
        "SELECT e FROM Employee e " + 
        "WHERE e.department.name = :department"
    )
    List<Employee> getEmployeesByDepartment(@Param ("department") String department);

    @Query(
        "SELECT e FROM Employee e WHERE e.salary > :salary "
    )
    List<Employee> getEmployeesSalaryGreaterThan(@Param("salary") Double salary);


    //Native query methods
    @Query(
        value = "SELECT e.* FROM employee e WHERE e.salary < :salary",
        nativeQuery = true
    )
    List<Employee> getEmployeesSalaryLessThan(@Param("salary") Double salary);

    @Query(
        value = "SELECT e.* FROM employee e JOIN department d ON d.id = e.department_id " +
                "WHERE d.name = :department AND e.salary > :salary",
        nativeQuery = true
    )
    List<Employee> getEmployeesByDepartmentAndSalary(@Param("department") String department, @Param("salary") Double salary);

}

