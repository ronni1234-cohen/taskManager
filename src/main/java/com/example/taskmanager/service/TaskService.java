package com.example.taskmanager.service;

import com.example.taskmanager.model.Task;
import com.example.taskmanager.model.Project;
import com.example.taskmanager.repository.TaskRepository;
import com.example.taskmanager.repository.ProjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TaskService {

    @Autowired
    private TaskRepository repo;

    @Autowired
    private ProjectRepository projectRepo;

    public Page<Task> getAll(Pageable pageable) {
        return repo.findAll(pageable);
    }

    public Task create(Long projectId, Task task) {
        Project p = projectRepo.findById(projectId).orElseThrow();
        task.setProject(p);
        return repo.save(task);
    }

    public Page<Task> getAllByProjectId(Long projectId, Pageable pageable) {
        return repo.findAllByProjectId(projectId, pageable);
    }

    public Task update(Long id, Task t) {
        Task existing = repo.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
        existing.setTitle(t.getTitle());
        existing.setDescription(t.getDescription());
        existing.setStatus(t.getStatus());
        return repo.save(existing);
    }

    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found");
        }
        repo.deleteById(id);
    }
}
