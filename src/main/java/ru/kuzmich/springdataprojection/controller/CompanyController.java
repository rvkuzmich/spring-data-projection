package ru.kuzmich.springdataprojection.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.kuzmich.springdataprojection.model.Department;
import ru.kuzmich.springdataprojection.model.Employee;
import ru.kuzmich.springdataprojection.projection.EmployeeProjection;
import ru.kuzmich.springdataprojection.service.CompanyService;

@RestController
@RequestMapping("/api/v1/company")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    @PostMapping("/departments")
    public ResponseEntity<Department> createDepartment(@RequestParam String name) {
        Department department = companyService.createDepartment(name);
        return new ResponseEntity<>(department, HttpStatus.CREATED);
    }

    @GetMapping("/departments")
    public ResponseEntity<List<Department>> getAllDepartments() {
        List<Department> departments = companyService.getAllDepartments();
        return ResponseEntity.ok(departments);
    }

    @GetMapping("/departments/{id}")
    public ResponseEntity<Department> getDepartmentById(@PathVariable Long id) {
        Department department = companyService.getDepartmentById(id);
        return ResponseEntity.ok(department);
    }

    @PutMapping("/departments/{id}")
    public ResponseEntity<Department> updateDepartment(@PathVariable Long id,
        @RequestParam String name) {
        Department department = companyService.updateDepartment(id, name);
        return ResponseEntity.ok(department);
    }

    @DeleteMapping("/departments/{id}")
    public ResponseEntity<Void> deleteDepartment(@PathVariable Long id) {
        companyService.deleteDepartment(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/employees")
    public ResponseEntity<Employee> createEmployee(@RequestParam String firstName,
        @RequestParam String lastName,
        @RequestParam String position,
        @RequestParam Double salary,
        @RequestParam Long departmentId) {
        Employee employee = companyService.createEmployee(firstName, lastName,
            position, salary, departmentId);
        return new ResponseEntity<>(employee, HttpStatus.CREATED);
    }

    @GetMapping("/employees")
    public ResponseEntity<List<Employee>> getAllEmployees() {
        List<Employee> employees = companyService.getAllEmployees();
        return ResponseEntity.ok(employees);
    }

    @GetMapping("/employees/{id}")
    public ResponseEntity<Employee> getEmployeeById(@PathVariable Long id) {
        Employee employee = companyService.getEmployeeById(id);
        return ResponseEntity.ok(employee);
    }

    @PutMapping("/employees/{id}")
    public ResponseEntity<Employee> updateEmployee(@PathVariable Long id,
        @RequestParam String firstName,
        @RequestParam String lastName,
        @RequestParam String position,
        @RequestParam Double salary,
        @RequestParam Long departmentId) {
        Employee employee = companyService.updateEmployee(id, firstName, lastName,
            position, salary, departmentId);
        return ResponseEntity.ok(employee);
    }

    @DeleteMapping("/employees/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        companyService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/projections/employees")
    public ResponseEntity<List<EmployeeProjection>> getAllEmployeeProjections() {
        List<EmployeeProjection> projections = companyService.getAllEmployeeProjections();
        return ResponseEntity.ok(projections);
    }

    @GetMapping("/projections/departments/{departmentId}/employees")
    public ResponseEntity<List<EmployeeProjection>> getEmployeesByDepartment(
        @PathVariable Long departmentId) {
        List<EmployeeProjection> projections = companyService.getEmployeesByDepartment(
            departmentId);
        return ResponseEntity.ok(projections);
    }

    @GetMapping("/projections/employees/salary")
    public ResponseEntity<List<EmployeeProjection>> getEmployeesWithSalaryGreaterThan(
        @RequestParam Double minSalary) {
        List<EmployeeProjection> projections =
            companyService.getEmployeesWithSalaryGreaterThan(minSalary);
        return ResponseEntity.ok(projections);
    }

    @GetMapping("/projections/employees/lastname/{lastName}")
    public ResponseEntity<List<EmployeeProjection>> getEmployeesByLastName(
        @PathVariable String lastName) {
        List<EmployeeProjection> projections = companyService.getEmployeesByLastName(lastName);
        return ResponseEntity.ok(projections);
    }
}
