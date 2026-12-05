package com.example.employeemanager.repository;

import com.example.employeemanager.model.ProjectAssignment;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectAssignmentRepository extends JpaRepository<ProjectAssignment, Long> {

    boolean existsByEmployee_Id(Long employeeId);

    long countByProject_Id(Long projectId);

    @EntityGraph(attributePaths = {"employee", "project"})
    List<ProjectAssignment> findByProject_IdOrderByAssignedAtDesc(Long projectId);
}
