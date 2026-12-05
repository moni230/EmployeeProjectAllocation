package com.example.employeemanager.controller;

import com.example.employeemanager.model.Project;
import com.example.employeemanager.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public String listProjects(Model model) {
        model.addAttribute("projects", projectService.findAll());
        return "project-list";
    }

    @GetMapping("/new")
    public String newProject(Model model) {
        model.addAttribute("project", new Project());
        model.addAttribute("pageTitle", "Add project");
        return "project-form";
    }

    @GetMapping("/{id}/edit")
    public String editProject(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("project", projectService.findById(id));
            model.addAttribute("pageTitle", "Edit project");
            return "project-form";
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
            return "redirect:/projects";
        }
    }

    @PostMapping("/save")
    public String saveProject(@Valid @ModelAttribute("project") Project project,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        model.addAttribute("pageTitle", project.getId() == null ? "Add project" : "Edit project");
        if (bindingResult.hasErrors()) {
            return "project-form";
        }
        try {
            projectService.save(project);
            redirectAttributes.addFlashAttribute("successMessage", "Project saved.");
            return "redirect:/projects";
        } catch (IllegalArgumentException exception) {
            bindingResult.rejectValue("projectName", "duplicate", exception.getMessage());
            return "project-form";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteProject(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            projectService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Project deleted.");
        } catch (IllegalStateException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        }
        return "redirect:/projects";
    }
}
