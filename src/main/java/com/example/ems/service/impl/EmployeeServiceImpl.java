package com.example.ems.service.impl;

import com.example.ems.dto.EmployeeDto;
import com.example.ems.entity.Employee;
import com.example.ems.exception.EmailAlreadyExistsException;
import com.example.ems.exception.ResourceNotFoundException;
import com.example.ems.repository.EmployeeRepository;
import com.example.ems.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;

    @Override
    @Transactional
    public EmployeeDto createEmployee(EmployeeDto employeeDto) {
        log.info("Creating new employee with email: {}", employeeDto.getEmail());

        if (employeeRepository.existsByEmail(employeeDto.getEmail())) {
            log.error("Email {} already exists in system", employeeDto.getEmail());
            throw new EmailAlreadyExistsException("Employee already exists with given email: " + employeeDto.getEmail());
        }

        Employee employee = mapToEntity(employeeDto);
        Employee savedEmployee = employeeRepository.save(employee);
        log.info("Successfully created employee with id: {}", savedEmployee.getId());

        return mapToDto(savedEmployee);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeDto getEmployeeById(Long employeeId) {
        log.info("Fetching employee with id: {}", employeeId);

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> {
                    log.error("Employee not found with id: {}", employeeId);
                    return new ResourceNotFoundException("Employee", "id", employeeId);
                });

        return mapToDto(employee);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeDto> getAllEmployees() {
        log.info("Fetching all employees");

        List<Employee> employees = employeeRepository.findAll();
        return employees.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public EmployeeDto updateEmployee(Long employeeId, EmployeeDto updatedEmployeeDto) {
        log.info("Updating employee with id: {}", employeeId);

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> {
                    log.error("Employee not found with id: {}", employeeId);
                    return new ResourceNotFoundException("Employee", "id", employeeId);
                });

        // Check if updated email is already taken by another employee
        Optional<Employee> existingEmailEmployee = employeeRepository.findByEmail(updatedEmployeeDto.getEmail());
        if (existingEmailEmployee.isPresent() && !existingEmailEmployee.get().getId().equals(employeeId)) {
            log.error("Cannot update email to {} as it is already used by another employee", updatedEmployeeDto.getEmail());
            throw new EmailAlreadyExistsException("Email address already in use by another employee: " + updatedEmployeeDto.getEmail());
        }

        employee.setFirstName(updatedEmployeeDto.getFirstName());
        employee.setLastName(updatedEmployeeDto.getLastName());
        employee.setEmail(updatedEmployeeDto.getEmail());
        employee.setDepartment(updatedEmployeeDto.getDepartment());
        employee.setSalary(updatedEmployeeDto.getSalary());
        employee.setJoiningDate(updatedEmployeeDto.getJoiningDate());

        Employee updatedEmployee = employeeRepository.save(employee);
        log.info("Successfully updated employee with id: {}", updatedEmployee.getId());

        return mapToDto(updatedEmployee);
    }

    @Override
    @Transactional
    public void deleteEmployee(Long employeeId) {
        log.info("Deleting employee with id: {}", employeeId);

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> {
                    log.error("Employee not found for deletion with id: {}", employeeId);
                    return new ResourceNotFoundException("Employee", "id", employeeId);
                });

        employeeRepository.delete(employee);
        log.info("Successfully deleted employee with id: {}", employeeId);
    }

    // Helper mapper methods
    private EmployeeDto mapToDto(Employee employee) {
        return EmployeeDto.builder()
                .id(employee.getId())
                .firstName(employee.getFirstName())
                .lastName(employee.getLastName())
                .email(employee.getEmail())
                .department(employee.getDepartment())
                .salary(employee.getSalary())
                .joiningDate(employee.getJoiningDate())
                .build();
    }

    private Employee mapToEntity(EmployeeDto employeeDto) {
        return Employee.builder()
                .id(employeeDto.getId())
                .firstName(employeeDto.getFirstName())
                .lastName(employeeDto.getLastName())
                .email(employeeDto.getEmail())
                .department(employeeDto.getDepartment())
                .salary(employeeDto.getSalary())
                .joiningDate(employeeDto.getJoiningDate())
                .build();
    }
}
