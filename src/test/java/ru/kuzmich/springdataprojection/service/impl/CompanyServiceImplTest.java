package ru.kuzmich.springdataprojection.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.kuzmich.springdataprojection.exception.ResourceDeletionException;
import ru.kuzmich.springdataprojection.exception.ResourceDuplicateException;
import ru.kuzmich.springdataprojection.exception.ResourceNotFoundException;
import ru.kuzmich.springdataprojection.model.Department;
import ru.kuzmich.springdataprojection.model.Employee;
import ru.kuzmich.springdataprojection.projection.EmployeeProjection;
import ru.kuzmich.springdataprojection.repository.DepartmentRepository;
import ru.kuzmich.springdataprojection.repository.EmployeeRepository;

@ExtendWith(MockitoExtension.class)
class CompanyServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @InjectMocks
    private CompanyServiceImpl companyService;

    private Department testDepartment;
    private Employee testEmployee;
    private EmployeeProjection testProjection;

    @BeforeEach
    void setUp() {
        testDepartment = new Department();
        testDepartment.setId(1L);
        testDepartment.setName("IT Department");

        testEmployee = new Employee();
        testEmployee.setId(1L);
        testEmployee.setFirstName("Ivan");
        testEmployee.setLastName("Ivanov");
        testEmployee.setPosition("Developer");
        testEmployee.setSalary(75000.0);
        testEmployee.setDepartment(testDepartment);

        testProjection = mock(EmployeeProjection.class);
        lenient().when(testProjection.getFirstName()).thenReturn("Ivan");
        lenient().when(testProjection.getLastName()).thenReturn("Ivanov");
        lenient().when(testProjection.getFullName()).thenReturn("Ivan Ivanov");
        lenient().when(testProjection.getPosition()).thenReturn("Developer");
        lenient().when(testProjection.getDepartmentName()).thenReturn("IT Department");
    }

    @Test
    void createDepartment_Success() {
        String departmentName = "New Department";
        when(departmentRepository.existsByName(departmentName)).thenReturn(false);
        when(departmentRepository.save(any(Department.class))).thenAnswer(i -> i.getArgument(0));

        Department result = companyService.createDepartment(departmentName);

        assertNotNull(result);
        assertEquals(departmentName, result.getName());
        verify(departmentRepository).existsByName(departmentName);
        verify(departmentRepository).save(any(Department.class));
    }

    @Test
    void createDepartment_DepartmentAlreadyExists_ThrowsException() {
        String departmentName = "Existing Department";
        when(departmentRepository.existsByName(departmentName)).thenReturn(true);

        RuntimeException exception = assertThrows(ResourceDuplicateException.class,
            () -> companyService.createDepartment(departmentName));

        assertEquals("Department with name '" + departmentName + "' already exists",
            exception.getMessage());
        verify(departmentRepository, never()).save(any(Department.class));
    }

    @Test
    void getAllDepartments_Success() {
        List<Department> departments = Arrays.asList(
            testDepartment,
            new Department(2L, "HR Department", null)
        );
        when(departmentRepository.findAll()).thenReturn(departments);

        List<Department> result = companyService.getAllDepartments();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("IT Department", result.get(0).getName());
        assertEquals("HR Department", result.get(1).getName());
        verify(departmentRepository).findAll();
    }

    @Test
    void getDepartmentById_Success() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(testDepartment));

        Department result = companyService.getDepartmentById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("IT Department", result.getName());
        verify(departmentRepository).findById(1L);
    }

    @Test
    void getDepartmentById_NotFound_ThrowsException() {
        when(departmentRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(ResourceNotFoundException.class,
            () -> companyService.getDepartmentById(99L));

        assertEquals("Department not found with id: 99", exception.getMessage());
        verify(departmentRepository).findById(99L);
    }

    @Test
    void updateDepartment_Success() {
        String newName = "Updated Department";
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(testDepartment));
        when(departmentRepository.save(any(Department.class))).thenReturn(testDepartment);

        Department result = companyService.updateDepartment(1L, newName);

        assertNotNull(result);
        assertEquals(newName, result.getName());
        verify(departmentRepository).findById(1L);
        verify(departmentRepository).save(testDepartment);
    }

    @Test
    void deleteDepartment_Success() {
        testDepartment.setEmployees(Arrays.asList());
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(testDepartment));
        doNothing().when(departmentRepository).delete(testDepartment);

        companyService.deleteDepartment(1L);

        verify(departmentRepository).findById(1L);
        verify(departmentRepository).delete(testDepartment);
    }

    @Test
    void deleteDepartment_WithEmployees_ThrowsException() {
        testDepartment.setEmployees(Arrays.asList(testEmployee));
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(testDepartment));

        RuntimeException exception = assertThrows(ResourceDeletionException.class,
            () -> companyService.deleteDepartment(1L));

        assertEquals("Cannot delete department with existing employees", exception.getMessage());
        verify(departmentRepository, never()).delete(any());
    }

    @Test
    void createEmployee_Success() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(testDepartment));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArgument(0));

        Employee result = companyService.createEmployee(
            "Petr", "Petrov", "Manager", 85000.0, 1L);

        assertNotNull(result);
        assertEquals("Petr", result.getFirstName());
        assertEquals("Petrov", result.getLastName());
        assertEquals("Manager", result.getPosition());
        assertEquals(85000.0, result.getSalary());
        assertEquals(testDepartment, result.getDepartment());
        verify(departmentRepository).findById(1L);
        verify(employeeRepository).save(any(Employee.class));
    }

    @Test
    void getAllEmployees_Success() {
        List<Employee> employees = Arrays.asList(
            testEmployee,
            new Employee(2L, "Petr", "Petrov", "Manager", 85000.0, testDepartment)
        );
        when(employeeRepository.findAll()).thenReturn(employees);

        List<Employee> result = companyService.getAllEmployees();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Ivan", result.get(0).getFirstName());
        assertEquals("Petr", result.get(1).getFirstName());
        verify(employeeRepository).findAll();
    }

    @Test
    void getEmployeeById_Success() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(testEmployee));

        Employee result = companyService.getEmployeeById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Ivan", result.getFirstName());
        assertEquals("Ivanov", result.getLastName());
        verify(employeeRepository).findById(1L);
    }

    @Test
    void getEmployeeById_NotFound_ThrowsException() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(ResourceNotFoundException.class,
            () -> companyService.getEmployeeById(99L));

        assertEquals("Employee not found with id: 99", exception.getMessage());
        verify(employeeRepository).findById(99L);
    }

    @Test
    void updateEmployee_Success() {
        Department newDepartment = new Department(2L, "HR Department", null);
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(testEmployee));
        when(departmentRepository.findById(2L)).thenReturn(Optional.of(newDepartment));
        when(employeeRepository.save(any(Employee.class))).thenReturn(testEmployee);

        Employee result = companyService.updateEmployee(
            1L, "Sidor", "Sidorov", "Senior Developer", 95000.0, 2L);

        assertNotNull(result);
        assertEquals("Sidor", testEmployee.getFirstName());
        assertEquals("Sidorov", testEmployee.getLastName());
        assertEquals("Senior Developer", testEmployee.getPosition());
        assertEquals(95000.0, testEmployee.getSalary());
        assertEquals(newDepartment, testEmployee.getDepartment());
        verify(employeeRepository).findById(1L);
        verify(departmentRepository).findById(2L);
        verify(employeeRepository).save(testEmployee);
    }

    @Test
    void deleteEmployee_Success() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(testEmployee));
        doNothing().when(employeeRepository).delete(testEmployee);

        companyService.deleteEmployee(1L);

        verify(employeeRepository).findById(1L);
        verify(employeeRepository).delete(testEmployee);
    }

    @Test
    void getAllEmployeeProjections_Success() {
        List<EmployeeProjection> projections = Arrays.asList(testProjection);
        when(employeeRepository.findAllEmployeeProjections()).thenReturn(projections);

        List<EmployeeProjection> result = companyService.getAllEmployeeProjections();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Ivan Ivanov", result.get(0).getFullName());
        assertEquals("Developer", result.get(0).getPosition());
        assertEquals("IT Department", result.get(0).getDepartmentName());
        verify(employeeRepository).findAllEmployeeProjections();
    }

    @Test
    void getEmployeesByDepartment_Success() {
        List<EmployeeProjection> projections = Arrays.asList(testProjection);
        when(employeeRepository.findByDepartmentId(1L)).thenReturn(projections);

        List<EmployeeProjection> result = companyService.getEmployeesByDepartment(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Ivan Ivanov", result.get(0).getFullName());
        verify(employeeRepository).findByDepartmentId(1L);
    }

    @Test
    void getEmployeesWithSalaryGreaterThan_Success() {
        List<EmployeeProjection> projections = Arrays.asList(testProjection);
        when(employeeRepository.findEmployeesWithSalaryGreaterThan(70000.0)).thenReturn(
            projections);

        List<EmployeeProjection> result = companyService.getEmployeesWithSalaryGreaterThan(70000.0);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(employeeRepository).findEmployeesWithSalaryGreaterThan(70000.0);
    }

    @Test
    void getEmployeesByLastName_Success() {
        List<EmployeeProjection> projections = Arrays.asList(testProjection);
        when(employeeRepository.findByLastName("Ivanov")).thenReturn(projections);

        List<EmployeeProjection> result = companyService.getEmployeesByLastName("Ivanov");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Ivan Ivanov", result.get(0).getFullName());
        assertEquals("Ivanov", result.get(0).getLastName());
        verify(employeeRepository).findByLastName("Ivanov");
    }
}