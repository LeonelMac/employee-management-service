package com.example.employee.application.port.out;
import com.example.employee.domain.model.Employee;
import java.util.*;
public interface EmployeeRepository {
    Optional<Employee> findById(long id);
    List<Employee> findAll(Integer page, Integer size);
    List<Employee> search(String name, Integer page, Integer size);
    Employee insert(Employee employee);
    Employee update(Employee employee);
    void delete(long id);
}
