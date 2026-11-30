package com.example.employee.application.usecase;
import com.example.employee.application.model.*;
import com.example.employee.application.port.in.*;
import com.example.employee.application.port.out.EmployeeRepository;
import com.example.employee.domain.exception.*;
import com.example.employee.domain.model.Employee;
import java.time.*;
import java.util.*;
public class EmployeeService implements EmployeeQuery, EmployeeMutation {
    public static final int MAX_BATCH = 100;
    public static final int MAX_PAGE_SIZE = 200;
    private final EmployeeRepository repository;
    private final Clock clock;
    public EmployeeService(EmployeeRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }
    @Override public Employee get(long id) {
        if (id <= 0) throw new InvalidEmployeeException("ID must be positive");
        return repository.findById(id).orElseThrow(() -> new EmployeeNotFoundException("Employee " + id + " was not found"));
    }
    @Override public List<Employee> list(Integer page, Integer size) {
        validatePage(page, size);
        return repository.findAll(page, size);
    }
    @Override public List<Employee> search(String name, Integer page, Integer size) {
        validatePage(page, size);
        return repository.search(required(name, 100, "name"), page, size);
    }
    @Override public List<Employee> create(List<EmployeeCommand> commands) {
        if (commands == null || commands.isEmpty() || commands.size() > MAX_BATCH)
            throw new InvalidEmployeeException("Provide between 1 and " + MAX_BATCH + " employees");
        List<Employee> validated = commands.stream().map(c -> build(c, null)).toList();
        return validated.stream().map(repository::insert).toList();
    }
    @Override public Employee update(long id, EmployeeUpdate update) {
        Employee current = get(id);
        EmployeeCommand original = new EmployeeCommand(current.firstName(), current.middleName(), current.lastName(),
                current.maternalLastName(), null, current.gender(), current.birthDate(), current.position(), current.active());
        return repository.update(build(update.merge().apply(original), current));
    }
    @Override public void delete(long id) { get(id); repository.delete(id); }
    private Employee build(EmployeeCommand c, Employee old) {
        if (c == null || c.gender() == null || c.birthDate() == null || c.birthDate().isAfter(LocalDate.now(clock)))
            throw new InvalidEmployeeException("Gender and a non-future birthDate are required");
        if (c.birthDate().getYear() < 1000) throw new InvalidEmployeeException("birthDate must be within the supported database range");
        if (c.age() != null && c.age() != Period.between(c.birthDate(), LocalDate.now(clock)).getYears())
            throw new InvalidEmployeeException("age must match birthDate");
        if (old != null && c.active() == null) throw new InvalidEmployeeException("active cannot be null");
        return new Employee(old == null ? null : old.id(), required(c.firstName(), 100, "firstName"),
                optional(c.middleName(), 100, "middleName"), required(c.lastName(), 100, "lastName"),
                optional(c.maternalLastName(), 100, "maternalLastName"), c.gender(), c.birthDate(),
                required(c.position(), 150, "position"), old == null ? LocalDateTime.now(clock) : old.createdAt(),
                c.active() == null || c.active(), old == null ? null : old.version());
    }
    private static String required(String value, int max, String field) {
        if (value == null || value.isBlank() || value.strip().length() > max)
            throw new InvalidEmployeeException(field + " must contain 1 to " + max + " characters");
        return value.strip();
    }
    private static String optional(String value, int max, String field) {
        return value == null ? null : required(value, max, field);
    }
    private static void validatePage(Integer page, Integer size) {
        if ((page == null) != (size == null) || (page != null && (page < 0 || size < 1 || size > MAX_PAGE_SIZE || (long) page * size > Integer.MAX_VALUE)))
            throw new InvalidEmployeeException("Provide page >= 0 and size between 1 and " + MAX_PAGE_SIZE + " together");
    }
}
