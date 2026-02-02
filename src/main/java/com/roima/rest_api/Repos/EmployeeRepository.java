package com.roima.rest_api.Repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.roima.rest_api.Entities.Employee;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

}
