package com.example.taskmanager.controller;

import com.example.taskmanager.model.Task;
import com.example.taskmanager.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    @Autowired
    private TaskService taskService;

    @GetMapping
    public Page<Task> getAll(@RequestParam int page, @RequestParam int size) {
        return taskService.getAll(PageRequest.of(page, size));
    }

    @PostMapping("/{projectId}")
    public Task create(@PathVariable Long projectId, @RequestBody Task task) {
        return taskService.create(projectId, task);
    }

    @GetMapping("/project/{projectId}")
    public Page<Task> getAllByProject(@PathVariable Long projectId, @RequestParam int page, @RequestParam int size) {
        return taskService.getAllByProjectId(projectId, PageRequest.of(page, size));
    }

    @PutMapping("/{id}")
    public Task update(@PathVariable Long id, @RequestBody Task t) {
        return taskService.update(id, t);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        taskService.delete(id);
    }
}
