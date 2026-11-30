package com.example.employee.application.model;
import java.util.function.UnaryOperator;
public record EmployeeUpdate(UnaryOperator<EmployeeCommand> merge) {}
