# Implement this API

#### In this assessment you will be tasked with filling out the functionality of different methods that will be listed further down.

These methods will require some level of API interactions with Mock Employee API at http://localhost:8112/api/v1/employee.

Please keep the following in mind when doing this assessment:
* clean coding practices
* test driven development
* logging
* scalability

### Endpoints to implement

_See `com.reliaquest.api.controller.IEmployeeController` for details._

getAllEmployees()

    output - list of employees
    description - this should return all employees

getEmployeesByNameSearch(...)

    path input - name fragment
    output - list of employees
    description - this should return all employees whose name contains or matches the string input provided

getEmployeeById(...)

    path input - employee ID
    output - employee
    description - this should return a single employee

getHighestSalaryOfEmployees()

    output - integer of the highest salary
    description - this should return a single integer indicating the highest salary of amongst all employees

getTop10HighestEarningEmployeeNames()

    output - list of employees
    description - this should return a list of the top 10 employees based off of their salaries

createEmployee(...)

    body input - attributes necessary to create an employee
    output - employee
    description - this should return a single employee, if created, otherwise error

deleteEmployeeById(...)

    path input - employee ID
    output - name of the employee
    description - this should delete the employee with specified id given, otherwise error

### Testing
Please include proper integration and/or unit tests.

## Integration Tests vs E2E Tests

### Integration Tests
- These tests run against mocked dependencies and are included in the normal build process.
- Can be executed with the standard build command:
```bash
./gradlew clean build
````

### E2E Tests (in `integrationE2E` folder)

- These tests are **commented out by default** because they make actual calls to the client and external services.
- They were primarily used for **verification and validation** during development to ensure that the service integration with third-party dependencies works as expected.

### Why these tests should be part of CI/CD (Canary Checks)

- Running these tests in CI/CD acts as a **canary** for third-party dependencies, helping us detect if any external service is failing, slow, or returning unexpected behavior.
- They provide **early warning** if a dependency changes its behavior, which can prevent downstream issues in production.
- Using these as canaries ensures that our service remains **resilient and reliable**, and allows the team to **take corrective action quickly** (e.g., opening a ticket) if any external dependency shows anomalies.
- These tests give confidence that the **integration contracts** with external systems are still valid before deploying code changes to production.

### Prerequisite

- The **mock server must be running** to execute these tests.