package com.reliaquest.api.service;

import com.reliaquest.api.exception.RateLimitException;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.EmployeeApiResponse;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

@Service
public class EmployeeService {

    private final RestTemplate restTemplate;
    private static final String EMPLOYEE_API_URL = "http://localhost:8112/api/v1/employee";

    public EmployeeService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public List<Employee> getAllEmployees() {
        System.out.println("[EmployeeService] Fetching all employees from mock API");
        try {
            EmployeeApiResponse response = restTemplate.getForObject(EMPLOYEE_API_URL, EmployeeApiResponse.class);
            if (response != null && response.getDataAsList() != null) {
                System.out.println("[EmployeeService] Successfully fetched employees: "
                        + response.getDataAsList().size());
                return response.getDataAsList();
            }
            System.out.println("[EmployeeService] No employees found in response");
            return Collections.emptyList();
        } catch (HttpStatusCodeException e) {
            if (e.getStatusCode().value() == 429) {
                throw new RateLimitException("Rate limited by mock server");
            }
            System.out.println("[EmployeeService] Error fetching all employees: " + e.getMessage());
            return Collections.emptyList();
        } catch (Exception e) {
            System.out.println("[EmployeeService] Error fetching all employees: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<Employee> getEmployeesByNameSearch(String searchString) {
        System.out.println("[EmployeeService] Searching employees by name fragment: " + searchString);
        try {
            List<Employee> allEmployees = getAllEmployees();
            if (searchString == null || searchString.isEmpty()) {
                System.out.println("[EmployeeService] No search string provided, returning all employees");
                return allEmployees;
            }
            String lowerSearch = searchString.toLowerCase();
            List<Employee> result = allEmployees.stream()
                    .filter(emp -> emp.getEmployee_name() != null
                            && emp.getEmployee_name().toLowerCase().contains(lowerSearch))
                    .toList();
            System.out.println("[EmployeeService] Found " + result.size() + " employee(s) matching search string");
            return result;
        } catch (RateLimitException e) {
            throw e;
        } catch (Exception e) {
            System.out.println("[EmployeeService] Error searching employees by name: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public Employee getEmployeeById(String id) {
        System.out.println("[EmployeeService] Fetching employee by ID: " + id);
        try {
            String url = EMPLOYEE_API_URL + "/" + id;
            EmployeeApiResponse response = restTemplate.getForObject(url, EmployeeApiResponse.class);
            if (response != null) {
                System.out.println("[EmployeeService] Employee found for ID: " + id);
                return response.getDataAsEmployee();
            }
            System.out.println("[EmployeeService] No employee found for ID: " + id);
            return null;
        } catch (HttpStatusCodeException e) {
            if (e.getStatusCode().value() == 429) {
                throw new RateLimitException("Rate limited by mock server");
            }
            System.out.println("[EmployeeService] Error fetching employee by ID: " + id + ": " + e.getMessage());
            return null;
        } catch (Exception e) {
            System.out.println("[EmployeeService] Error fetching employee by ID: " + id + ": " + e.getMessage());
            return null;
        }
    }

    public Integer getHighestSalaryOfEmployees() {
    System.out.println("[EmployeeService] Calculating highest salary among employees");
    try {
        List<Employee> allEmployees = getAllEmployees();
        //System.out.println("[EmployeeService] Employee list for salary calc: " + allEmployees);
        Integer maxSalary = allEmployees.stream()
            .map(Employee::getEmployee_salary)
            .max(Integer::compareTo)
            .orElse(0);
        System.out.println("[EmployeeService] Highest salary found: " + maxSalary);
        return maxSalary;
        } catch (RateLimitException e) {
            throw e;
        } catch (Exception e) {
            System.out.println("[EmployeeService] Error calculating highest salary: " + e.getMessage());
            return 0;
        }
    }

    public List<String> getTopTenHighestEarningEmployeeNames() {
        System.out.println("[EmployeeService] Fetching top 10 highest earning employee names");
        try {
            List<String> topTen = getAllEmployees().stream()
                    .sorted((e1, e2) -> Integer.compare(e2.getEmployee_salary(), e1.getEmployee_salary()))
                    .limit(10)
                    .map(Employee::getEmployee_name)
                    .toList();
            System.out.println("[EmployeeService] Top 10 highest earning employee names: " + topTen);
            return topTen;
        } catch (RateLimitException e) {
            throw e;
        } catch (Exception e) {
            System.out.println(
                    "[EmployeeService] Error fetching top 10 highest earning employee names: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public Employee createEmployee(Employee employee) {
        System.out.println("[EmployeeService] createEmployee called with: " + " name='"
                + employee.getEmployee_name() + "', salary="
                + employee.getEmployee_salary() + ", age="
                + employee.getEmployee_age() + ", title='"
                + employee.getEmployee_title() + "'");
        // This should not happen
        if (employee.getEmployee_name() == null
                || employee.getEmployee_name().trim().isEmpty()
                || employee.getEmployee_salary() <= 0
                || employee.getEmployee_age() < 16
                || employee.getEmployee_age() > 75
                || employee.getEmployee_title() == null
                || employee.getEmployee_title().trim().isEmpty()) {
            System.out.println(
                    "[EmployeeService] ERROR: Invalid employee data received! This should have been caught by the controller.");
        }
        try {
            // Map Employee fields to mock server's expected structure
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("name", employee.getEmployee_name());
            requestBody.put("salary", employee.getEmployee_salary());
            requestBody.put("age", employee.getEmployee_age());
            requestBody.put("title", employee.getEmployee_title());
            requestBody.put("email", employee.getEmployee_email());

            EmployeeApiResponse response =
                    restTemplate.postForObject(EMPLOYEE_API_URL, requestBody, EmployeeApiResponse.class);
            if (response != null) {
                System.out.println("[EmployeeService] Employee created successfully: " + response.getDataAsEmployee());
                return response.getDataAsEmployee();
            }
            System.out.println("[EmployeeService] Failed to create employee: " + employee.getEmployee_name());
            return null;
        } catch (org.springframework.web.client.HttpStatusCodeException e) {
            if (e.getStatusCode().value() == 429) {
                throw new com.reliaquest.api.exception.RateLimitException("Rate limited by mock server");
            }
            System.out.println("[EmployeeService] Error creating employee: " + employee.getEmployee_name() + ": "
                    + e.getMessage());
            return null;
        } catch (Exception e) {
            System.out.println("[EmployeeService] Error creating employee: " + employee.getEmployee_name() + ": "
                    + e.getMessage());
            return null;
        }
    }

    public String deleteEmployeeById(String id) {
        System.out.println("[EmployeeService] Deleting employee by ID: " + id);
        try {
            Employee employee = getEmployeeById(id);
            if (employee == null) {
                System.out.println("[EmployeeService] No employee found for ID: " + id);
                return null;
            }
            String employeeName = employee.getEmployee_name();

            Map<String, Object> body = new HashMap<>();
            body.put("name", employeeName);
            HttpHeaders headers = new HttpHeaders();
            headers.set("Content-Type", "application/json");
            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = null;
            try {
                response = restTemplate.exchange(EMPLOYEE_API_URL, HttpMethod.DELETE, requestEntity, String.class);
            } catch (org.springframework.web.client.HttpStatusCodeException e) {
                if (e.getStatusCode().value() == 429) {
                    throw new com.reliaquest.api.exception.RateLimitException("Rate limited by mock server");
                }
                System.out.println("[EmployeeService] Error deleting employee by ID: " + id + ": " + e.getMessage());
                return null;
            }

            if (response != null && response.getStatusCode().is2xxSuccessful()) {
                System.out.println("[EmployeeService] Employee deleted successfully: " + employeeName);
                return employeeName;
            } else {
                System.out.println("[EmployeeService] Failed to delete employee: " + employeeName + ". Response: "
                        + (response != null ? response.getBody() : "null"));
                return null;
            }
        } catch (RateLimitException e) {
            throw e;
        } catch (Exception e) {
            System.out.println("[EmployeeService] Error deleting employee by ID: " + id + ": " + e.getMessage());
            return null;
        }
    }
}
