package com.example.employee.infrastructure.adapter.out.persistence;
import com.example.employee.domain.model.Gender;
import jakarta.persistence.*;
import java.time.*;
@Entity @Table(name="employees")
public class EmployeeEntity {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(name="first_name", nullable=false, length=100) public String firstName;
    @Column(name="middle_name", length=100) public String middleName;
    @Column(name="last_name", nullable=false, length=100) public String lastName;
    @Column(name="maternal_last_name", length=100) public String maternalLastName;
    @Enumerated(EnumType.STRING) @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.VARCHAR) @Column(nullable=false, length=20) public Gender gender;
    @Column(name="birth_date", nullable=false) public LocalDate birthDate;
    @Column(nullable=false, length=150) public String position;
    @Column(name="created_at", nullable=false, updatable=false) public LocalDateTime createdAt;
    @Column(nullable=false) public boolean active;
    @Version @Column(nullable=false) public Long version;
}
