package com.yy.allgomath.octree;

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
class OctreeCharacterizationTest {

    @Autowired
    private MockMvc mockMvc;

    private static String tree(String distribution, int count, int capacity, int dims) {
        return (distribution == null ? "" : "\"distribution\":\"" + distribution + "\",")
                + "\"count\":" + count + ",\"capacity\":" + capacity + ",\"dims\":" + dims + ",\"seed\":7";
    }

    @Test
    void build_returns_points_and_nodes() throws Exception {
        mockMvc.perform(post("/api/algorithms/octree/build").contentType(MediaType.APPLICATION_JSON)
                        .content("{" + tree("uniform", 100, 4, 2) + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.points.length()").value(100))
                .andExpect(jsonPath("$.nodes.parent[0]").value(-1));
    }

    @Test
    void nearest_returns_steps() throws Exception {
        mockMvc.perform(post("/api/algorithms/octree/nearest").contentType(MediaType.APPLICATION_JSON)
                        .content("{" + tree("uniform", 100, 4, 3) + ",\"query\":[0.5,0.5,0.5]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.steps[0].type").value("open"))
                .andExpect(jsonPath("$.truncated").value(false));
    }

    @Test
    void invalid_requests_return_bad_request() throws Exception {
        for (String body : new String[]{
                tree("uniform", 10, 4, 2), tree("uniform", 100, 0, 2),
                tree("uniform", 100, 4, 4), tree(null, 100, 4, 2), tree("spiral", 100, 4, 2)}) {
            mockMvc.perform(post("/api/algorithms/octree/build").contentType(MediaType.APPLICATION_JSON)
                            .content("{" + body + "}"))
                    .andExpect(status().isBadRequest());
        }
    }
}
