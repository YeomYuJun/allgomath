package com.yy.allgomath.crypto;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CryptoCharacterizationTest {

    @Autowired
    private MockMvc mockMvc;

    private ResultActions send(String route, String body) throws Exception {
        return mockMvc.perform(post("/api/algorithms/crypto/" + route).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    @Test
    void curve_returns_steps_and_points() throws Exception {
        send("curve", "{\"field\":\"finite\",\"a\":2,\"b\":2,\"p\":17,\"k\":13,\"x\":5,\"y\":1}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.steps.length()").value(5))
                .andExpect(jsonPath("$.steps[0].op").value("double"))
                .andExpect(jsonPath("$.steps[0].sum[0]").value(6.0))
                .andExpect(jsonPath("$.result[0]").value(16.0))
                .andExpect(jsonPath("$.points.length()").value(18))
                .andExpect(jsonPath("$.order").value(19));
        send("curve", "{\"field\":\"real\",\"a\":-1,\"b\":1,\"k\":2,\"x\":0,\"y\":1}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result[0]").value(0.25))
                .andExpect(jsonPath("$.points").doesNotExist());
        send("curve", "{\"field\":\"finite\",\"a\":2,\"b\":2,\"p\":17,\"k\":19,\"x\":5,\"y\":1}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").doesNotExist());
    }

    @Test
    void rsa_returns_keys_steps_and_table() throws Exception {
        send("rsa", "{\"p\":61,\"q\":53,\"e\":17,\"m\":65}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.n").value(3233))
                .andExpect(jsonPath("$.d").value(2753))
                .andExpect(jsonPath("$.c").value(2790))
                .andExpect(jsonPath("$.encrypt.length()").value(5))
                .andExpect(jsonPath("$.encrypt[4].value").value(2790))
                .andExpect(jsonPath("$.table.length()").value(3233));
    }

    @Test
    void sha_returns_round_states_and_digest() throws Exception {
        send("sha", "{\"message\":\"abc\",\"compare\":\"abd\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bytes").value(3))
                .andExpect(jsonPath("$.rounds.length()").value(65))
                .andExpect(jsonPath("$.digest.hex").value("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"))
                .andExpect(jsonPath("$.other.hex").isString())
                .andExpect(jsonPath("$.changedBits").isNumber());
    }

    @Test
    void invalid_requests_return_bad_request() throws Exception {
        String[][] bad = {
                {"curve", "{\"a\":2,\"b\":2,\"p\":17,\"k\":2}"},
                {"curve", "{\"field\":\"finite\",\"a\":2,\"b\":2,\"p\":101,\"k\":2}"},
                {"curve", "{\"field\":\"finite\",\"a\":2,\"b\":2,\"p\":17,\"k\":256}"},
                {"curve", "{\"field\":\"finite\",\"a\":11,\"b\":2,\"p\":17,\"k\":2}"},
                {"curve", "{\"field\":\"finite\",\"a\":2,\"b\":2,\"p\":15,\"k\":2}"},
                {"curve", "{\"field\":\"real\",\"a\":0,\"b\":0,\"k\":2,\"x\":1,\"y\":1}"},
                {"rsa", "{\"p\":61,\"q\":61,\"e\":17,\"m\":65}"},
                {"rsa", "{\"p\":61,\"q\":71,\"e\":17,\"m\":65}"},
                {"rsa", "{\"p\":61,\"q\":53,\"e\":15,\"m\":65}"},
                {"sha", "{}"},
                {"sha", "{\"message\":\"" + "a".repeat(56) + "\"}"},
        };
        for (String[] b : bad) send(b[0], b[1]).andExpect(status().isBadRequest());
    }
}
