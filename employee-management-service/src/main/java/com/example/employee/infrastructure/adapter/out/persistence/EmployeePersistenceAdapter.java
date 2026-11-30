package com.example.employee.infrastructure.adapter.out.persistence;
import com.example.employee.application.port.out.EmployeeRepository;
import com.example.employee.domain.exception.EmployeeNotFoundException;
import com.example.employee.domain.model.Employee;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.panache.common.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.OptimisticLockException;
import java.util.*;
@ApplicationScoped
public class EmployeePersistenceAdapter implements EmployeeRepository {
    private final EmployeePanacheRepository repository;
    @Inject public EmployeePersistenceAdapter(EmployeePanacheRepository repository) { this.repository=repository; }
    @Override public Optional<Employee> findById(long id) { return repository.findByIdOptional(id).map(EmployeePersistenceMapper::toDomain); }
    @Override public List<Employee> findAll(Integer page, Integer size) { return result(repository.findAll(Sort.by("id")),page,size); }
    @Override public List<Employee> search(String name,Integer page,Integer size) {
        return result(repository.find("locate(lower(?1), lower(concat(firstName, ' ', coalesce(middleName, '')))) > 0", Sort.by("id"),name),page,size);
    }
    @Override public Employee insert(Employee employee) {
        EmployeeEntity entity=new EmployeeEntity(); EmployeePersistenceMapper.copy(employee,entity);
        repository.persistAndFlush(entity); return EmployeePersistenceMapper.toDomain(entity);
    }
    @Override public Employee update(Employee employee) {
        EmployeeEntity entity=repository.findByIdOptional(employee.id()).orElseThrow(() -> new EmployeeNotFoundException("Employee was not found"));
        if (!Objects.equals(entity.version,employee.version())) throw new OptimisticLockException("Employee was modified concurrently");
        EmployeePersistenceMapper.copy(employee,entity); repository.flush(); return EmployeePersistenceMapper.toDomain(entity);
    }
    @Override public void delete(long id) {
        EmployeeEntity entity=repository.findByIdOptional(id).orElseThrow(() -> new EmployeeNotFoundException("Employee was not found"));
        repository.delete(entity); repository.flush();
    }
    private List<Employee> result(PanacheQuery<EmployeeEntity> query,Integer page,Integer size) {
        if(page!=null) query.page(Page.of(page,size));
        return query.list().stream().map(EmployeePersistenceMapper::toDomain).toList();
    }
}
