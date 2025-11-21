package com.example.taskmanager.service;

import com.example.taskmanager.model.Project;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class ProjectServiceTest {

    @Autowired
    private ProjectService projectService;

    @Test
    void createAndUpdateProject() {
        Project p = new Project();
        p.setName("Initial");
        p.setDescription("desc");

        Project created = projectService.create(p);
        assertThat(created.getId()).isNotNull();
        assertThat(created.getName()).isEqualTo("Initial");

        Project incoming = new Project();
        incoming.setName("Renamed");
        incoming.setDescription("updated");

        Project updated = projectService.update(created.getId(), incoming);
        assertThat(updated.getName()).isEqualTo("Renamed");
        assertThat(updated.getDescription()).isEqualTo("updated");
    }
}
