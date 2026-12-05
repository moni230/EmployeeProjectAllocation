package com.example.employeemanager.controller;

import com.example.employeemanager.model.Project;
import com.example.employeemanager.service.AssignmentService;
import com.example.employeemanager.service.ProjectService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/assignments")
public class AssignmentController {

    private final ProjectService projectService;
    private final AssignmentService assignmentService;

    public AssignmentController(ProjectService projectService, AssignmentService assignmentService) {
        this.projectService = projectService;
        this.assignmentService = assignmentService;
    }

    @GetMapping
    public String showAssignments(@RequestParam(required = false) Long projectId,
                                  @RequestParam(required = false) String skill,
                                  Model model) {
        Project selectedProject = null;
        if (projectId != null) {
            try {
                selectedProject = projectService.findById(projectId);
            } catch (IllegalArgumentException ignored) {
                // A deleted or invalid project simply leaves the selection blank.
            }
        }

        model.addAttribute("projects", projectService.findAll());
        model.addAttribute("selectedProject", selectedProject);
        model.addAttribute("selectedProjectId", selectedProject == null ? null : selectedProject.getId());
        model.addAttribute("skill", skill == null ? "" : skill);
        model.addAttribute("searchPerformed", selectedProject != null && skill != null && !skill.isBlank());

        if (selectedProject != null) {
            model.addAttribute("assignedEmployees", assignmentService.findAssignmentsForProject(selectedProject.getId()));
            if (skill != null && !skill.isBlank()) {
                model.addAttribute("matchingEmployees", assignmentService.findUnassignedEmployeesWithSkill(skill));
            }
        }
        return "assignments";
    }

    @PostMapping("/assign")
    public String assignEmployee(@RequestParam Long employeeId,
                                 @RequestParam Long projectId,
                                 RedirectAttributes redirectAttributes) {
        try {
            assignmentService.assign(employeeId, projectId);
            redirectAttributes.addFlashAttribute("successMessage", "Employee assigned to the project.");
        } catch (IllegalStateException | IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        }
        return "redirect:/assignments?projectId=" + projectId;
    }

    @PostMapping("/unassign")
    public String unassignEmployee(@RequestParam Long assignmentId,
                                   @RequestParam Long projectId,
                                   RedirectAttributes redirectAttributes) {
        try {
            assignmentService.unassign(assignmentId);
            redirectAttributes.addFlashAttribute("successMessage", "Employee unassigned from the project.");
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        }
        return "redirect:/assignments?projectId=" + projectId;
    }
}
