// package com.reliaquest.api.integrationE2E;
//
// import static org.assertj.core.api.Assertions.assertThat;
//
// import com.reliaquest.api.dto.CreateEmployeeRequest;
// import com.reliaquest.api.dto.DeleteEmployeeRequest;
// import com.reliaquest.api.dto.Employee;
// import java.util.Arrays;
// import java.util.List;
// import org.junit.jupiter.api.Tag;
// import org.junit.jupiter.api.Test;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.test.context.SpringBootTest;
// import org.springframework.boot.test.web.client.TestRestTemplate;
// import org.springframework.boot.test.web.server.LocalServerPort;
// import org.springframework.http.*;
//
/// *
// * Integration tests:
// *  - Start this app on a random port
// *  - Hit our controller endpoints (/api/v1/employee/...)
// *  - Which in turn hit the external Mock Employee API (http://localhost:8112/api/v1/employee)
// */
//
// /**
//  * End-to-end integration tests hitting the actual external client.
//  *
//  * <p>These tests are used to verify the real interactions with the third-party system and
//  * were also used for manual testing and validation during development.
//  *
//  * <p>Technically, these tests should be part of the CI/CD pipeline and can act as "canaries"
//  * to ensure that the external dependency is responding correctly.
//  * Any unexpected behavior detected in these tests should trigger investigation
//  * and appropriate action (e.g., raising a ticket to address dependency issues).
//  *
//  * <p>Note: These tests are slower and rely on the availability of the third-party service,
//  * so they may not be suitable for frequent automated unit test runs.
//  */
//
// @SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
// @Tag("integration")
// public class EmployeeIntegrationTest {
//
//    @LocalServerPort
//    private int port;
//
//    @Autowired
//    private TestRestTemplate restTemplate;
//
//    private String getBaseUrl() {
//        return "http://localhost:" + port + "/api/v1/employee";
//    }
//
//    private HttpHeaders jsonHeaders() {
//        HttpHeaders headers = new HttpHeaders();
//        headers.setContentType(MediaType.APPLICATION_JSON);
//        return headers;
//    }
//
//    @Test
//    public void testGetAllEmployees() {
//        ResponseEntity<Employee[]> response = restTemplate.getForEntity(getBaseUrl(), Employee[].class);
//
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
//        assertThat(response.getBody()).isNotEmpty();
//    }
//
//    @Test
//    public void testSearchEmployeesByName() {
//        // Fetch all employees first
//        ResponseEntity<Employee[]> allResponse = restTemplate.getForEntity(getBaseUrl(), Employee[].class);
//        assertThat(allResponse.getBody()).isNotEmpty();
//
//        // Pick the first employee name
//        String fragment = allResponse.getBody()[0].getName().substring(0, 3);
//        // Call search endpoint using query param
//        ResponseEntity<Employee[]> response =
//                restTemplate.getForEntity(getBaseUrl() + "/search/" + fragment, Employee[].class);
//
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
//        List<Employee> employees = Arrays.asList(response.getBody());
//        assertThat(employees).allMatch(e -> e.getName().toLowerCase().contains(fragment.toLowerCase()));
//    }
//
//    @Test
//    public void testGetEmployeeById() {
//        // Fetch first employee dynamically to avoid hardcoded UUID
//        ResponseEntity<Employee[]> allResponse = restTemplate.getForEntity(getBaseUrl(), Employee[].class);
//        assertThat(allResponse.getBody()).isNotEmpty();
//        Employee firstEmployee = allResponse.getBody()[0];
//
//        ResponseEntity<Employee> response =
//                restTemplate.getForEntity(getBaseUrl() + "/" + firstEmployee.getId(), Employee.class);
//
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
//        assertThat(response.getBody()).isNotNull();
//        assertThat(response.getBody().getId()).isEqualTo(firstEmployee.getId());
//    }
//
//    @Test
//    public void testGetHighestSalary() {
//        // Fetch all employees from the API
//        ResponseEntity<Employee[]> allResponse = restTemplate.getForEntity(getBaseUrl(), Employee[].class);
//        assertThat(allResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
//        Employee[] allEmployees = allResponse.getBody();
//        assertThat(allEmployees).isNotEmpty();
//
//        // Calculate the expected highest salary
//        int expectedHighestSalary = Arrays.stream(allEmployees)
//                .map(Employee::getSalary)
//                .max(Integer::compareTo)
//                .orElse(0);
//
//        // Call the endpoint under test
//        ResponseEntity<Integer> response = restTemplate.getForEntity(getBaseUrl() + "/highestSalary", Integer.class);
//
//        // Assert that the result matches
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
//        assertThat(response.getBody()).isEqualTo(expectedHighestSalary);
//    }
//
//    @Test
//    public void testGetTopTenHighestEarningEmployeeNames() {
//        //  Fetch all employees
//        ResponseEntity<Employee[]> allResponse = restTemplate.getForEntity(getBaseUrl(), Employee[].class);
//        assertThat(allResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
//        Employee[] allEmployees = allResponse.getBody();
//        assertThat(allEmployees).isNotEmpty();
//
//        // Calculate expected top 10 employee names
//        List<String> expectedTop10 = Arrays.stream(allEmployees)
//                .sorted((e1, e2) -> e2.getSalary().compareTo(e1.getSalary())) // descending
//                .limit(10)
//                .map(Employee::getName)
//                .toList();
//
//        // Call the endpoint under test
//        ResponseEntity<String[]> response =
//                restTemplate.getForEntity(getBaseUrl() + "/topTenHighestEarningEmployeeNames", String[].class);
//
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
//
//        // Compare the response to expected top 10 names
//        List<String> actualTop10 = Arrays.asList(response.getBody());
//        assertThat(actualTop10).isEqualTo(expectedTop10);
//    }
//
//    @Test
//    public void testCreateAndDeleteEmployee() {
//        CreateEmployeeRequest request = new CreateEmployeeRequest();
//        request.setName("IntegrationTest Emp");
//        request.setTitle("Engineer");
//        request.setSalary(123456);
//        request.setAge(25);
//
//        ResponseEntity<Employee> createResponse =
//                restTemplate.postForEntity(getBaseUrl(), new HttpEntity<>(request, jsonHeaders()), Employee.class);
//
//        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
//        Employee created = createResponse.getBody();
//        assertThat(created).isNotNull();
//        assertThat(created.getName()).isEqualTo("IntegrationTest Emp");
//
//        // Prepare DELETE request body
//        DeleteEmployeeRequest deleteRequest = new DeleteEmployeeRequest();
//        deleteRequest.setName(created.getName());
//
//        HttpEntity<DeleteEmployeeRequest> deleteEntity = new HttpEntity<>(deleteRequest, jsonHeaders());
//
//        // Send DELETE with body
//        ResponseEntity<String> deleteResponse = restTemplate.exchange(
//                getBaseUrl() + "/" + created.getId(), HttpMethod.DELETE, deleteEntity, String.class);
//
//        assertThat(deleteResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
//        assertThat(deleteResponse.getBody()).isEqualTo("IntegrationTest Emp");
//    }
// }
