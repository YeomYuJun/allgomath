package com.yy.allgomath.telemetry;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.HyperLogLogOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.startsWith;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "allgomath.telemetry.stats-key=test-key")
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TelemetryCharacterizationTest {

    private static final String BEACON = "{\"route\":\"/bezier\",\"cid\":\"123e4567-e89b-12d3-a456-426614174000\"}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StringRedisTemplate redis;

    private HashOperations<String, Object, Object> hash;
    private HyperLogLogOperations<String, String> hll;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        hash = mock(HashOperations.class);
        hll = mock(HyperLogLogOperations.class);
        when(redis.<Object, Object>opsForHash()).thenReturn(hash);
        when(redis.opsForHyperLogLog()).thenReturn(hll);
    }

    @Test
    void beacon_is_stored_for_a_browser_and_dropped_for_a_robot() throws Exception {
        mockMvc.perform(post("/api/telemetry/pv").contentType(MediaType.APPLICATION_JSON).content(BEACON)
                        .header("User-Agent", "Mozilla/5.0 (Macintosh) AppleWebKit/605.1.15 Version/18.0 Safari/605.1.15"))
                .andExpect(status().isNoContent());
        verify(hash).increment(startsWith("pv:"), eq("/bezier"), eq(1L));

        mockMvc.perform(post("/api/telemetry/pv").contentType(MediaType.APPLICATION_JSON).content(BEACON)
                        .header("User-Agent", "Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)"))
                .andExpect(status().isNoContent());
        verify(hash).increment(startsWith("pvx:"), eq("robot"), eq(1L));
        verify(hash, times(1)).increment(startsWith("pv:"), eq("/bezier"), eq(1L));
    }

    @Test
    void stats_needs_the_key_and_returns_days_totals_and_routes() throws Exception {
        mockMvc.perform(get("/api/telemetry/stats")).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/telemetry/stats").header("X-Allgomath-Stats-Key", "wrong")).andExpect(status().isNotFound());

        when(hash.entries(anyString())).thenReturn(Map.of());
        when(hash.entries("pv:20261221")).thenReturn(Map.of("/", "3", "/bezier", "2"));
        when(hll.size("uv:20261221")).thenReturn(4L);
        when(hll.size("uv:20261220", "uv:20261221")).thenReturn(5L);

        mockMvc.perform(get("/api/telemetry/stats?from=2026-12-20&to=2026-12-21").header("X-Allgomath-Stats-Key", "test-key"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.days.length()").value(2))
                .andExpect(jsonPath("$.days[1].date").value("2026-12-21"))
                .andExpect(jsonPath("$.days[1].uv").value(4))
                .andExpect(jsonPath("$.days[1].pv").value(5))
                .andExpect(jsonPath("$.uvTotal").value(5))
                .andExpect(jsonPath("$.pvTotal").value(5))
                .andExpect(jsonPath("$.routes['/bezier']").value(2))
                .andExpect(jsonPath("$.dropped.robot").value(0));

        mockMvc.perform(get("/api/telemetry/stats?from=2026-12-21&to=2026-12-20").header("X-Allgomath-Stats-Key", "test-key"))
                .andExpect(status().isBadRequest());
    }
}
