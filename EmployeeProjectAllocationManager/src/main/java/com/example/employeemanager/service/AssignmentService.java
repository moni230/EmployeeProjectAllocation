package com.example.employeemanager.service;

import com.example.employeemanager.model.Employee;
import com.example.employeemanager.model.Project;
import com.example.employeemanager.model.ProjectAssignment;
import com.example.employeemanager.repository.EmployeeRepository;
import com.example.employeemanager.repository.ProjectAssignmentRepository;
import com.example.employeemanager.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
public class AssignmentService {

    private final EmployeeRepository employeeRepository;
    private final ProjectRepository projectRepository;
    private final ProjectAssignmentRepository assignmentRepository;

    public AssignmentService(EmployeeRepository employeeRepository,
                             ProjectRepository projectRepository,
                             ProjectAssignmentRepository assignmentRepository) {
        this.employeeRepository = employeeRepository;
        this.projectRepository = projectRepository;
        this.assignmentRepository = assignmentRepository;
    }

    @Transactional(readOnly = true)
    public List<Employee> findUnassignedEmployeesWithSkill(String skill) {
        String searchedSkill = skill.trim();
        return employeeRepository.findAllUnassigned().stream()
                .filter(employee -> Arrays.stream(employee.getSkills().split(","))
                        .map(String::trim)
                        .anyMatch(employeeSkill -> employeeSkill.equalsIgnoreCase(searchedSkill)))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProjectAssignment> findAssignmentsForProject(Long projectId) {
        return assignmentRepository.findByProject_IdOrderByAssignedAtDesc(projectId);
    }

    @Transactional
    public void assign(Long employeeId, Long projectId) {
        if (assignmentRepository.existsByEmployee_Id(employeeId)) {
            throw new IllegalStateException("This employee already has an active project assignment.");
        }

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Employee was not found."));
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project was not found."));

        ProjectAssignment assignment = new ProjectAssignment();
        assignment.setEmployee(employee);
        assignment.setProject(project);
        assignmentRepository.save(assignment);
    }

    @Transactional
    public void unassign(Long assignmentId) {
        if (!assignmentRepository.existsById(assignmentId)) {
            throw new IllegalArgumentException("Assignment was not found.");
        }
        assignmentRepository.deleteById(assignmentId);
    }
}
