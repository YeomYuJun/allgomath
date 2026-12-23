package com.yy.allgomath.segtree;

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
class SegmentTreeCharacterizationTest {

    private static final String URL = "/api/algorithms/segment-tree/run";

    @Autowired
    private MockMvc mockMvc;

    private static String body(String values, String op, String rest) {
        return "{\"values\":[" + values + "],\"op\":\"" + op + "\"," + rest + "}";
    }

    @Test
    void query_returns_the_tree_the_steps_and_the_result() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(body("5,3,8,6,2,7,4,1", "sum", "\"action\":\"query\",\"left\":1,\"right\":6")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(30))
                .andExpect(jsonPath("$.nodes.length()").value(15))
                .andExpect(jsonPath("$.nodes[0].id").value(1))
                .andExpect(jsonPath("$.nodes[0].hi").value(7))
                .andExpect(jsonPath("$.steps.length()").value(11))
                .andExpect(jsonPath("$.steps[0].type").value("partial"))
                .andExpect(jsonPath("$.steps[4].node").value(9));
    }

    @Test
    void update_returns_the_path_and_the_new_root() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(body("5,3,8,6,2,7,4,1", "sum", "\"action\":\"update\",\"index\":2,\"value\":1")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(29))
                .andExpect(jsonPath("$.steps[3].type").value("set"))
                .andExpect(jsonPath("$.steps[6].value").value(29));
    }

    @Test
    void invalid_requests_return_bad_request() throws Exception {
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(body("5", "sum", "\"action\":\"build\"")))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(body("5,3,8", "xor", "\"action\":\"build\"")))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(body("5,3,8", "sum", "\"action\":\"query\"")))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON)
                        .content(body("5,3,8", "sum", "\"action\":\"query\",\"left\":2,\"right\":1")))
                .andExpect(status().isBadRequest());
    }
}
