package com.reliaquest.api.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.reliaquest.api.dto.CreateEmployeeRequest;
import com.reliaquest.api.dto.Employee;
import com.reliaquest.api.exception.EmployeeServiceException;
import com.reliaquest.api.exception.RateLimitException;
import com.reliaquest.api.service.EmployeeService;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class EmployeeControllerImplTest {

    @Mock
    private EmployeeService employeeService;

    @InjectMocks
    private EmployeeControllerImpl controller;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetAllEmployees() {
        List<Employee> mockEmployees = Arrays.asList(new Employee(), new Employee());
        when(employeeService.getAllEmployees()).thenReturn(mockEmployees);

        ResponseEntity<List<Employee>> response = controller.getAllEmployees();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody().size());
        verify(employeeService).getAllEmployees();
    }

    @Test
    void testGetEmployeesByNameSearch() {
        List<Employee> mockEmployees = Arrays.asList(new Employee());
        when(employeeService.getEmployeesByNameSearch("John")).thenReturn(mockEmployees);

        ResponseEntity<List<Employee>> response = controller.getEmployeesByNameSearch("John");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        verify(employeeService).getEmployeesByNameSearch("John");
    }

    @Test
    void testGetEmployeeById() {
        Employee employee = new Employee();
        employee.setId(UUID.randomUUID());
        when(employeeService.getEmployeeById("123")).thenReturn(employee);

        ResponseEntity<Employee> response = controller.getEmployeeById("123");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(employee, response.getBody());
        verify(employeeService).getEmployeeById("123");
    }

    @Test
    void testGetHighestSalaryOfEmployees() {
        when(employeeService.getHighestSalaryOfEmployees()).thenReturn(100000);

        ResponseEntity<Integer> response = controller.getHighestSalaryOfEmployees();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(100000, response.getBody());
        verify(employeeService).getHighestSalaryOfEmployees();
    }

    @Test
    void testGetTopTenHighestEarningEmployeeNames() {
        List<String> names = Arrays.asList("Alice", "Bob");
        when(employeeService.getTopTenHighestEarningEmployeeNames()).thenReturn(names);

        ResponseEntity<List<String>> response = controller.getTopTenHighestEarningEmployeeNames();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody().size());
        verify(employeeService).getTopTenHighestEarningEmployeeNames();
    }

    @Test
    void testCreateEmployee() {
        CreateEmployeeRequest request = new CreateEmployeeRequest("Alice", 60000, 23, "Engineer");
        Employee created = new Employee();
        created.setName("Alice");
        when(employeeService.createEmployee(request)).thenReturn(created);

        ResponseEntity<Employee> response = controller.createEmployee(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Alice", response.getBody().getName());
        verify(employeeService).createEmployee(request);
    }

    @Test
    void testDeleteEmployeeById() {
        when(employeeService.deleteEmployeeById("empId1")).thenReturn("Deleted");

        ResponseEntity<String> response = controller.deleteEmployeeById("empId1");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Deleted", response.getBody());
        verify(employeeService).deleteEmployeeById("empId1");
    }

    // --- Exception Handling Tests (GlobalExceptionHandler kicks in) ---

    @Test
    void testRateLimitException() {
        when(employeeService.getAllEmployees()).thenThrow(new RateLimitException("Rate limit exceeded"));
        Exception ex = assertThrows(RateLimitException.class, () -> controller.getAllEmployees());
        assertEquals("Rate limit exceeded", ex.getMessage());
    }

    @Test
    void testEmployeeServiceException() {
        when(employeeService.getEmployeeById("123")).thenThrow(new EmployeeServiceException("Employee service failed"));
        Exception ex = assertThrows(EmployeeServiceException.class, () -> controller.getEmployeeById("123"));
        assertEquals("Employee service failed", ex.getMessage());
    }
}
