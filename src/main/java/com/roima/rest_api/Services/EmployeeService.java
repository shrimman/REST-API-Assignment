package com.roima.rest_api.Services;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.roima.rest_api.DTOs.EmployeeDto;
import com.roima.rest_api.Entities.Employee;
import com.roima.rest_api.Exceptions.ResourceNotFound;
import com.roima.rest_api.Repos.EmployeeRepository;

@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private ModelMapper mapper;

    public EmployeeDto getEmployeesById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFound("Employee not found with id: " + id));
        return mapper.map(employee, EmployeeDto.class);
    }

    public List<EmployeeDto> getAllEmployees() {
        return employeeRepository.findAll().stream()
                .map(employee -> mapper.map(employee, EmployeeDto.class))
                .toList();
    }

    public EmployeeDto createEmployee(EmployeeDto employeeDTO) {
        Employee employee = mapper.map(employeeDTO, Employee.class);
        employee.setId(null);
        Employee savedEmployee = employeeRepository.save(employee);
        return mapper.map(savedEmployee, EmployeeDto.class);
    }

    public EmployeeDto updateEmployee(Long id, EmployeeDto employeeDTO) {
        Employee existingEmployee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFound("Employee not found with id: " + id));

        existingEmployee.setName(employeeDTO.getName());
        existingEmployee.setDepartment(employeeDTO.getDepartment());
        existingEmployee.setSalary(employeeDTO.getSalary());

        Employee updatedEmployee = employeeRepository.save(existingEmployee);
        return mapper.map(updatedEmployee, EmployeeDto.class);
    }

    public void deleteEmployee(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new ResourceNotFound("Employee not found with id: " + id);
        }
        employeeRepository.deleteById(id);
    }

    public EmployeeDto partialUpdateEmployee(Long id, EmployeeDto employeeDTO) {
        Employee existingEmployee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFound("Employee not found with id: " + id));

        if (employeeDTO.getName() != null && !employeeDTO.getName().isBlank()) {
            existingEmployee.setName(employeeDTO.getName());
        }
        if (employeeDTO.getDepartment() != null && !employeeDTO.getDepartment().isBlank()) {
            existingEmployee.setDepartment(employeeDTO.getDepartment());
        }
        if (employeeDTO.getSalary() != null && employeeDTO.getSalary() >= 0) {
            existingEmployee.setSalary(employeeDTO.getSalary());
        }

        Employee updatedEmployee = employeeRepository.save(existingEmployee);
        return mapper.map(updatedEmployee, EmployeeDto.class);
    }

}
