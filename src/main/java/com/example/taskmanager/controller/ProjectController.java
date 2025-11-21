package com.example.taskmanager.controller;

import com.example.taskmanager.model.Project;
import com.example.taskmanager.service.ProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/projects")
public class ProjectController {

    @Autowired
    private ProjectService projectService;

    @GetMapping
    public Page<Project> getAll(@RequestParam int page, @RequestParam int size) {
        return projectService.getAll(PageRequest.of(page, size));
    }

    @PostMapping
    public Project create(@RequestBody Project p) {
        return projectService.create(p);
    }

    @PostMapping("/{id}")
    public Project update(@PathVariable Long id, @RequestBody Project p) {
        return projectService.update(id, p);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        projectService.delete(id);
    }
}
