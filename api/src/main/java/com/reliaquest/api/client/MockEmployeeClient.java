package com.reliaquest.api.client;

import com.reliaquest.api.dto.CreateEmployeeRequest;
import com.reliaquest.api.dto.DeleteEmployeeRequest;
import com.reliaquest.api.dto.Employee;
import com.reliaquest.api.dto.Response;
import java.util.List;
import java.util.UUID;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "mock-employee-api", url = "http://localhost:8112")
public interface MockEmployeeClient {

    @GetMapping("/api/v1/employee")
    Response<List<Employee>> getEmployees();

    @GetMapping("/api/v1/employee/{id}")
    Response<Employee> getEmployee(@PathVariable("id") UUID id);

    @PostMapping("/api/v1/employee")
    Response<Employee> createEmployee(@RequestBody CreateEmployeeRequest request);

    @DeleteMapping("/api/v1/employee")
    Response<Boolean> deleteEmployee(@RequestBody DeleteEmployeeRequest deleteEmployeeRequest);
}
