package com.kleiverun.jobtracker;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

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
    void invalidTokenIsRejected() throws Exception {
        mockMvc.perform(get("/api/applications")
                        .header("Authorization", "Bearer not.a.real.token"))
                .andExpect(status().isUnauthorized()); // 401
    }

    @Test
    void applicationsEndpoint_worksWithValidToken() throws Exception {
        // 1. Register a user
        String registerJson = """
                {
                    "username": "loginuser",
                    "email": "loginuser@example.com",
                    "password": "password123"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated());

        // 2. Log in and read the token from the response
        String loginJson = """
                {
                    "username": "loginuser",
                    "password": "password123"
                }
                """;

        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String token = extractToken(response);

        // 3. Use the token to reach a protected endpoint
        mockMvc.perform(get("/api/applications")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()); // 200
    }

    // Pulls the token value out of {"token":"..."}
    private String extractToken(String json) {
        int start = json.indexOf(":\"") + 2;
        int end = json.lastIndexOf("\"");
        return json.substring(start, end);
    }
}