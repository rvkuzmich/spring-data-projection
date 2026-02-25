package ru.kuzmich.springdataprojection.controller;

import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.kuzmich.springdataprojection.exception.ResourceDuplicateException;
import ru.kuzmich.springdataprojection.exception.ResourceNotFoundException;
import ru.kuzmich.springdataprojection.model.Department;
import ru.kuzmich.springdataprojection.model.Employee;
import ru.kuzmich.springdataprojection.projection.EmployeeProjection;
import ru.kuzmich.springdataprojection.service.CompanyService;

@WebMvcTest(CompanyController.class)
class CompanyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CompanyService companyService;

    @Autowired
    private ObjectMapper objectMapper;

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

        testProjection = new TestEmployeeProjection(
            "Ivan", "Ivanov", "Developer", "IT Department"
        );
    }

    @Test
    void createDepartment_ShouldReturnCreatedDepartment() throws Exception {
        String departmentName = "New Department";
        when(companyService.createDepartment(departmentName)).thenReturn(testDepartment);

        mockMvc.perform(post("/api/v1/company/departments")
                .param("name", departmentName))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(1L))
            .andExpect(jsonPath("$.name").value("IT Department"));

        verify(companyService).createDepartment(departmentName);
    }

    @Test
    void getAllDepartments_ShouldReturnListOfDepartments() throws Exception {
        List<Department> departments = Arrays.asList(
            testDepartment,
            new Department(2L, "HR Department", null)
        );
        when(companyService.getAllDepartments()).thenReturn(departments);

        mockMvc.perform(get("/api/v1/company/departments"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(1L))
            .andExpect(jsonPath("$[0].name").value("IT Department"))
            .andExpect(jsonPath("$[1].id").value(2L))
            .andExpect(jsonPath("$[1].name").value("HR Department"));

        verify(companyService).getAllDepartments();
    }

    @Test
    void getDepartmentById_ShouldReturnDepartment() throws Exception {
        when(companyService.getDepartmentById(1L)).thenReturn(testDepartment);

        mockMvc.perform(get("/api/v1/company/departments/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1L))
            .andExpect(jsonPath("$.name").value("IT Department"));

        verify(companyService).getDepartmentById(1L);
    }

    @Test
    void updateDepartment_ShouldReturnUpdatedDepartment() throws Exception {
        String updatedName = "Updated Department";
        testDepartment.setName(updatedName);
        when(companyService.updateDepartment(eq(1L), anyString())).thenReturn(testDepartment);

        mockMvc.perform(put("/api/v1/company/departments/1")
                .param("name", updatedName))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1L))
            .andExpect(jsonPath("$.name").value(updatedName));

        verify(companyService).updateDepartment(1L, updatedName);
    }

    @Test
    void deleteDepartment_ShouldReturnNoContent() throws Exception {
        doNothing().when(companyService).deleteDepartment(1L);

        mockMvc.perform(delete("/api/v1/company/departments/1"))
            .andExpect(status().isNoContent());

        verify(companyService).deleteDepartment(1L);
    }

    @Test
    void createEmployee_ShouldReturnCreatedEmployee() throws Exception {
        when(companyService.createEmployee(
            eq("Ivan"), eq("Ivanov"), eq("Developer"), eq(75000.0), eq(1L)))
            .thenReturn(testEmployee);

        mockMvc.perform(post("/api/v1/company/employees")
                .param("firstName", "Ivan")
                .param("lastName", "Ivanov")
                .param("position", "Developer")
                .param("salary", "75000.0")
                .param("departmentId", "1"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(1L))
            .andExpect(jsonPath("$.firstName").value("Ivan"))
            .andExpect(jsonPath("$.lastName").value("Ivanov"))
            .andExpect(jsonPath("$.position").value("Developer"))
            .andExpect(jsonPath("$.salary").value(75000.0));

        verify(companyService).createEmployee("Ivan", "Ivanov", "Developer", 75000.0, 1L);
    }

    @Test
    void getAllEmployees_ShouldReturnListOfEmployees() throws Exception {
        List<Employee> employees = Arrays.asList(
            testEmployee,
            new Employee(2L, "Petr", "Petrov", "Manager", 85000.0, testDepartment)
        );
        when(companyService.getAllEmployees()).thenReturn(employees);

        mockMvc.perform(get("/api/v1/company/employees"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(1L))
            .andExpect(jsonPath("$[0].firstName").value("Ivan"))
            .andExpect(jsonPath("$[1].id").value(2L))
            .andExpect(jsonPath("$[1].firstName").value("Petr"));

        verify(companyService).getAllEmployees();
    }

    @Test
    void getEmployeeById_ShouldReturnEmployee() throws Exception {
        when(companyService.getEmployeeById(1L)).thenReturn(testEmployee);

        mockMvc.perform(get("/api/v1/company/employees/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1L))
            .andExpect(jsonPath("$.firstName").value("Ivan"))
            .andExpect(jsonPath("$.lastName").value("Ivanov"));

        verify(companyService).getEmployeeById(1L);
    }

    @Test
    void updateEmployee_ShouldReturnUpdatedEmployee() throws Exception {
        testEmployee.setFirstName("Sidor");
        testEmployee.setLastName("Sidorov");
        when(companyService.updateEmployee(eq(1L), anyString(), anyString(), anyString(),
            anyDouble(), anyLong())).thenReturn(testEmployee);

        mockMvc.perform(put("/api/v1/company/employees/1")
                .param("firstName", "Sidor")
                .param("lastName", "Sidorov")
                .param("position", "Senior Developer")
                .param("salary", "95000.0")
                .param("departmentId", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1L))
            .andExpect(jsonPath("$.firstName").value("Sidor"))
            .andExpect(jsonPath("$.lastName").value("Sidorov"));

        verify(companyService).updateEmployee(1L, "Sidor", "Sidorov", "Senior Developer", 95000.0,
            1L);
    }

    @Test
    void deleteEmployee_ShouldReturnNoContent() throws Exception {
        doNothing().when(companyService).deleteEmployee(1L);

        mockMvc.perform(delete("/api/v1/company/employees/1"))
            .andExpect(status().isNoContent());

        verify(companyService).deleteEmployee(1L);
    }


    @Test
    void getAllEmployeeProjections_ShouldReturnListOfProjections() throws Exception {
        EmployeeProjection testProjection = new TestEmployeeProjection(
            "Ivan", "Ivanov", "Developer", "IT Department"
        );

        List<EmployeeProjection> projections = Arrays.asList(testProjection);
        when(companyService.getAllEmployeeProjections()).thenReturn(projections);

        mockMvc.perform(get("/api/v1/company/projections/employees")
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].fullName").value("Ivan Ivanov"))
            .andExpect(jsonPath("$[0].position").value("Developer"))
            .andExpect(jsonPath("$[0].departmentName").value("IT Department"));

        verify(companyService).getAllEmployeeProjections();
    }

    @Test
    void getEmployeesByDepartment_ShouldReturnProjections() throws Exception {
        List<EmployeeProjection> projections = Arrays.asList(testProjection);
        when(companyService.getEmployeesByDepartment(1L)).thenReturn(projections);

        mockMvc.perform(get("/api/v1/company/projections/departments/1/employees"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].fullName").value("Ivan Ivanov"))
            .andExpect(jsonPath("$[0].departmentName").value("IT Department"));

        verify(companyService).getEmployeesByDepartment(1L);
    }

    @Test
    void getEmployeesWithSalaryGreaterThan_ShouldReturnProjections() throws Exception {
        List<EmployeeProjection> projections = Arrays.asList(testProjection);
        when(companyService.getEmployeesWithSalaryGreaterThan(70000.0)).thenReturn(projections);

        mockMvc.perform(get("/api/v1/company/projections/employees/salary")
                .param("minSalary", "70000.0"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].fullName").value("Ivan Ivanov"))
            .andExpect(jsonPath("$[0].position").value("Developer"));

        verify(companyService).getEmployeesWithSalaryGreaterThan(70000.0);
    }

    @Test
    void getEmployeesByLastName_ShouldReturnProjections() throws Exception {
        List<EmployeeProjection> projections = Arrays.asList(testProjection);
        when(companyService.getEmployeesByLastName("Ivanov")).thenReturn(projections);

        mockMvc.perform(get("/api/v1/company/projections/employees/lastname/Ivanov"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].fullName").value("Ivan Ivanov"))
            .andExpect(jsonPath("$[0].lastName").value("Ivanov"));

        verify(companyService).getEmployeesByLastName("Ivanov");
    }

    @Test
    void createDepartment_WhenNameExists_ShouldReturnError() throws Exception {
        String departmentName = "Existing Department";
        when(companyService.createDepartment(departmentName))
            .thenThrow(new ResourceDuplicateException(
                "Department with name '" + departmentName + "' already exists"));

        mockMvc.perform(post("/api/v1/company/departments")
                .param("name", departmentName))
            .andExpect(status().isBadRequest());

        verify(companyService).createDepartment(departmentName);
    }

    @Test
    void getDepartmentById_WhenNotFound_ShouldReturnError() throws Exception {
        when(companyService.getDepartmentById(99L))
            .thenThrow(new ResourceNotFoundException("Department not found with id: 99"));

        mockMvc.perform(get("/api/v1/company/departments/99"))
            .andExpect(status().isNotFound());

        verify(companyService).getDepartmentById(99L);
    }

    private static class TestEmployeeProjection implements EmployeeProjection {

        private final String firstName;
        private final String lastName;
        private final String position;
        private final String departmentName;

        public TestEmployeeProjection(String firstName, String lastName,
            String position, String departmentName) {
            this.firstName = firstName;
            this.lastName = lastName;
            this.position = position;
            this.departmentName = departmentName;
        }

        @Override
        public String getFirstName() {
            return firstName;
        }

        @Override
        public String getLastName() {
            return lastName;
        }

        @Override
        public String getPosition() {
            return position;
        }

        @Override
        public String getDepartmentName() {
            return departmentName;
        }
    }
}