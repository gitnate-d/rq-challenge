package com.reliaquest.api.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public class EmployeeApiResponse {
    private Object data;
    private String status;

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // Helper methods for convenience
    @SuppressWarnings("unchecked")
    public List<Employee> getDataAsList() {
        if (data instanceof List<?>) {
            List<?> rawList = (List<?>) data;
            if (!rawList.isEmpty() && rawList.get(0) instanceof LinkedHashMap) {
                // Manual mapping
                List<Employee> employees = new ArrayList<>();
                for (Object obj : rawList) {
                    LinkedHashMap<?, ?> map = (LinkedHashMap<?, ?>) obj;
                    Employee emp = new Employee();
                    emp.setId((String) map.get("id"));
                    emp.setEmployee_name((String) map.get("employee_name"));
                    Object salaryObj = map.get("employee_salary");
                    if (salaryObj instanceof Integer) {
                        emp.setEmployee_salary((Integer) salaryObj);
                    } else if (salaryObj instanceof Number) {
                        emp.setEmployee_salary(((Number) salaryObj).intValue());
                    }
                    Object ageObj = map.get("employee_age");
                    if (ageObj instanceof Integer) {
                        emp.setEmployee_age((Integer) ageObj);
                    } else if (ageObj instanceof Number) {
                        emp.setEmployee_age(((Number) ageObj).intValue());
                    }
                    emp.setEmployee_title((String) map.get("employee_title"));
                    emp.setEmployee_email((String) map.get("employee_email"));
                    employees.add(emp);
                }
                return employees;
            }
            return (List<Employee>) rawList;
        }
        return null;
    }

    public Employee getDataAsEmployee() {
        if (data instanceof Employee) {
            return (Employee) data;
        } else if (data instanceof LinkedHashMap) {
            LinkedHashMap<?, ?> map = (LinkedHashMap<?, ?>) data;
            Employee emp = new Employee();
            emp.setId((String) map.get("id"));
            emp.setEmployee_name((String) map.get("employee_name"));
            Object salaryObj = map.get("employee_salary");
            if (salaryObj instanceof Integer) {
                emp.setEmployee_salary((Integer) salaryObj);
            } else if (salaryObj instanceof Number) {
                emp.setEmployee_salary(((Number) salaryObj).intValue());
            }
            Object ageObj = map.get("employee_age");
            if (ageObj instanceof Integer) {
                emp.setEmployee_age((Integer) ageObj);
            } else if (ageObj instanceof Number) {
                emp.setEmployee_age(((Number) ageObj).intValue());
            }
            emp.setEmployee_title((String) map.get("employee_title"));
            emp.setEmployee_email((String) map.get("employee_email"));
            return emp;
        }
        return null;
    }
}
