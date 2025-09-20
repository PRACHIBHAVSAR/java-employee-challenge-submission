package com.reliaquest.api.service;

import com.reliaquest.api.client.MockEmployeeClient;
import com.reliaquest.api.dto.CreateEmployeeRequest;
import com.reliaquest.api.dto.DeleteEmployeeRequest;
import com.reliaquest.api.dto.Employee;
import com.reliaquest.api.dto.Response;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.exception.EmployeeServiceException;
import com.reliaquest.api.exception.RateLimitException;
import feign.FeignException;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

/**
 * Service class for managing Employee operations.
 *
 * <p>This service communicates with the MockEmployeeClient to perform CRUD operations,
 * search employees by name, fetch the highest salary, and get top earning employees.
 *
 * <p>All external calls to MockEmployeeClient are retried on RateLimitException using
 * Spring Retry with exponential backoff.
 *
 * <p>Exceptions thrown include:
 * <ul>
 *     <li>{@link EmployeeNotFoundException} if an employee cannot be found by ID</li>
 *     <li>{@link EmployeeServiceException} for general service errors</li>
 *     <li>{@link RateLimitException} when the client hits rate limits</li>
 * </ul>
 */
@Log4j2
@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final MockEmployeeClient mockEmployeeClient;

    @Retryable(
            value = {RateLimitException.class},
            maxAttempts = 3,
            backoff = @Backoff(delay = 500, multiplier = 2))
    public List<Employee> getAllEmployees() {
        log.info("Fetching all employees from MockEmployeeClient.");
        try {
            Response<List<Employee>> response = mockEmployeeClient.getEmployees();

            if (isRateLimitResponse(response)) {
                log.warn("Rate limit hit while fetching all employees");
                throw new RateLimitException("Rate limited by MockEmployeeClient");
            }

            List<Employee> employees = response.getData();
            if (employees == null || employees.isEmpty()) {
                log.warn("No employees found in response");
                return List.of();
            }
            return employees;

        } catch (FeignException.TooManyRequests ex) {
            log.warn("Rate limited by MockEmployeeClient (HTTP 429)", ex);
            throw new RateLimitException("Rate limited by MockEmployeeClient (HTTP 429)", ex);
        } catch (FeignException ex) {
            log.error("Feign error while fetching all employees", ex);
            throw new EmployeeServiceException("Failed to fetch employees", ex);
        }
    }

    public List<Employee> getEmployeesByNameSearch(String searchString) {
        log.info("Searching employees by name fragment: '{}'", searchString);
        return getAllEmployees().stream()
                .filter(emp -> emp.getName().toLowerCase().contains(searchString.toLowerCase()))
                .collect(Collectors.toList());
    }

    @Retryable(
            value = {RateLimitException.class},
            maxAttempts = 3,
            backoff = @Backoff(delay = 500, multiplier = 2))
    public Employee getEmployeeById(String id) {
        try {
            log.info("Fetching employee by ID: {}", id);
            UUID uuid = UUID.fromString(id);
            Response<Employee> response = mockEmployeeClient.getEmployee(uuid);

            if (isRateLimitResponse(response)) {
                throw new RateLimitException("Rate limited by MockEmployeeClient (body)");
            }

            if (response == null) {
                throw new EmployeeNotFoundException("Employee not found for ID: " + id);
            }
            return response.getData();
        } catch (IllegalArgumentException e) {
            throw new EmployeeServiceException("Invalid employee ID format: " + id, e);
        } catch (FeignException.TooManyRequests ex) {
            log.warn("Rate limited (HTTP 429) for employeeId '{}'", id, ex);
            throw new RateLimitException("Rate limited by MockEmployeeClient (HTTP 429)", ex);
        } catch (FeignException ex) {
            log.error("Feign error while fetching employee with id '{}'", id, ex);
            throw new EmployeeServiceException("Failed to fetch employee with id: " + id, ex);
        }
    }

    public Integer getHighestSalaryOfEmployees() {
        return getAllEmployees().stream()
                .map(Employee::getSalary)
                .max(Integer::compareTo)
                .orElse(0);
    }

    public List<String> getTopTenHighestEarningEmployeeNames() {
        return getAllEmployees().stream()
                .sorted(Comparator.comparing(Employee::getSalary).reversed())
                .limit(10)
                .map(Employee::getName)
                .collect(Collectors.toList());
    }

    @Retryable(
            value = {RateLimitException.class},
            maxAttempts = 3,
            backoff = @Backoff(delay = 500, multiplier = 2))
    public Employee createEmployee(CreateEmployeeRequest request) {
        Response<Employee> response = mockEmployeeClient.createEmployee(request);
        if (isRateLimitResponse(response)) {
            throw new RateLimitException("Rate limited by MockEmployeeClient");
        }
        return response.getData();
    }

    @Retryable(
            value = {RateLimitException.class},
            maxAttempts = 3,
            backoff = @Backoff(delay = 500, multiplier = 2))
    public String deleteEmployeeById(String employeeId) {
        try {
            Employee employee = getEmployeeById(employeeId);
            String employeeName = employee.getName();
            DeleteEmployeeRequest deleteRequest = new DeleteEmployeeRequest();
            deleteRequest.setName(employeeName);
            Response<Boolean> response = mockEmployeeClient.deleteEmployee(deleteRequest);
            if (isRateLimitResponse(response)) {
                throw new RateLimitException("Rate limited by MockEmployeeClient (body)");
            }

            if (Boolean.TRUE.equals(response.getData())) {
                log.info("Employee '{}' deleted successfully.", employeeName);
                return employeeName;
            } else {
                throw new EmployeeServiceException("Failed to delete employee: " + employeeName);
            }
        } catch (FeignException.TooManyRequests ex) {
            log.warn("Rate limited by MockEmployeeClient (HTTP 429) for employeeId '{}'", employeeId, ex);
            throw new RateLimitException("Rate limited by MockEmployeeClient (HTTP 429)", ex);
        } catch (Exception ex) {
            log.error("Error while deleting employee with id '{}'", employeeId, ex);
            throw new EmployeeServiceException("Failed to delete employee with id: " + employeeId, ex);
        }
    }

    private boolean isRateLimitResponse(Response<?> response) {
        if (response == null || response.getStatus() == null) return false;
        String status = response.getStatus().toLowerCase();
        return status.contains("rate limit") || status.contains("429");
    }
}
