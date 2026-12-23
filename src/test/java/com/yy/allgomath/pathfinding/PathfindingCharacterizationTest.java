package com.yy.allgomath.pathfinding;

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
class PathfindingCharacterizationTest {

    @Autowired
    private MockMvc mockMvc;

    private static String body(int rows, String costs) {
        return "{\"rows\":" + rows + ",\"cols\":4,\"costs\":[" + costs + "],\"start\":0,\"goal\":15}";
    }

    @Test
    void grid_returns_both_runs() throws Exception {
        mockMvc.perform(post("/api/algorithms/pathfinding/grid").contentType(MediaType.APPLICATION_JSON)
                        .content(body(4, "1,1,1,1,1,0,3,1,1,1,1,1,1,1,1,1")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dijkstra.pathCost").value(6))
                .andExpect(jsonPath("$.astar.found").value(true))
                .andExpect(jsonPath("$.dijkstra.order[0]").value(0));
    }

    @Test
    void invalid_requests_return_bad_request() throws Exception {
        mockMvc.perform(post("/api/algorithms/pathfinding/grid").contentType(MediaType.APPLICATION_JSON)
                        .content(body(2, "1,1,1,1,1,1,1,1")))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/algorithms/pathfinding/grid").contentType(MediaType.APPLICATION_JSON)
                        .content(body(4, "0,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1")))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/algorithms/pathfinding/grid").contentType(MediaType.APPLICATION_JSON)
                        .content(body(4, "1,12,1,1,1,1,1,1,1,1,1,1,1,1,1,1")))
                .andExpect(status().isBadRequest());
    }
}
