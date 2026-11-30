package com.example.employee.domain.model;
import java.time.*;
public record Employee(Long id, String firstName, String middleName, String lastName,
        String maternalLastName, Gender gender, LocalDate birthDate, String position,
        LocalDateTime createdAt, boolean active, Long version) {
    public int age(Clock clock) {
        return Period.between(birthDate, LocalDate.now(clock)).getYears();
    }
}
