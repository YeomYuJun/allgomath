package com.yy.allgomath.telemetry;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;

/** 페이지뷰 비컨 수신과 집계 조회. 검증과 적재는 TelemetryService. */
@RestController
@RequestMapping("/api/telemetry")
@RequiredArgsConstructor
public class TelemetryController {

    static final String STATS_KEY_HEADER = "X-Allgomath-Stats-Key";

    private final TelemetryService telemetryService;

    /** 집계 조회의 열쇠. 비어 있으면 조회 라우트는 항상 404 다. */
    @Value("${allgomath.telemetry.stats-key:}")
    private String statsKey;

    @PostMapping("/pv")
    public ResponseEntity<Void> pageview(@RequestBody PageviewRequest req,
                                         @RequestHeader(value = "User-Agent", required = false) String userAgent) {
        telemetryService.recordPageview(req.route(), req.cid(), userAgent);
        return ResponseEntity.noContent().build();
    }

    /**
     * from, to 는 YYYY-MM-DD(Asia/Seoul 날짜). 둘 다 없으면 오늘까지 7일.
     * 열쇠가 다르면 라우트가 없는 것과 같은 404 를 준다. WebConfig 의 CORS 는 이 헤더를 허용하지 않으므로
     * 다른 출처의 브라우저 스크립트는 이 헤더를 붙여 부를 수 없다.
     */
    @GetMapping("/stats")
    public ResponseEntity<TelemetryStats> stats(
            @RequestHeader(value = STATS_KEY_HEADER, required = false) String key,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        if (statsKey.isBlank() || key == null
                || !MessageDigest.isEqual(statsKey.getBytes(StandardCharsets.UTF_8), key.getBytes(StandardCharsets.UTF_8))) {
            return ResponseEntity.notFound().build();
        }
        LocalDate end = to != null ? to : LocalDate.now(TelemetryService.SEOUL);
        LocalDate start = from != null ? from : end.minusDays(6);
        return ResponseEntity.ok(telemetryService.stats(start, end));
    }
}
