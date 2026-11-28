package com.example.EmployeeManagement.controller;

import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.EmployeeManagement.dto.EmployeeRequestDto;
import com.example.EmployeeManagement.dto.EmployeeResponseDto;
import com.example.EmployeeManagement.repository.EmployeeRepository;
import com.example.EmployeeManagement.service.EmployeeService;

import jakarta.validation.Valid;

@RestController 
@RequestMapping("/api")
public class EmployeeController {

    private final EmployeeService employeeService;
    private static final Set<String> ALLOWED_SORT_FIELDS =
            Set.of("id", "name", "email", "salary");

    public EmployeeController(EmployeeService employeeService){
        this.employeeService = employeeService;
    }

    // @GetMapping ("/employees")
    // public ResponseEntity<List<EmployeeResponseDto>> getAllEmployees(){
    //     return ResponseEntity.ok(employeeService.getAllEmployees());
    // }

    @GetMapping("/employees")
    public ResponseEntity<Page<EmployeeResponseDto>> getAllEmployees(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        if (!ALLOWED_SORT_FIELDS.contains(sortBy) ||
                (!direction.equalsIgnoreCase("asc") && !direction.equalsIgnoreCase("desc"))) {
            throw new IllegalArgumentException("Invalid pagination or sorting parameters");
        }
        return ResponseEntity.ok(employeeService.getAllEmployees(page, size, sortBy, direction));
    }

    @GetMapping("/employees/{id}")
    public ResponseEntity<EmployeeResponseDto> getEmployeeById(@PathVariable Integer id) {
        return ResponseEntity.ok(employeeService.getEmployeeById(id));    
    }

    @PostMapping("/employees")
    public ResponseEntity<EmployeeResponseDto> createEmployee(@RequestBody @Valid EmployeeRequestDto employee) {
        return  ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(employeeService.createEmployee(employee));
    }

    @PutMapping("/employees/{id}")
    public ResponseEntity<EmployeeResponseDto> updateEmployee(@PathVariable Integer id, @RequestBody @Valid EmployeeRequestDto employeeDetails) {
        EmployeeResponseDto updatedEmployee = employeeService.updateEmployee(id, employeeDetails);
        return ResponseEntity.ok(updatedEmployee);
    }

    @DeleteMapping("/employees/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Integer id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/employees/department/{department}")
    public ResponseEntity<List<EmployeeResponseDto>> getEmployeesByDepartment(@PathVariable String department){
        List<EmployeeResponseDto> employees =  employeeService.getEmployeesByDepartment(department);
        return ResponseEntity.ok(employees);
    }

    @GetMapping("/employees/search")
    public ResponseEntity<List<EmployeeResponseDto>> getEmployeesByName(@RequestParam String name){
        List<EmployeeResponseDto> employees = employeeService.getEmployeesByName(name);
        return ResponseEntity.ok(employees);
    }

    @GetMapping("/employees/filter")
    public ResponseEntity<List<EmployeeResponseDto>> getEmployeesByDepartmentAndSalary(@RequestParam String department, @RequestParam Double salary){
        List<EmployeeResponseDto>  employees = employeeService.getEmployeesByDepartmentAndSalary(department, salary);
        return ResponseEntity.ok(employees);
    }
}
