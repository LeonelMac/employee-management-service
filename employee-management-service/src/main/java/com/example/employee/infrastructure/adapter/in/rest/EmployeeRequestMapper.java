package com.example.employee.infrastructure.adapter.in.rest;
import com.example.employee.application.model.*;
import com.example.employee.domain.exception.InvalidEmployeeException;
import com.example.employee.domain.model.Gender;
import com.fasterxml.jackson.databind.JsonNode;
import java.time.*;
import java.time.format.*;
import java.util.*;
import jakarta.enterprise.context.ApplicationScoped;
@ApplicationScoped
public class EmployeeRequestMapper {
    private static final Set<String> FIELDS=Set.of("firstName","middleName","lastName","maternalLastName","age","gender","birthDate","position","active");
    private static final DateTimeFormatter DATE=DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);
    List<EmployeeCommand> create(JsonNode input) {
        if(input==null || input.isNull()) throw invalid("Request body is required");
        if(!input.isArray()) return List.of(merge(input,empty()));
        if(input.size()>100) throw invalid("Batch must contain at most 100 employees");
        List<EmployeeCommand> commands=new ArrayList<>();
        input.forEach(node -> commands.add(merge(node,empty()))); return commands;
    }
    EmployeeUpdate update(JsonNode node) {
        check(node);
        if(node.isEmpty()) throw invalid("At least one field is required");
        return new EmployeeUpdate(old -> merge(node,old));
    }
    private EmployeeCommand empty() { return new EmployeeCommand(null,null,null,null,null,null,null,null,true); }
    private EmployeeCommand merge(JsonNode n,EmployeeCommand old) {
        check(n);
        return new EmployeeCommand(string(n,"firstName",old.firstName()),string(n,"middleName",old.middleName()),
            string(n,"lastName",old.lastName()),string(n,"maternalLastName",old.maternalLastName()),
            age(n),gender(n,old.gender()),birth(n,old.birthDate()),string(n,"position",old.position()),active(n,old.active()));
    }
    private void check(JsonNode n) {
        if(n==null || !n.isObject()) throw invalid("Expected an employee object");
        n.fieldNames().forEachRemaining(field -> { if(!FIELDS.contains(field)) throw invalid("Unknown or read-only field"); });
    }
    private String string(JsonNode n,String field,String old) {
        if(!n.has(field)) return old;
        JsonNode value=n.get(field); if(value.isNull()) return null;
        if(!value.isTextual()) throw invalid(field + " must be a string"); return value.textValue();
    }
    private Integer age(JsonNode n) {
        if(!n.has("age")) return null;
        JsonNode value=n.get("age"); if(!value.isIntegralNumber() || !value.canConvertToInt() || value.intValue()<0) throw invalid("age must be a non-negative integer");
        return value.intValue();
    }
    private Boolean active(JsonNode n,Boolean old) {
        if(!n.has("active")) return old;
        if(!n.get("active").isBoolean()) throw invalid("active must be boolean"); return n.get("active").booleanValue();
    }
    private Gender gender(JsonNode n,Gender old) {
        if(!n.has("gender")) return old;
        String value=string(n,"gender",null); if(value==null) throw invalid("gender is required");
        try { return Gender.valueOf(value); } catch(IllegalArgumentException e) { throw invalid("Invalid gender"); }
    }
    private LocalDate birth(JsonNode n,LocalDate old) {
        if(!n.has("birthDate")) return old;
        String value=string(n,"birthDate",null); if(value==null) throw invalid("birthDate is required");
        try { return LocalDate.parse(value,DATE); } catch(DateTimeParseException e) { throw invalid("birthDate must use dd-MM-yyyy and be valid"); }
    }
    private InvalidEmployeeException invalid(String message) { return new InvalidEmployeeException(message); }
}
