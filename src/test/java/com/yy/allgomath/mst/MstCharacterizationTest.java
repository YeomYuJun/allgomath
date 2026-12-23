package com.yy.allgomath.mst;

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
class MstCharacterizationTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String KITE = "{\"u\":0,\"v\":1,\"w\":1},{\"u\":1,\"v\":2,\"w\":2},{\"u\":0,\"v\":2,\"w\":3},{\"u\":2,\"v\":3,\"w\":4}";

    private static String body(int nodeCount, String edges, int start) {
        return "{\"nodeCount\":" + nodeCount + ",\"edges\":[" + edges + "],\"start\":" + start + ",\"compress\":true}";
    }

    @Test
    void run_returns_both_records() throws Exception {
        mockMvc.perform(post("/api/algorithms/mst/run").contentType(MediaType.APPLICATION_JSON)
                        .content(body(4, KITE, 0)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.kruskal.total").value(7))
                .andExpect(jsonPath("$.kruskal.steps[2].accepted").value(false))
                .andExpect(jsonPath("$.kruskal.steps[1].findU[1]").value(0))
                .andExpect(jsonPath("$.prim.steps[1].edge").value(0))
                .andExpect(jsonPath("$.prim.total").value(7))
                .andExpect(jsonPath("$.components").value(1));
    }

    @Test
    void invalid_requests_return_bad_request() throws Exception {
        mockMvc.perform(post("/api/algorithms/mst/run").contentType(MediaType.APPLICATION_JSON)
                        .content(body(13, KITE, 0)))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/algorithms/mst/run").contentType(MediaType.APPLICATION_JSON)
                        .content(body(4, "{\"u\":0,\"v\":1,\"w\":0}", 0)))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/algorithms/mst/run").contentType(MediaType.APPLICATION_JSON)
                        .content(body(3, KITE, 0)))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/algorithms/mst/run").contentType(MediaType.APPLICATION_JSON)
                        .content(body(4, KITE, 4)))
                .andExpect(status().isBadRequest());
    }
}
