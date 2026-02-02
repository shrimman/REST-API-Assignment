package com.roima.rest_api.DTOs;

import com.roima.rest_api.Validations.OnCreate;
import com.roima.rest_api.Validations.OnUpdate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeDto {

    @Null(groups = OnCreate.class, message = "ID must be null when creating a new employee")
    @NotNull(groups = OnUpdate.class, message = "ID is required when updating an employee")
    private Long id;

    @NotBlank(groups = { OnCreate.class, OnUpdate.class }, message = "Name is required")
    private String name;

    @NotBlank(groups = { OnCreate.class, OnUpdate.class }, message = "Department is required")
    private String department;

    @NotNull(groups = { OnCreate.class, OnUpdate.class }, message = "Salary is required")
    private Integer salary;
}
