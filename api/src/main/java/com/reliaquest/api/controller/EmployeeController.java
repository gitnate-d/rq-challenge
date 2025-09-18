package com.reliaquest.api.controller;

import com.reliaquest.api.model.Employee;
import com.reliaquest.api.service.EmployeeService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/employee")
public class EmployeeController implements IEmployeeController<Employee, Employee> {

    private final EmployeeService employeeService;

    @Autowired
    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @Override
    public ResponseEntity<List<Employee>> getAllEmployees() {
        System.out.println("[EmployeeController] getAllEmployees called");
        List<Employee> employees = employeeService.getAllEmployees();
        System.out.println("[EmployeeController] getAllEmployees returning " + employees.size() + " employees");
        return ResponseEntity.ok(employees);
    }

    @Override
    public ResponseEntity<List<Employee>> getEmployeesByNameSearch(String searchString) {
        System.out.println("[EmployeeController] getEmployeesByNameSearch called with searchString: '" + searchString + "'");
        List<Employee> employees = employeeService.getEmployeesByNameSearch(searchString);
        System.out.println("[EmployeeController] getEmployeesByNameSearch returning " + employees.size() + " employees");
        return ResponseEntity.ok(employees);
    }

    @Override
    public ResponseEntity<Employee> getEmployeeById(String id) {
        System.out.println("[EmployeeController] getEmployeeById called with id: " + id);
        Employee employee = employeeService.getEmployeeById(id);
        if (employee != null) {
            System.out.println("[EmployeeController] getEmployeeById found employee: " + employee);
            return ResponseEntity.ok(employee);
        } else {
            System.out.println("[EmployeeController] getEmployeeById: Employee not found for id: " + id);
            throw new RuntimeException("Employee not found");
        }
    }

    @Override
    public ResponseEntity<Integer> getHighestSalaryOfEmployees() {
        System.out.println("[EmployeeController] getHighestSalaryOfEmployees called");
        Integer highestSalary = employeeService.getHighestSalaryOfEmployees();
        System.out.println("[EmployeeController] getHighestSalaryOfEmployees returning: " + highestSalary);
        return ResponseEntity.ok(highestSalary);
    }

    @Override
    public ResponseEntity<List<String>> getTopTenHighestEarningEmployeeNames() {
        System.out.println("[EmployeeController] getTopTenHighestEarningEmployeeNames called");
        List<String> topTen = employeeService.getTopTenHighestEarningEmployeeNames();
        System.out.println("[EmployeeController] getTopTenHighestEarningEmployeeNames returning: " + topTen);
        return ResponseEntity.ok(topTen);
    }

    @Override
    public ResponseEntity<Employee> createEmployee(@Valid @RequestBody Employee employeeInput) {
        System.out.println("[EmployeeController] createEmployee called with input: " + employeeInput);
        Employee created = employeeService.createEmployee(employeeInput);
        if (created != null) {
            System.out.println("[EmployeeController] createEmployee succeeded: " + created);
            return ResponseEntity.ok(created);
        } else {
            System.out.println("[EmployeeController] createEmployee failed (bad request or validation error) for input: " + employeeInput);
            return ResponseEntity.badRequest().build();
        }
    }

    @Override
    public ResponseEntity<String> deleteEmployeeById(String id) {
        System.out.println("[EmployeeController] deleteEmployeeById called with id: " + id);
        String deletedName = employeeService.deleteEmployeeById(id);
        if (deletedName != null) {
            System.out.println("[EmployeeController] deleteEmployeeById succeeded for id: " + id + ", deleted: " + deletedName);
            return ResponseEntity.ok(deletedName);
        } else {
            System.out.println("[EmployeeController] deleteEmployeeById: Employee not found for id: " + id);
            return ResponseEntity.notFound().build();
        }
    }
}
