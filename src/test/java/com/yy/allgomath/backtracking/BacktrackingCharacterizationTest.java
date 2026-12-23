package com.yy.allgomath.backtracking;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BacktrackingCharacterizationTest {

    @Autowired
    private MockMvc mockMvc;

    private static String body(int n, String queens) {
        return "{\"n\":" + n + ",\"queens\":[" + queens + "]}";
    }

    @Test
    void queens_returns_steps_and_solution_count() throws Exception {
        mockMvc.perform(post("/api/algorithms/backtracking/queens").contentType(MediaType.APPLICATION_JSON)
                        .content(body(4, "")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.n").value(4))
                .andExpect(jsonPath("$.solutions").value(2))
                .andExpect(jsonPath("$.truncated").value(false))
                .andExpect(jsonPath("$.conflict").value(false))
                .andExpect(jsonPath("$.steps[0][0]").value(0))
                .andExpect(jsonPath("$.steps[0][1]").value(0))
                .andExpect(jsonPath("$.steps[1][2]").value(0));
    }

    @Test
    void attacking_queens_return_conflict_without_steps() throws Exception {
        mockMvc.perform(post("/api/algorithms/backtracking/queens").contentType(MediaType.APPLICATION_JSON)
                        .content(body(4, "0,5")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conflict").value(true))
                .andExpect(jsonPath("$.steps.length()").value(0));
    }

    @Test
    void invalid_requests_return_bad_request() throws Exception {
        mockMvc.perform(post("/api/algorithms/backtracking/queens").contentType(MediaType.APPLICATION_JSON)
                        .content(body(3, "")))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/algorithms/backtracking/queens").contentType(MediaType.APPLICATION_JSON)
                        .content(body(13, "")))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/algorithms/backtracking/queens").contentType(MediaType.APPLICATION_JSON)
                        .content(body(4, "16")))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/algorithms/backtracking/queens").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"n\":4}"))
                .andExpect(status().isBadRequest());
    }
}
