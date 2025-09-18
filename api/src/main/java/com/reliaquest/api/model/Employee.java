
package com.reliaquest.api.model;
import jakarta.validation.constraints.*;

public class Employee {
    private String id;
    @NotBlank(message = "Employee name must not be blank")
    private String employee_name;

    @Min(value = 1, message = "Salary must be greater than 0")
    private int employee_salary;

    @Min(value = 16, message = "Age must be between 16 and 75")
    @Max(value = 75, message = "Age must be between 16 and 75")
    private int employee_age;

    @NotBlank(message = "Title must not be blank")
    private String employee_title;
    private String employee_email;

    // Getters and setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEmployee_name() {
        return employee_name;
    }

    public void setEmployee_name(String employee_name) {
        this.employee_name = employee_name;
    }

    public int getEmployee_salary() {
        return employee_salary;
    }

    public void setEmployee_salary(int employee_salary) {
        this.employee_salary = employee_salary;
    }

    public int getEmployee_age() {
        return employee_age;
    }

    public void setEmployee_age(int employee_age) {
        this.employee_age = employee_age;
    }

    public String getEmployee_title() {
        return employee_title;
    }

    public void setEmployee_title(String employee_title) {
        this.employee_title = employee_title;
    }

    public String getEmployee_email() {
        return employee_email;
    }

    public void setEmployee_email(String employee_email) {
        this.employee_email = employee_email;
    }
}
