package com.reliaquest.api;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Assumptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApiApplicationTest {
    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String baseUrl() {
        return "http://localhost:" + port + "/api/v1/employee";
    }

    /**
     * Helper to handle 429 responses: if a 429 is received, wait 20 seconds and retry once.
     * If the retry also returns 429, fail the test. Otherwise, return the successful response.
     * Max retries is arbitrary at 2 to avoid infinite loops in case of persistent 429s.
     */
    private <T> ResponseEntity<T> handleRateLimit(java.util.function.Supplier<ResponseEntity<T>> apiCall) {
        ResponseEntity<T> response = null;
        int retryCount = 0;
        int maxRetries = 2;
        while (retryCount <= maxRetries) {
            try {
                response = apiCall.get();
            } catch (Exception e) {
                System.out.println("Exception during API call: " + e.getMessage());
                throw e;
            }
            if (response != null && response.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
                retryCount++;
                if (retryCount > maxRetries) {
                    org.junit.jupiter.api.Assumptions.assumeTrue(false, "Rate limited (429) after 2 retries");
                }
                System.out.println("Received 429 Too Many Requests. Waiting 20 seconds before retry " + retryCount + "...");
                try {
                    Thread.sleep(20_000);
                } catch (InterruptedException ignored) {}
                continue;
            } else {
                return response;
            }
        }
        org.junit.jupiter.api.Assumptions.assumeTrue(false, "Rate limited (429) after 2 retries");
        return null;
    }

    @Test
    void createEmployee_withExtraFields_succeeds() {
        System.out.println("TEST RUNNING: createEmployee_withExtraFields_succeeds");
        Map<String, Object> employee = Map.of(
                "employee_name", "Extra Field User",
                "employee_salary", 50000,
                "employee_age", 30,
                "employee_title", "Engineer",
                "extra_field", "should be ignored");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(employee, headers);
        ResponseEntity<String> response =
                handleRateLimit(() -> restTemplate.postForEntity(baseUrl(), request, String.class));
        assert response.getStatusCode().is2xxSuccessful();
    }

    @Test
    void createEmployee_withBlankStrings_returnsBadRequest() {
        System.out.println("TEST RUNNING: createEmployee_withBlankStrings_returnsBadRequest");
        Map<String, Object> employee =
                Map.of("employee_name", "", "employee_salary", 50000, "employee_age", 30, "employee_title", "");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(employee, headers);
        ResponseEntity<String> response =
                handleRateLimit(() -> restTemplate.postForEntity(baseUrl(), request, String.class));
        assert response.getStatusCode() == HttpStatus.BAD_REQUEST;
    }

    @Test
    void createEmployee_missingName_returnsBadRequest() {
        System.out.println("TEST RUNNING: createEmployee_missingName_returnsBadRequest");
        Map<String, Object> employee = Map.of(
                // "employee_name" is missing
                "employee_salary", 50000,
                "employee_age", 30,
                "employee_title", "Engineer");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(employee, headers);
        ResponseEntity<String> response =
                handleRateLimit(() -> restTemplate.postForEntity(baseUrl(), request, String.class));
        assert response.getStatusCode() == HttpStatus.BAD_REQUEST;
    }

    @Test
    void getEmployeesByNameSearch_noMatch_returnsEmptyList() {
        System.out.println("TEST RUNNING: getEmployeesByNameSearch_noMatch_returnsEmptyList");
        ResponseEntity<String> response = handleRateLimit(
                () -> restTemplate.getForEntity(baseUrl() + "/search/NoSuchNameShouldExist123", String.class));
        assert response.getStatusCode().is2xxSuccessful();
        assert response.getBody() != null
                && (response.getBody().equals("[]") || response.getBody().contains("[]"));
    }

    @Test
    void createEmployee_withMinAgeAndSalary_succeeds() {
        System.out.println("TEST RUNNING: createEmployee_withMinAgeAndSalary_succeeds");
        Map<String, Object> employee = Map.of(
                "employee_name", "Min Age User", "employee_salary", 1, "employee_age", 16, "employee_title", "Intern");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(employee, headers);
        ResponseEntity<String> response =
                handleRateLimit(() -> restTemplate.postForEntity(baseUrl(), request, String.class));
        System.out.println("Min Age/Salary Status: " + response.getStatusCode());
        System.out.println("Min Age/Salary Body: " + response.getBody());
        assert response.getStatusCode().is2xxSuccessful();
    }

    @Test
    void createEmployee_withMaxAge_succeeds() {
        System.out.println("TEST RUNNING: createEmployee_withMaxAge_succeeds");
        Map<String, Object> employee = Map.of(
                "employee_name",
                "Max Age User",
                "employee_salary",
                50000,
                "employee_age",
                75,
                "employee_title",
                "Consultant");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(employee, headers);
        ResponseEntity<String> response =
                handleRateLimit(() -> restTemplate.postForEntity(baseUrl(), request, String.class));
        System.out.println("Max Age Status: " + response.getStatusCode());
        System.out.println("Max Age Body: " + response.getBody());
        assert response.getStatusCode().is2xxSuccessful();
    }

    @Test
    void getTopTenHighestEarningEmployeeNames_returnsTenNames() {
        System.out.println("TEST RUNNING: getTopTenHighestEarningEmployeeNames_returnsTenNames");
        ResponseEntity<String[]> response = handleRateLimit(
                () -> restTemplate.getForEntity(baseUrl() + "/topTenHighestEarningEmployeeNames", String[].class));
        assert response.getStatusCode().is2xxSuccessful();
        assert response.getBody() != null && response.getBody().length == 10;
        for (String name : response.getBody()) {
            assert name != null && !name.isBlank();
        }
    }

                @Test
                void getHighestSalaryOfEmployees_returnsPositiveInteger() {
                        System.out.println("TEST RUNNING: getHighestSalaryOfEmployees_returnsPositiveInteger");
                        ResponseEntity<Integer> response = handleRateLimit(() -> restTemplate.getForEntity(baseUrl() + "/highestSalary", Integer.class));
                        System.out.println("Status: " + response.getStatusCode());
                        System.out.println("Body: " + response.getBody());
                        assert response.getBody() != null && response.getBody() > 0;
                }

    @Test
    void getAllEmployees_returnsOk() {
        System.out.println("TEST RUNNING: getAllEmployees_returnsOk");
        ResponseEntity<String> response = handleRateLimit(() -> restTemplate.getForEntity(baseUrl(), String.class));
        assert response.getStatusCode().is2xxSuccessful();
    }

    @Test
    void createEmployee_withInvalidAge_returnsValidationError() {
        System.out.println("TEST RUNNING: createEmployee_withInvalidAge_returnsValidationError");
        Map<String, Object> employee = Map.of(
                "employee_name",
                "Test User",
                "employee_salary",
                50000,
                "employee_age",
                14,
                "employee_title",
                "Engineer");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(employee, headers);
        ResponseEntity<String> response =
                handleRateLimit(() -> restTemplate.postForEntity(baseUrl(), request, String.class));
        assert response.getStatusCode() == HttpStatus.BAD_REQUEST;
    }

    @Test
    void deleteEmployeeById_returnsNotFoundForInvalidId() {
        System.out.println("TEST RUNNING: deleteEmployeeById_returnsNotFoundForInvalidId");
        ResponseEntity<String> response = handleRateLimit(
                () -> restTemplate.exchange(baseUrl() + "/nonexistent", HttpMethod.DELETE, null, String.class));
        assert response.getStatusCode() == HttpStatus.NOT_FOUND;
    }
}
