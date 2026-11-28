package com.example.EmployeeManagement.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.EmployeeManagement.dto.EmployeeRequestDto;
import com.example.EmployeeManagement.dto.EmployeeResponseDto;
import com.example.EmployeeManagement.entity.Department;
import com.example.EmployeeManagement.entity.Employee;
import com.example.EmployeeManagement.repository.EmployeeRepository;
import com.example.EmployeeManagement.exceptions.ResourceNotFoundException;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentService departmentService;

    public EmployeeService(EmployeeRepository employeeRepository, DepartmentService departmentService) {
        this.employeeRepository = employeeRepository;
        this.departmentService = departmentService;
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponseDto> getAllEmployees() {
        return employeeRepository.findAll().stream()
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<EmployeeResponseDto> getAllEmployees(int page, int size, String sortBy, String direction) {
        if (page < 0 || size <= 0) {
            throw new IllegalArgumentException("Page must be zero or greater and size must be greater than zero");
        }

        Sort sort = "desc".equalsIgnoreCase(direction)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Page<Employee> employeePage = employeeRepository.findAll(PageRequest.of(page, size, sort));
        return employeePage.map(this::mapToResponseDto);
    }

    @Transactional(readOnly = true)
    public EmployeeResponseDto getEmployeeById(Integer id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        return mapToResponseDto(employee);
    }

    @Transactional
    public EmployeeResponseDto createEmployee(EmployeeRequestDto employeeDto) {
        Employee employee = new Employee();
        Department department = departmentService.getDepartmentById(employeeDto.getDepartmentId());
        employee.setName(employeeDto.getName());
        employee.setEmail(employeeDto.getEmail());
        employee.setDepartment(department);
        employee.setSalary(employeeDto.getSalary());
        Employee savedEmployee = employeeRepository.save(employee);
       return mapToResponseDto(savedEmployee);
    }

    @Transactional
    public EmployeeResponseDto updateEmployee(Integer id, EmployeeRequestDto employeeDetails) {
        Employee employee = employeeRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
        Department department = departmentService.getDepartmentById(employeeDetails.getDepartmentId());
        employee.setName(employeeDetails.getName());
        employee.setEmail(employeeDetails.getEmail());
        employee.setDepartment(department);
        employee.setSalary(employeeDetails.getSalary());
        return mapToResponseDto(employeeRepository.save(employee));
    }

    @Transactional
    public void deleteEmployee(Integer id) {
        if (!employeeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Employee not found with id: " + id);
        }
        employeeRepository.deleteById(id);
    }
    

    private EmployeeResponseDto mapToResponseDto(Employee employee) {
        EmployeeResponseDto dto = new EmployeeResponseDto();
        dto.setId(employee.getId());
        dto.setName(employee.getName());
        dto.setEmail(employee.getEmail());
        dto.setDepartmentName(employee.getDepartment().getName());
        dto.setSalary(employee.getSalary());
        return dto;
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponseDto> getEmployeesByDepartment(String department){
        return employeeRepository.findByDepartmentName(department)
            .stream()
            .map(this::mapToResponseDto)
            // .map(employee -> (maptoResponseDto(employee)))  // Equalent to the above code snippet
            .collect(Collectors.toList());

            /*Equvalent code snippent pf above stream code */
        // List<Employee> employees = employeeRepository.findByDepartment( department);
        // List<EmployeeResponseDto> dtoList = new ArrayList<>();
        // for(Employee employee : employees){
        //     dtoList.add(
        //     mapToResponseDto(employee));
        // }
        // return dtoList;
        
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponseDto> getEmployeesByName(String name){
        return employeeRepository.findByNameContaining(name)
            .stream()
            .map(this::mapToResponseDto)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponseDto> getEmployeesByDepartmentAndSalary(String department, Double salary){
        return employeeRepository.findByDepartmentNameAndSalary(department, salary)
            .stream()
            .map(this::mapToResponseDto)
            .collect(Collectors.toList());
    }
}
