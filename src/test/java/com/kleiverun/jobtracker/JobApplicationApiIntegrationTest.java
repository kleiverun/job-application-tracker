package com.kleiverun.jobtracker;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class JobApplicationApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void applicationsEndpoint_requiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/applications"))
                .andExpect(status().isUnauthorized()); // 401
    }

    @Test
    void register_isOpenToEveryone() throws Exception {
        String json = """
                {
                    "username": "testuser",
                    "email": "testuser@example.com",
                    "password": "password123"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated()); // 201
    }

    @Test
    void applicationsEndpoint_worksWithValidLogin() throws Exception {
        // First register a user
        String json = """
                {
                    "username": "loginuser",
                    "email": "loginuser@example.com",
                    "password": "password123"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        // Then access a protected endpoint with that user's credentials
        mockMvc.perform(get("/api/applications")
                        .with(httpBasic("loginuser", "password123")))
                .andExpect(status().isOk()); // 200
    }
}