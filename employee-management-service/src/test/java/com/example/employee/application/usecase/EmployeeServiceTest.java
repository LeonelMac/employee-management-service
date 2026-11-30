package com.example.employee.application.usecase;
import com.example.employee.application.model.*;
import com.example.employee.application.port.out.EmployeeRepository;
import com.example.employee.domain.exception.*;
import com.example.employee.domain.model.*;
import org.junit.jupiter.api.*;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class EmployeeServiceTest {
    private EmployeeRepository repository; private EmployeeService service;
    private final Clock clock=Clock.fixed(Instant.parse("2026-11-27T12:00:00Z"),ZoneOffset.UTC);
    @BeforeEach void setup() { repository=mock(EmployeeRepository.class); service=new EmployeeService(repository,clock); }
    private EmployeeCommand command(Integer age) { return new EmployeeCommand(" Ana ",null,"Lopez",null,age,Gender.FEMALE,LocalDate.of(2000,11,28),"Engineer",null); }
    private Employee existing() { return new Employee(1L,"Ana",null,"Lopez",null,Gender.FEMALE,LocalDate.of(2000,11,28),"Engineer",LocalDateTime.now(clock),true,0L); }
    @Test void createsAndNormalizesEmployee() {
        when(repository.insert(any())).thenAnswer(i -> i.getArgument(0));
        Employee result=service.create(List.of(command(25))).get(0);
        assertEquals("Ana",result.firstName()); assertEquals(25,result.age(clock)); assertTrue(result.active()); assertEquals(LocalDateTime.now(clock),result.createdAt());
    }
    @Test void validatesEntireBatchBeforeWriting() { assertThrows(InvalidEmployeeException.class,() -> service.create(List.of(command(25),command(26)))); verifyNoInteractions(repository); }
    @Test void rejectsEmptyBatch() { assertThrows(InvalidEmployeeException.class,() -> service.create(List.of())); verifyNoInteractions(repository); }
    @Test void rejectsInvalidPagination() { assertThrows(InvalidEmployeeException.class,() -> service.list(0,null)); verifyNoInteractions(repository); }
    @Test void rejectsFutureBirthDate() { var c=new EmployeeCommand("Ana",null,"Lopez",null,null,Gender.FEMALE,LocalDate.of(2027,1,1),"Engineer",true); assertThrows(InvalidEmployeeException.class,() -> service.create(List.of(c))); verifyNoInteractions(repository); }
    @Test void rejectsMissingEmployee() { when(repository.findById(1)).thenReturn(Optional.empty()); assertThrows(EmployeeNotFoundException.class,() -> service.get(1)); }
    @Test void updatesAndPreservesMetadata() { when(repository.findById(1)).thenReturn(Optional.of(existing())); when(repository.update(any())).thenAnswer(i -> i.getArgument(0));
        Employee result=service.update(1,new EmployeeUpdate(old -> new EmployeeCommand(old.firstName(),old.middleName(),old.lastName(),old.maternalLastName(),null,old.gender(),old.birthDate(),"Architect",false)));
        assertEquals("Architect",result.position()); assertEquals(existing().createdAt(),result.createdAt()); assertFalse(result.active()); assertEquals(0L,result.version()); }
    @Test void deletesExistingEmployee() { when(repository.findById(1)).thenReturn(Optional.of(existing())); service.delete(1); verify(repository).delete(1); }
    @Test void delegatesSearch() { when(repository.search("Ana",0,10)).thenReturn(List.of(existing())); assertEquals(1,service.search(" Ana ",0,10).size()); }
    @Test void delegatesList() { when(repository.findAll(null,null)).thenReturn(List.of(existing())); assertEquals(1,service.list(null,null).size()); }
}
