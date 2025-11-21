package com.example.taskmanager.service;

import com.example.taskmanager.model.Project;
import com.example.taskmanager.model.Status;
import com.example.taskmanager.model.Task;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class TaskServiceTest {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private TaskService taskService;

    @Test
    void createTaskForProject() {
        Project p = new Project();
        p.setName("Project A");
        p.setDescription("desc");
        Project savedProject = projectService.create(p);

        Task t = new Task();
        t.setTitle("Task A");
        t.setDescription("task desc");
        t.setStatus(Status.TODO);

        Task created = taskService.create(savedProject.getId(), t);
        assertThat(created.getId()).isNotNull();
        assertThat(created.getProject().getId()).isEqualTo(savedProject.getId());
        assertThat(created.getStatus()).isEqualTo(Status.TODO);
    }
}
