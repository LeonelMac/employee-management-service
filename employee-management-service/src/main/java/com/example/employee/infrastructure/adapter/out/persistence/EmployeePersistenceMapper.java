package com.example.employee.infrastructure.adapter.out.persistence;
import com.example.employee.domain.model.Employee;
final class EmployeePersistenceMapper {
    private EmployeePersistenceMapper() {}
    static Employee toDomain(EmployeeEntity e) {
        return new Employee(e.id,e.firstName,e.middleName,e.lastName,e.maternalLastName,e.gender,e.birthDate,e.position,e.createdAt,e.active,e.version);
    }
    static void copy(Employee source, EmployeeEntity target) {
        target.firstName=source.firstName(); target.middleName=source.middleName(); target.lastName=source.lastName();
        target.maternalLastName=source.maternalLastName(); target.gender=source.gender(); target.birthDate=source.birthDate();
        target.position=source.position(); target.createdAt=source.createdAt(); target.active=source.active();
    }
}
