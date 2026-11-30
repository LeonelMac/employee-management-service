package com.example.employee.application.model;
import com.example.employee.domain.model.Gender;
import java.time.LocalDate;
public record EmployeeCommand(String firstName, String middleName, String lastName,
        String maternalLastName, Integer age, Gender gender, LocalDate birthDate,
        String position, Boolean active) {}
