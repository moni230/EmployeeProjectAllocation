package com.example.employeemanager.service;
import com.example.employeemanager.model.Project;
import com.example.employeemanager.repository.ProjectAssignmentRepository;
import com.example.employeemanager.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectAssignmentRepository assignmentRepository;

    public ProjectService(ProjectRepository projectRepository,
                          ProjectAssignmentRepository assignmentRepository) {
        this.projectRepository = projectRepository;
        this.assignmentRepository = assignmentRepository;
    }

    @Transactional(readOnly = true)
    public List<Project> findAll() {
        return projectRepository.findAllByOrderByProjectNameAsc();
    }

    @Transactional(readOnly = true)
    public Project findById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Project was not found."));
    }

    @Transactional
    public Project save(Project project) {
        project.setProjectName(project.getProjectName().trim());
        project.setRequiredSkills(project.getRequiredSkills().trim());
        projectRepository.findAllByOrderByProjectNameAsc().stream()
                .filter(existing -> existing.getProjectName().equalsIgnoreCase(project.getProjectName()))
                .filter(existing -> !existing.getId().equals(project.getId()))
                .findFirst()
                .ifPresent(existing -> {
                    throw new IllegalArgumentException("A project with this name already exists.");
                });

        return projectRepository.save(project);
    }
    @Transactional
    public void delete(Long id) {
        if (assignmentRepository.countByProject_Id(id) > 0) {
            throw new IllegalStateException("Remove this project's assignments before deleting it.");
        }
        projectRepository.deleteById(id);
    }
}