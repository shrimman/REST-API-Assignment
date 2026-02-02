package com.roima.rest_api.Controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.roima.rest_api.DTOs.EmployeeDto;
import com.roima.rest_api.Services.EmployeeService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class EmployeeController2 {

    private final EmployeeService employeeService;

    @GetMapping("/v2/employees")
    public ResponseEntity<List<EmployeeDto>> getAllEmployeesV2() {
        List<EmployeeDto> employees = employeeService.getAllEmployees();
        return ResponseEntity.ok(employees);
    }

    @GetMapping(value = "/employees", headers = "X-API-VERSION=1")
    public ResponseEntity<List<EmployeeDto>> getAllEmployeesHeaderV1() {
        List<EmployeeDto> employees = employeeService.getAllEmployees();
        return ResponseEntity.ok(employees);
    }
}
