package com.example.employee.application.port.in;
import com.example.employee.application.model.*;
import com.example.employee.domain.model.Employee;
import java.util.List;
public interface EmployeeMutation {
    List<Employee> create(List<EmployeeCommand> commands);
    Employee update(long id, EmployeeUpdate update);
    void delete(long id);
}
