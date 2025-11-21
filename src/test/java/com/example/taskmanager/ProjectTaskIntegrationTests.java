package com.example.taskmanager;

import com.example.taskmanager.model.Project;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ProjectTaskIntegrationTests {

    private static final String CLIENT_ID = "7vui839jj69h1ppggjffegvmn7";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void protectedEndpointsRejectWithoutJwt() throws Exception {
        mockMvc.perform(post("/projects")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":"NoAuth","description":"should fail"}
                        """))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void projectAndTaskFlowWithJwtSucceeds() throws Exception {
        // Create a project
        var projectResult = mockMvc.perform(post("/projects")
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":"Proj1","description":"desc"}
                        """))
            .andExpect(status().isOk())
            .andReturn();

        JsonNode projectJson = objectMapper.readTree(projectResult.getResponse().getContentAsString());
        Long projectId = projectJson.get("id").asLong();
        assertThat(projectId).isPositive();

        // Create a task under that project
        mockMvc.perform(post("/tasks/{projectId}", projectId)
                .with(jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"title":"Task1","description":"desc","status":"TODO"}
                        """))
            .andExpect(status().isOk());

        // Fetch tasks for the project and ensure we get at least one
        var tasksResult = mockMvc.perform(get("/tasks/project/{projectId}", projectId)
                .param("page", "0")
                .param("size", "10")
                .with(jwt()))
            .andExpect(status().isOk())
            .andReturn();

        JsonNode pageJson = objectMapper.readTree(tasksResult.getResponse().getContentAsString());
        assertThat(pageJson.get("content").isArray()).isTrue();
        assertThat(pageJson.get("content")).isNotEmpty();
    }

    private SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor jwt() {
        return SecurityMockMvcRequestPostProcessors.jwt().jwt(jwt -> {
            jwt.claim("client_id", CLIENT_ID);
            jwt.audience(java.util.List.of(CLIENT_ID));
        });
    }
}
