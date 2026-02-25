package ru.kuzmich.springdataprojection.service;

import java.util.List;
import ru.kuzmich.springdataprojection.model.Department;
import ru.kuzmich.springdataprojection.model.Employee;
import ru.kuzmich.springdataprojection.projection.EmployeeProjection;

public interface CompanyService {

    Department createDepartment(String name);

    List<Department> getAllDepartments();

    Department getDepartmentById(Long id);

    Department updateDepartment(Long id, String newName);

    void deleteDepartment(Long id);

    Employee createEmployee(String firstName, String lastName,
        String position, Double salary, Long departmentId);

    List<Employee> getAllEmployees();

    Employee getEmployeeById(Long id);

    Employee updateEmployee(Long id, String firstName, String lastName,
        String position, Double salary, Long departmentId);

    void deleteEmployee(Long id);

    List<EmployeeProjection> getAllEmployeeProjections();

    List<EmployeeProjection> getEmployeesByDepartment(Long departmentId);

    List<EmployeeProjection> getEmployeesWithSalaryGreaterThan(Double minSalary);

    List<EmployeeProjection> getEmployeesByLastName(String lastName);
}
