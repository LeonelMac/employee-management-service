package com.example.employee.infrastructure.adapter.in.rest;
import com.example.employee.domain.model.Employee;
import com.example.employee.domain.model.Gender;
import java.time.*;
import java.time.format.DateTimeFormatter;
public record EmployeeResponse(Long id,String firstName,String middleName,String lastName,String maternalLastName,
    int age,Gender gender,String birthDate,String position,String createdAt,boolean active) {
    private static final DateTimeFormatter DATE=DateTimeFormatter.ofPattern("dd-MM-uuuu");
    static EmployeeResponse from(Employee e,Clock clock) {
        return new EmployeeResponse(e.id(),e.firstName(),e.middleName(),e.lastName(),e.maternalLastName(),e.age(clock),e.gender(),
                e.birthDate().format(DATE),e.position(),e.createdAt().toInstant(ZoneOffset.UTC).toString(),e.active());
    }
}
