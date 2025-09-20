package com.reliaquest.api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.reliaquest.api.client.MockEmployeeClient;
import com.reliaquest.api.dto.CreateEmployeeRequest;
import com.reliaquest.api.dto.DeleteEmployeeRequest;
import com.reliaquest.api.dto.Employee;
import com.reliaquest.api.dto.Response;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.exception.EmployeeServiceException;
import com.reliaquest.api.exception.RateLimitException;
import feign.FeignException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class EmployeeServiceTest {

    @Mock
    private MockEmployeeClient mockEmployeeClient;

    @InjectMocks
    private EmployeeService employeeService;

    private Employee e1, e2, e3;
    private List<Employee> allEmployees;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        e1 = new Employee();
        e1.setId(UUID.randomUUID());
        e1.setName("Alice Johnson");
        e1.setSalary(40000);

        e2 = new Employee();
        e2.setId(UUID.randomUUID());
        e2.setName("Bob Smith");
        e2.setSalary(80000);

        e3 = new Employee();
        e3.setId(UUID.randomUUID());
        e3.setName("Alicia Keys");
        e3.setSalary(60000);

        allEmployees = Arrays.asList(e1, e2, e3);
    }

    @Test
    void testGetAllEmployees_Success() {
        Response<List<Employee>> response = new Response<>();
        response.setData(allEmployees);
        response.setStatus("ok");

        when(mockEmployeeClient.getEmployees()).thenReturn(response);

        List<Employee> employees = employeeService.getAllEmployees();
        assertEquals(3, employees.size());
    }

    @Test
    void testGetAllEmployees_RateLimit() {
        Response<List<Employee>> response = new Response<>();
        response.setData(null);
        response.setStatus("Rate limit exceeded. Please try again later.");

        when(mockEmployeeClient.getEmployees()).thenReturn(response);

        assertThrows(RateLimitException.class, () -> employeeService.getAllEmployees());
    }

    @Test
    void testGetEmployeeById_Success() {
        Response<Employee> response = new Response<>();
        response.setData(e1);
        response.setStatus("ok");

        when(mockEmployeeClient.getEmployee(any(UUID.class))).thenReturn(response);

        Employee emp = employeeService.getEmployeeById(e1.getId().toString());
        assertNotNull(emp);
        assertEquals("Alice Johnson", emp.getName());
    }

    @Test
    void testGetEmployeeById_NotFound() {

        when(mockEmployeeClient.getEmployee(any(UUID.class))).thenReturn(null);

        assertThrows(
                EmployeeNotFoundException.class,
                () -> employeeService.getEmployeeById(UUID.randomUUID().toString()));
    }

    @Test
    void testGetEmployeeById_InvalidUUID() {
        assertThrows(EmployeeServiceException.class, () -> employeeService.getEmployeeById("invalid-uuid"));
    }

    @Test
    void testGetHighestSalaryOfEmployees() {
        Response<List<Employee>> response = new Response<>();
        response.setData(allEmployees);
        response.setStatus("ok");

        when(mockEmployeeClient.getEmployees()).thenReturn(response);

        Integer highestSalary = employeeService.getHighestSalaryOfEmployees();
        assertEquals(80000, highestSalary);
    }

    @Test
    void testGetTopTenHighestEarningEmployeeNames() {
        Response<List<Employee>> response = new Response<>();
        response.setData(allEmployees);
        response.setStatus("ok");

        when(mockEmployeeClient.getEmployees()).thenReturn(response);

        List<String> topEmployees = employeeService.getTopTenHighestEarningEmployeeNames();
        assertEquals(Arrays.asList("Bob Smith", "Alicia Keys", "Alice Johnson"), topEmployees);
    }

    @Test
    void testGetEmployeesByNameSearch() {
        Response<List<Employee>> response = new Response<>();
        response.setData(allEmployees);
        response.setStatus("ok");

        when(mockEmployeeClient.getEmployees()).thenReturn(response);

        List<Employee> result = employeeService.getEmployeesByNameSearch("ali");
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(emp -> emp.getName().toLowerCase().contains("ali")));
    }

    @Test
    void testCreateEmployee_Success() {
        CreateEmployeeRequest req = new CreateEmployeeRequest();
        req.setName("New Employee");
        req.setSalary(50000);

        Employee newEmp = new Employee();
        newEmp.setId(UUID.randomUUID());
        newEmp.setName("New Employee");
        newEmp.setSalary(50000);

        Response<Employee> response = new Response<>();
        response.setData(newEmp);
        response.setStatus("ok");

        when(mockEmployeeClient.createEmployee(req)).thenReturn(response);

        Employee created = employeeService.createEmployee(req);
        assertNotNull(created);
        assertEquals("New Employee", created.getName());
    }

    @Test
    void testCreateEmployee_RateLimit() {
        CreateEmployeeRequest req = new CreateEmployeeRequest();
        req.setName("New Employee");

        Response<Employee> response = new Response<>();
        response.setData(null);
        response.setStatus("Rate limit exceeded");

        when(mockEmployeeClient.createEmployee(req)).thenReturn(response);

        assertThrows(RateLimitException.class, () -> employeeService.createEmployee(req));
    }

    @Test
    void testDeleteEmployeeById_Success() {
        Response<Employee> getResponse = new Response<>();
        getResponse.setData(e1);
        getResponse.setStatus("ok");

        Response<Boolean> deleteResponse = new Response<>();
        deleteResponse.setData(true);
        deleteResponse.setStatus("ok");
        DeleteEmployeeRequest deleteEmployeeRequest = new DeleteEmployeeRequest();
        deleteEmployeeRequest.setName(e1.getName());
        when(mockEmployeeClient.getEmployee(e1.getId())).thenReturn(getResponse);
        when(mockEmployeeClient.deleteEmployee(deleteEmployeeRequest)).thenReturn(deleteResponse);

        String deletedName = employeeService.deleteEmployeeById(String.valueOf(e1.getId()));
        assertEquals(e1.getName(), deletedName);
    }

    @Test
    void testDeleteEmployeeById_NotFound() {
        Response<Employee> getResponse = new Response<>();
        getResponse.setData(null);
        getResponse.setStatus("ok");

        assertThrows(
                EmployeeServiceException.class,
                () -> employeeService.deleteEmployeeById(UUID.randomUUID().toString()));
    }

    @Test
    void testDeleteEmployeeById_Failure() {
        Response<Employee> getResponse = new Response<>();
        getResponse.setData(e1);
        getResponse.setStatus("ok");

        Response<Boolean> deleteResponse = new Response<>();
        deleteResponse.setData(false);
        deleteResponse.setStatus("ok");
        DeleteEmployeeRequest deleteEmployeeRequest = new DeleteEmployeeRequest();
        deleteEmployeeRequest.setName(e1.getName());

        when(mockEmployeeClient.getEmployee(e1.getId())).thenReturn(getResponse);
        when(mockEmployeeClient.deleteEmployee(deleteEmployeeRequest)).thenReturn(deleteResponse);

        assertThrows(
                EmployeeServiceException.class, () -> employeeService.deleteEmployeeById(String.valueOf(e1.getId())));
    }

    @Test
    void testGetAllEmployees_FeignException() {
        when(mockEmployeeClient.getEmployees()).thenThrow(mock(FeignException.class));

        assertThrows(EmployeeServiceException.class, () -> employeeService.getAllEmployees());
    }

    @Test
    void testGetAllEmployees_NullData() {
        Response<List<Employee>> response = new Response<>();
        response.setData(null);
        response.setStatus("ok");

        when(mockEmployeeClient.getEmployees()).thenReturn(response);

        List<Employee> employees = employeeService.getAllEmployees();
        assertTrue(employees.isEmpty());
    }

    @Test
    void testGetEmployeeById_FeignException() {
        when(mockEmployeeClient.getEmployee(any(UUID.class))).thenThrow(mock(FeignException.class));

        assertThrows(
                EmployeeServiceException.class,
                () -> employeeService.getEmployeeById(UUID.randomUUID().toString()));
    }

    @Test
    void testGetTopTenHighestEarningEmployeeNames_EmptyList() {
        Response<List<Employee>> response = new Response<>();
        response.setData(List.of());
        response.setStatus("ok");

        when(mockEmployeeClient.getEmployees()).thenReturn(response);

        List<String> topEmployees = employeeService.getTopTenHighestEarningEmployeeNames();
        assertTrue(topEmployees.isEmpty());
    }

    @Test
    void testGetEmployeesByNameSearch_NoMatch() {
        Response<List<Employee>> response = new Response<>();
        response.setData(allEmployees);
        response.setStatus("ok");

        when(mockEmployeeClient.getEmployees()).thenReturn(response);

        List<Employee> result = employeeService.getEmployeesByNameSearch("xyz");
        assertTrue(result.isEmpty());
    }

    @Test
    void testDeleteEmployeeById_FeignException() {
        when(mockEmployeeClient.getEmployee(e1.getId())).thenThrow(mock(FeignException.class));

        assertThrows(
                EmployeeServiceException.class,
                () -> employeeService.deleteEmployeeById(e1.getId().toString()));
    }
}
