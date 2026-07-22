package com.example.ems.service;

import com.example.ems.dto.EmployeeDto;
import com.example.ems.entity.Employee;
import com.example.ems.exception.EmailAlreadyExistsException;
import com.example.ems.exception.ResourceNotFoundException;
import com.example.ems.repository.EmployeeRepository;
import com.example.ems.service.impl.EmployeeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willDoNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Employee employee;
    private EmployeeDto employeeDto;

    @BeforeEach
    void setUp() {
        employee = Employee.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .department("Engineering")
                .salary(85000.0)
                .joiningDate(LocalDate.of(2023, 1, 15))
                .build();

        employeeDto = EmployeeDto.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .department("Engineering")
                .salary(85000.0)
                .joiningDate(LocalDate.of(2023, 1, 15))
                .build();
    }

    @Test
    @DisplayName("Test create employee - Success")
    void givenEmployeeDto_whenSaveEmployee_thenReturnEmployeeDto() {
        given(employeeRepository.existsByEmail(employeeDto.getEmail())).willReturn(false);
        given(employeeRepository.save(any(Employee.class))).willReturn(employee);

        EmployeeDto savedDto = employeeService.createEmployee(employeeDto);

        assertThat(savedDto).isNotNull();
        assertThat(savedDto.getId()).isEqualTo(1L);
        assertThat(savedDto.getEmail()).isEqualTo("john.doe@example.com");
        verify(employeeRepository).save(any(Employee.class));
    }

    @Test
    @DisplayName("Test create employee - Duplicate Email Exception")
    void givenExistingEmail_whenCreateEmployee_thenThrowsEmailAlreadyExistsException() {
        given(employeeRepository.existsByEmail(employeeDto.getEmail())).willReturn(true);

        assertThrows(EmailAlreadyExistsException.class, () -> employeeService.createEmployee(employeeDto));

        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    @DisplayName("Test get employee by ID - Success")
    void givenEmployeeId_whenGetEmployeeById_thenReturnEmployeeDto() {
        given(employeeRepository.findById(1L)).willReturn(Optional.of(employee));

        EmployeeDto foundDto = employeeService.getEmployeeById(1L);

        assertThat(foundDto).isNotNull();
        assertThat(foundDto.getFirstName()).isEqualTo("John");
    }

    @Test
    @DisplayName("Test get employee by ID - Resource NotFound Exception")
    void givenInvalidEmployeeId_whenGetEmployeeById_thenThrowsResourceNotFoundException() {
        given(employeeRepository.findById(99L)).willReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> employeeService.getEmployeeById(99L));
    }

    @Test
    @DisplayName("Test get all employees - Success")
    void whenGetAllEmployees_thenReturnEmployeeList() {
        Employee employee2 = Employee.builder()
                .id(2L)
                .firstName("Jane")
                .lastName("Smith")
                .email("jane.smith@example.com")
                .department("HR")
                .salary(75000.0)
                .joiningDate(LocalDate.of(2023, 3, 1))
                .build();

        given(employeeRepository.findAll()).willReturn(List.of(employee, employee2));

        List<EmployeeDto> employeeList = employeeService.getAllEmployees();

        assertThat(employeeList).isNotNull();
        assertThat(employeeList).hasSize(2);
    }

    @Test
    @DisplayName("Test update employee - Success")
    void givenUpdatedEmployeeDto_whenUpdateEmployee_thenReturnUpdatedDto() {
        given(employeeRepository.findById(1L)).willReturn(Optional.of(employee));
        given(employeeRepository.findByEmail(employeeDto.getEmail())).willReturn(Optional.of(employee));
        given(employeeRepository.save(any(Employee.class))).willReturn(employee);

        employeeDto.setFirstName("John Updated");

        EmployeeDto updatedDto = employeeService.updateEmployee(1L, employeeDto);

        assertThat(updatedDto).isNotNull();
        assertThat(updatedDto.getFirstName()).isEqualTo("John Updated");
        verify(employeeRepository).save(any(Employee.class));
    }

    @Test
    @DisplayName("Test delete employee - Success")
    void givenEmployeeId_whenDeleteEmployee_thenEmployeeIsDeleted() {
        given(employeeRepository.findById(1L)).willReturn(Optional.of(employee));
        willDoNothing().given(employeeRepository).delete(employee);

        employeeService.deleteEmployee(1L);

        verify(employeeRepository).delete(employee);
    }

    @Test
    @DisplayName("Test delete employee - Resource NotFound Exception")
    void givenInvalidEmployeeId_whenDeleteEmployee_thenThrowsResourceNotFoundException() {
        given(employeeRepository.findById(99L)).willReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> employeeService.deleteEmployee(99L));

        verify(employeeRepository, never()).delete(any(Employee.class));
    }
}
