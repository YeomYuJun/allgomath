package com.yy.allgomath.telemetry;

import com.yy.allgomath.common.exception.InvalidParameterException;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.HyperLogLogOperations;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class TelemetryServiceTest {

    private static final String BROWSER = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36";
    private static final String CID = "123e4567-e89b-12d3-a456-426614174000";

    private SimpleMeterRegistry meters;
    private HashOperations<String, Object, Object> hash;
    private HyperLogLogOperations<String, String> hll;
    private TelemetryService service;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        meters = new SimpleMeterRegistry();
        hash = mock(HashOperations.class);
        hll = mock(HyperLogLogOperations.class);
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        when(redis.<Object, Object>opsForHash()).thenReturn(hash);
        when(redis.opsForHyperLogLog()).thenReturn(hll);
        service = new TelemetryService(meters, redis);
    }

    @Test
    void tells_robots_from_browsers() {
        assertTrue(TelemetryService.isRobot(null));
        assertTrue(TelemetryService.isRobot(" "));
        assertTrue(TelemetryService.isRobot("Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)"));
        assertTrue(TelemetryService.isRobot("Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) HeadlessChrome/131.0.0.0 Safari/537.36"));
        assertTrue(TelemetryService.isRobot("python-requests/2.32.3"));
        assertFalse(TelemetryService.isRobot(BROWSER));
        assertFalse(TelemetryService.isRobot("Mozilla/5.0 (Linux; Android 11; CUBOT NOTE 20 Build/RP1A) AppleWebKit/537.36 Chrome/120.0 Mobile Safari/537.36"));
    }

    @Test
    void stores_a_browser_pageview_and_drops_robots_and_unknown_routes() {
        service.recordPageview("/bezier", CID, BROWSER);
        verify(hash).increment(startsWith("pv:"), eq("/bezier"), eq(1L));
        verify(hll).add(startsWith("uv:"), eq(CID));
        assertEquals(1.0, meters.counter("site.pageview", "route", "/bezier").count());

        service.recordPageview("/bezier", CID, "Mozilla/5.0 (compatible; bingbot/2.0)");
        service.recordPageview("/nowhere", CID, BROWSER);
        verify(hash).increment(startsWith("pvx:"), eq(TelemetryService.DROP_ROBOT), eq(1L));
        verify(hash).increment(startsWith("pvx:"), eq(TelemetryService.DROP_UNKNOWN_ROUTE), eq(1L));
        assertEquals(1.0, meters.counter("site.pageview.robot").count());
        // 버린 비컨은 페이지뷰와 방문자 수에 더하지 않는다
        verify(hash, times(1)).increment(startsWith("pv:"), any(), eq(1L));
        verify(hll, times(1)).add(anyString(), any(String[].class));
    }

    @Test
    void sums_days_routes_and_dropped_counts() {
        when(hash.entries("pv:20261220")).thenReturn(Map.of("/", "3", "/bezier", "2"));
        when(hash.entries("pv:20261221")).thenReturn(Map.of("/", "1"));
        when(hash.entries("pvx:20261221")).thenReturn(Map.of("robot", "7"));
        when(hll.size("uv:20261220")).thenReturn(4L);
        when(hll.size("uv:20261221")).thenReturn(1L);
        when(hll.size("uv:20261220", "uv:20261221")).thenReturn(4L);

        TelemetryStats s = service.stats(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 21));
        assertEquals(2, s.days().size());
        assertEquals(new TelemetryStats.Day("2026-12-20", 4L, 5L), s.days().get(0));
        assertEquals(4L, s.uvTotal());
        assertEquals(6L, s.pvTotal());
        assertEquals(Map.of("/", 4L, "/bezier", 2L), s.routes());
        assertEquals(Map.of("robot", 7L, "unknownRoute", 0L), s.dropped());

        assertThrows(InvalidParameterException.class, () -> service.stats(LocalDate.of(2026, 12, 21), LocalDate.of(2026, 12, 20)));
        assertThrows(InvalidParameterException.class, () -> service.stats(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 21)));
    }

    private static String startsWith(String prefix) {
        return org.mockito.ArgumentMatchers.startsWith(prefix);
    }
}
