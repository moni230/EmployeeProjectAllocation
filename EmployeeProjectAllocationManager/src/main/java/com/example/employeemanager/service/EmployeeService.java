package com.example.employeemanager.service;

import com.example.employeemanager.model.Employee;
import com.example.employeemanager.repository.EmployeeRepository;
import com.example.employeemanager.repository.ProjectAssignmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final ProjectAssignmentRepository assignmentRepository;

    public EmployeeService(EmployeeRepository employeeRepository,
                           ProjectAssignmentRepository assignmentRepository) {
        this.employeeRepository = employeeRepository;
        this.assignmentRepository = assignmentRepository;
    }

    @Transactional(readOnly = true)
    public List<Employee> findAll() {
        return employeeRepository.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public Employee findById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Employee was not found."));
    }

    @Transactional
    public Employee save(Employee employee) {
        employee.setName(employee.getName().trim());
        employee.setEmail(employee.getEmail().trim().toLowerCase(Locale.ROOT));
        employee.setDesignation(employee.getDesignation().trim());
        employee.setSkills(employee.getSkills().trim());

        employeeRepository.findByEmailIgnoreCase(employee.getEmail())
                .filter(existing -> !existing.getId().equals(employee.getId()))
                .ifPresent(existing -> {
                    throw new IllegalArgumentException("An employee with this email already exists.");
                });

        return employeeRepository.save(employee);
    }

    @Transactional
    public Employee saveOrUpdateByEmail(Employee employee) {
        employeeRepository.findByEmailIgnoreCase(employee.getEmail().trim())
                .ifPresent(existing -> employee.setId(existing.getId()));
        return save(employee);
    }

    @Transactional
    public void delete(Long id) {
        if (assignmentRepository.existsByEmployee_Id(id)) {
            throw new IllegalStateException("Unassign this employee from their project before deleting them.");
        }
        employeeRepository.deleteById(id);
    }
}
