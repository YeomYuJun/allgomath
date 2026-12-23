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
class GraphPathCharacterizationTest {

    @Autowired
    private MockMvc mockMvc;

    private static String body(int nodes, String edges, int source) {
        return "{\"nodes\":" + nodes + ",\"edges\":[" + edges + "],\"source\":" + source + "}";
    }

    private static String edge(int u, int v, int w) {
        return "{\"u\":" + u + ",\"v\":" + v + ",\"w\":" + w + "}";
    }

    @Test
    void graph_returns_both_runs() throws Exception {
        String edges = String.join(",", edge(0, 1, 2), edge(0, 2, 5), edge(2, 1, -4), edge(1, 3, 1));
        mockMvc.perform(post("/api/algorithms/pathfinding/graph").contentType(MediaType.APPLICATION_JSON)
                        .content(body(4, edges, 0)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bellmanFord.dist[1]").value(1))
                .andExpect(jsonPath("$.bellmanFord.negativeCycle").value(false))
                .andExpect(jsonPath("$.bellmanFord.rounds[0].steps[2].updated").value(true))
                .andExpect(jsonPath("$.bellmanFord.rounds[0].steps[2].candidate").value(1))
                .andExpect(jsonPath("$.floydWarshall.rounds.length()").value(4))
                .andExpect(jsonPath("$.floydWarshall.dist[2][3]").value(-3))
                .andExpect(jsonPath("$.floydWarshall.dist[1][0]").doesNotExist())
                .andExpect(jsonPath("$.dijkstra[1]").value(2));
    }

    @Test
    void negative_cycle_is_reported() throws Exception {
        String edges = String.join(",", edge(0, 1, 1), edge(1, 2, -2), edge(2, 1, 1));
        mockMvc.perform(post("/api/algorithms/pathfinding/graph").contentType(MediaType.APPLICATION_JSON)
                        .content(body(3, edges, 0)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bellmanFord.negativeCycle").value(true))
                .andExpect(jsonPath("$.bellmanFord.rounds[2].check").value(true))
                .andExpect(jsonPath("$.bellmanFord.cycle.length()").value(2))
                .andExpect(jsonPath("$.floydWarshall.negativeCycle").value(true));
    }

    @Test
    void invalid_requests_return_bad_request() throws Exception {
        mockMvc.perform(post("/api/algorithms/pathfinding/graph").contentType(MediaType.APPLICATION_JSON)
                        .content(body(1, "", 0)))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/algorithms/pathfinding/graph").contentType(MediaType.APPLICATION_JSON)
                        .content(body(3, edge(0, 1, 12), 0)))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/algorithms/pathfinding/graph").contentType(MediaType.APPLICATION_JSON)
                        .content(body(3, edge(1, 1, 1), 0)))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/algorithms/pathfinding/graph").contentType(MediaType.APPLICATION_JSON)
                        .content(body(3, edge(0, 1, 1), 5)))
                .andExpect(status().isBadRequest());
    }
}
