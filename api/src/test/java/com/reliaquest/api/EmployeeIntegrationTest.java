package com.reliaquest.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.reliaquest.api.client.MockEmployeeClient;
import com.reliaquest.api.dto.CreateEmployeeRequest;
import com.reliaquest.api.dto.DeleteEmployeeRequest;
import com.reliaquest.api.dto.Employee;
import com.reliaquest.api.dto.Response;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;

/**
 * Integration tests for Employee-related REST APIs.
 *
 * <p>This class starts the Spring Boot application context on a random port and tests the
 * full flow of the application, including:
 * <ul>
 *     <li>Controller endpoints</li>
 *     <li>Service layer logic</li>
 *     <li>Request/response serialization</li>
 * </ul>
 *
 * <p>The external dependency MockEmployeeClient is mocked to simulate responses, ensuring
 * deterministic behavior without calling a real external service.
 *
 * <p>Tests verify HTTP status codes, response bodies, and business logic integration,
 * making sure the API and service layers work correctly together.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Tag("integration")
public class EmployeeIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @MockBean
    private MockEmployeeClient mockEmployeeClient;

    private String getBaseUrl() {
        return "http://localhost:" + port + "/api/v1/employee";
    }

    private HttpHeaders jsonHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    private Employee sampleEmployee() {
        return Employee.builder()
                .id(UUID.randomUUID())
                .name("IntegrationTest Emp")
                .title("Engineer")
                .salary(123456)
                .age(25)
                .build();
    }

    private Response<Employee> employeeResponse(Employee employee) {
        Response<Employee> response = new Response<>();
        response.setStatus("Success");
        response.setData(employee);
        return response;
    }

    private Response<List<Employee>> employeesResponse(List<Employee> employees) {
        Response<List<Employee>> response = new Response<>();
        response.setStatus("Success");
        response.setData(employees);
        return response;
    }

    private Response<Boolean> deleteResponse(String name) {
        Response<Boolean> response = new Response<>();
        response.setStatus("Success");
        response.setData(true);
        return response;
    }

    @BeforeEach
    public void setupMocks() {
        // Mock getAllEmployees
        List<Employee> allEmployees = Arrays.asList(sampleEmployee(), sampleEmployee(), sampleEmployee());
        when(mockEmployeeClient.getEmployees()).thenReturn(employeesResponse(allEmployees));

        // Mock getEmployeeById
        Employee employee = allEmployees.get(0);
        when(mockEmployeeClient.getEmployee(employee.getId())).thenReturn(employeeResponse(employee));

        // Mock deleteEmployee
        DeleteEmployeeRequest deleteRequest = new DeleteEmployeeRequest();
        deleteRequest.setName(employee.getName());
        when(mockEmployeeClient.deleteEmployee(deleteRequest)).thenReturn(deleteResponse(employee.getName()));
    }

    @Test
    public void testGetAllEmployees() {
        ResponseEntity<Employee[]> response = restTemplate.getForEntity(getBaseUrl(), Employee[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotEmpty();
    }

    @Test
    public void testSearchEmployeesByName() {
        Employee first = mockEmployeeClient.getEmployees().getData().get(0);
        String fragment = first.getName().substring(0, 3);

        ResponseEntity<Employee[]> response =
                restTemplate.getForEntity(getBaseUrl() + "/search/" + fragment, Employee[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        List<Employee> employees = Arrays.asList(response.getBody());
        assertThat(employees).allMatch(e -> e.getName().toLowerCase().contains(fragment.toLowerCase()));
    }

    @Test
    public void testGetEmployeeById() {
        Employee employee = mockEmployeeClient.getEmployees().getData().get(0);

        ResponseEntity<Employee> response =
                restTemplate.getForEntity(getBaseUrl() + "/" + employee.getId(), Employee.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo(employee.getId());
    }

    @Test
    public void testGetHighestSalary() {
        List<Employee> allEmployees = mockEmployeeClient.getEmployees().getData();
        int expectedHighestSalary = allEmployees.stream()
                .map(Employee::getSalary)
                .max(Integer::compareTo)
                .orElse(0);

        ResponseEntity<Integer> response = restTemplate.getForEntity(getBaseUrl() + "/highestSalary", Integer.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(expectedHighestSalary);
    }

    @Test
    public void testGetTopTenHighestEarningEmployeeNames() {
        List<Employee> allEmployees = mockEmployeeClient.getEmployees().getData();

        List<String> expectedTop10 = allEmployees.stream()
                .sorted((e1, e2) -> e2.getSalary().compareTo(e1.getSalary()))
                .limit(10)
                .map(Employee::getName)
                .toList();

        ResponseEntity<String[]> response =
                restTemplate.getForEntity(getBaseUrl() + "/topTenHighestEarningEmployeeNames", String[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        List<String> actualTop10 = Arrays.asList(response.getBody());
        assertThat(actualTop10).isEqualTo(expectedTop10);
    }

    @Test
    public void testCreateAndDeleteEmployee() {
        Employee sampleEmployee = Employee.builder()
                .id(UUID.randomUUID())
                .name("IntegrationTest Emp")
                .title("Engineer")
                .salary(123456)
                .age(25)
                .build();

        // Mock create
        when(mockEmployeeClient.createEmployee(any(CreateEmployeeRequest.class)))
                .thenReturn(new Response<>("ok", sampleEmployee));

        // Also mock getEmployees or getEmployeeById depending on what delete calls
        when(mockEmployeeClient.getEmployee(sampleEmployee.getId())).thenReturn(new Response<>("ok", sampleEmployee));

        CreateEmployeeRequest createRequest = new CreateEmployeeRequest();
        createRequest.setName("IntegrationTest Emp");
        createRequest.setTitle("Engineer");
        createRequest.setSalary(123456);
        createRequest.setAge(25);

        ResponseEntity<Employee> createResponse = restTemplate.postForEntity(
                getBaseUrl(), new HttpEntity<>(createRequest, jsonHeaders()), Employee.class);

        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(createResponse.getBody()).isNotNull();
        assertThat(createResponse.getBody().getName()).isEqualTo("IntegrationTest Emp");

        // Mock delete
        when(mockEmployeeClient.deleteEmployee(any(DeleteEmployeeRequest.class)))
                .thenReturn(new Response<>("ok", true));

        DeleteEmployeeRequest deleteRequest = new DeleteEmployeeRequest();
        deleteRequest.setName(sampleEmployee.getName());
        HttpEntity<DeleteEmployeeRequest> deleteEntity = new HttpEntity<>(deleteRequest, jsonHeaders());

        ResponseEntity<String> deleteResponse = restTemplate.exchange(
                getBaseUrl() + "/" + sampleEmployee.getId(), HttpMethod.DELETE, deleteEntity, String.class);

        assertThat(deleteResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(deleteResponse.getBody()).isEqualTo("IntegrationTest Emp");
    }
}
