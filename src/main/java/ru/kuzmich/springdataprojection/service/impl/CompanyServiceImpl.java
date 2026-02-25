package ru.kuzmich.springdataprojection.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kuzmich.springdataprojection.exception.ResourceDeletionException;
import ru.kuzmich.springdataprojection.exception.ResourceDuplicateException;
import ru.kuzmich.springdataprojection.exception.ResourceNotFoundException;
import ru.kuzmich.springdataprojection.model.Department;
import ru.kuzmich.springdataprojection.model.Employee;
import ru.kuzmich.springdataprojection.projection.EmployeeProjection;
import ru.kuzmich.springdataprojection.repository.DepartmentRepository;
import ru.kuzmich.springdataprojection.repository.EmployeeRepository;
import ru.kuzmich.springdataprojection.service.CompanyService;

@Service
@RequiredArgsConstructor
public class CompanyServiceImpl implements CompanyService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    @Override
    @Transactional
    public Department createDepartment(String name) {
        if (departmentRepository.existsByName(name)) {
            throw new ResourceDuplicateException("Department with name '" + name + "' already exists");
        }
        Department department = new Department(name);
        return departmentRepository.save(department);
    }

    @Override
    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    @Override
    public Department getDepartmentById(Long id) {
        return departmentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + id));
    }

    @Override
    @Transactional
    public Department updateDepartment(Long id, String newName) {
        Department department = getDepartmentById(id);
        department.setName(newName);
        return departmentRepository.save(department);
    }

    @Override
    @Transactional
    public void deleteDepartment(Long id) {
        Department department = getDepartmentById(id);
        if (!department.getEmployees().isEmpty()) {
            throw new ResourceDeletionException("Cannot delete department with existing employees");
        }
        departmentRepository.delete(department);
    }

    @Override
    @Transactional
    public Employee createEmployee(String firstName, String lastName,
        String position, Double salary, Long departmentId) {
        Department department = getDepartmentById(departmentId);
        Employee employee = new Employee();
        employee.setFirstName(firstName);
        employee.setLastName(lastName);
        employee.setPosition(position);
        employee.setSalary(salary);
        employee.setDepartment(department);
        return employeeRepository.save(employee);
    }

    @Override
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    @Override
    public Employee getEmployeeById(Long id) {
        return employeeRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
    }

    @Override
    @Transactional
    public Employee updateEmployee(Long id, String firstName, String lastName,
        String position, Double salary, Long departmentId) {
        Employee employee = getEmployeeById(id);
        Department department = getDepartmentById(departmentId);

        employee.setFirstName(firstName);
        employee.setLastName(lastName);
        employee.setPosition(position);
        employee.setSalary(salary);
        employee.setDepartment(department);

        return employeeRepository.save(employee);
    }

    @Override
    @Transactional
    public void deleteEmployee(Long id) {
        Employee employee = getEmployeeById(id);
        employeeRepository.delete(employee);
    }

    @Override
    public List<EmployeeProjection> getAllEmployeeProjections() {
        return employeeRepository.findAllEmployeeProjections();
    }

    @Override
    public List<EmployeeProjection> getEmployeesByDepartment(Long departmentId) {
        return employeeRepository.findByDepartmentId(departmentId);
    }

    @Override
    public List<EmployeeProjection> getEmployeesWithSalaryGreaterThan(Double minSalary) {
        return employeeRepository.findEmployeesWithSalaryGreaterThan(minSalary);
    }

    @Override
    public List<EmployeeProjection> getEmployeesByLastName(String lastName) {
        return employeeRepository.findByLastName(lastName);
    }
}
