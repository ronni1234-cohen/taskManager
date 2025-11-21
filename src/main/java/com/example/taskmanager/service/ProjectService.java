package com.example.taskmanager.service;

import com.example.taskmanager.model.Project;
import com.example.taskmanager.repository.ProjectRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;


@Service
public class ProjectService {

    @Autowired
    private ProjectRepository repo;

    public Page<Project> getAll(Pageable pageable) {
        return repo.findAll(pageable);
    }

    public Project create(Project p) {
        return repo.save(p);
    }

    public Project update(Long id, Project p) {
        Project existing = repo.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));
        existing.setName(p.getName());
        existing.setDescription(p.getDescription());
        return repo.save(existing);
    }

    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found");
        }
        repo.deleteById(id);
    }
}
