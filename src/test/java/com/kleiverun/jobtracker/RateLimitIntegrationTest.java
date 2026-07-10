package com.kleiverun.jobtracker;

import com.kleiverun.jobtracker.service.RateLimitService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RateLimitIntegrationTest {

    private static final int MAX_ATTEMPTS = 5;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RateLimitService rateLimitService;

    @BeforeEach
    void clearBuckets() {
        // Each test starts with a full bucket, regardless of what ran before
        rateLimitService.reset();
    }

    @Test
    void loginIsBlockedAfterTooManyAttempts() throws Exception {
        String loginJson = """
                {
                    "username": "nosuchuser",
                    "password": "wrongpassword"
                }
                """;

        // The first attempts are allowed through and rejected on their merits (401)
        for (int i = 0; i < MAX_ATTEMPTS; i++) {
            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(loginJson))
                    .andExpect(status().isUnauthorized()); // 401
        }

        // The bucket is now empty: the next attempt is rate limited
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isTooManyRequests()); // 429
    }

    @Test
    void validLoginSucceedsWithinTheLimit() throws Exception {
        String registerJson = """
                {
                    "username": "ratelimituser",
                    "email": "ratelimituser@example.com",
                    "password": "password123"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated());

        String loginJson = """
                {
                    "username": "ratelimituser",
                    "password": "password123"
                }
                """;

        // A legitimate user is not affected by the limit
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson))
                .andExpect(status().isOk()); // 200
    }
}