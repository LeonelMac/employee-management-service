package com.example.employee.application.port.in;
import com.example.employee.domain.model.Employee;
import java.util.List;
public interface EmployeeQuery {
    Employee get(long id);
    List<Employee> list(Integer page, Integer size);
    List<Employee> search(String name, Integer page, Integer size);
}
