package ru.kuzmich.springdataprojection.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.kuzmich.springdataprojection.model.Employee;
import ru.kuzmich.springdataprojection.projection.EmployeeProjection;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    List<EmployeeProjection> findByDepartmentId(Long departmentId);

    @Query("SELECT e.firstName AS firstName, e.lastName AS lastName, " +
           "e.position AS position, d.name AS departmentName " +
           "FROM Employee e JOIN e.department d " +
           "WHERE e.salary > :minSalary")
    List<EmployeeProjection> findEmployeesWithSalaryGreaterThan(
        @Param("minSalary") Double minSalary);

    @Query("SELECT e.firstName AS firstName, e.lastName AS lastName, " +
           "e.position AS position, d.name AS departmentName " +
           "FROM Employee e JOIN e.department d")
    List<EmployeeProjection> findAllEmployeeProjections();

    @Query("SELECT e.firstName AS firstName, e.lastName AS lastName, " +
           "e.position AS position, d.name AS departmentName " +
           "FROM Employee e JOIN e.department d " +
           "WHERE e.lastName = :lastName")
    List<EmployeeProjection> findByLastName(@Param("lastName") String lastName);
}
