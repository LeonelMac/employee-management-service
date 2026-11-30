package com.example.employee.infrastructure.config;
import com.example.employee.application.port.out.EmployeeRepository;
import com.example.employee.application.usecase.EmployeeService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import java.time.Clock;
@ApplicationScoped
public class EmployeeConfiguration {
    @Produces @ApplicationScoped Clock clock() { return Clock.systemUTC(); }
    @Produces @ApplicationScoped EmployeeService service(EmployeeRepository repository, Clock clock) {
        return new EmployeeService(repository, clock);
    }
}
