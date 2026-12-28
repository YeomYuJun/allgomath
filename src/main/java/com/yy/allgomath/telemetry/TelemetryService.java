package com.yy.allgomath.telemetry;

import com.yy.allgomath.common.exception.InvalidParameterException;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Pattern;

/**
 * 페이지뷰와 일자별 UV 의 적재와 조회. 날짜는 Asia/Seoul 기준이다.
 * Redis 키: uv:YYYYMMDD(HyperLogLog, 35일), pv:YYYYMMDD(해시, 필드는 경로), pvx:YYYYMMDD(해시, 버린 비컨의 사유별 수).
 * pv 와 pvx 는 만료를 두지 않는다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TelemetryService {

    static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");
    static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("yyyyMMdd");
    static final int MAX_RANGE_DAYS = 92;
    static final String DROP_ROBOT = "robot";
    static final String DROP_UNKNOWN_ROUTE = "unknownRoute";
    private static final Pattern UUID_FORM =
            Pattern.compile("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$");
    // "bot" 은 뒤에 / 나 ; 가 오거나 끝일 때만 본다. 기기 이름에 bot 이 들어간 브라우저(CUBOT NOTE 20 Build/...)를 버리지 않기 위해서다
    private static final Pattern ROBOT_AGENT = Pattern.compile(
            "bot[/;]|bot$|crawl|spider|slurp|yeti/|daum/|headless|lighthouse|pagespeed|google-inspectiontool"
                    + "|facebookexternalhit|phantomjs|puppeteer|playwright|selenium|scrapy"
                    + "|python-requests|python-urllib|curl/|wget/|go-http-client|okhttp|axios/|node-fetch|java/|apache-httpclient",
            Pattern.CASE_INSENSITIVE);
    private static final Duration UV_TTL = Duration.ofDays(35);

    private final MeterRegistry meterRegistry;
    private final StringRedisTemplate redis;

    /** User-Agent 가 없거나 자동 프로그램으로 알려진 이름이면 true. */
    static boolean isRobot(String userAgent) {
        return userAgent == null || userAgent.isBlank() || ROBOT_AGENT.matcher(userAgent).find();
    }

    public void recordPageview(String route, String cid, String userAgent) {
        LocalDate today = LocalDate.now(SEOUL);
        if (isRobot(userAgent)) {
            meterRegistry.counter("site.pageview.robot").increment();
            drop(today, DROP_ROBOT);
            return;
        }
        if (!KnownRoutes.contains(route)) {
            meterRegistry.counter("site.pageview.rejected").increment();
            drop(today, DROP_UNKNOWN_ROUTE);
            return;
        }
        meterRegistry.counter("site.pageview", "route", route).increment();

        try {
            redis.opsForHash().increment(pvKey(today), route, 1L);
            if (cid != null && UUID_FORM.matcher(cid).matches()) {
                String key = uvKey(today);
                redis.opsForHyperLogLog().add(key, cid);
                redis.expire(key, UV_TTL);
            }
        } catch (RuntimeException e) {
            log.warn("페이지뷰 적재 실패, 메모리 카운터는 정상: {}", e.getMessage());
        }
    }

    private void drop(LocalDate day, String reason) {
        try {
            redis.opsForHash().increment(dropKey(day), reason, 1L);
        } catch (RuntimeException e) {
            log.warn("버린 비컨 수 적재 실패: {}", e.getMessage());
        }
    }

    /** 오늘의 순 방문자 수. Redis 장애 시 -1. */
    public long uvToday() {
        try {
            return redis.opsForHyperLogLog().size(uvKey(LocalDate.now(SEOUL)));
        } catch (RuntimeException e) {
            return -1L;
        }
    }

    /**
     * from 부터 to 까지(양 끝 포함)의 집계. uvTotal 은 날짜별 값의 합이 아니라 기간 전체에서 서로 다른 방문자의 수다.
     * UV 는 35일이 지난 날짜에서 0 으로 나온다.
     */
    public TelemetryStats stats(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new InvalidParameterException("from 은 to 보다 늦을 수 없습니다");
        }
        if (ChronoUnit.DAYS.between(from, to) >= MAX_RANGE_DAYS) {
            throw new InvalidParameterException("조회 기간은 " + MAX_RANGE_DAYS + "일까지입니다");
        }
        List<TelemetryStats.Day> days = new ArrayList<>();
        List<String> uvKeys = new ArrayList<>();
        Map<String, Long> routes = new TreeMap<>();
        Map<String, Long> dropped = new TreeMap<>();
        dropped.put(DROP_ROBOT, 0L);
        dropped.put(DROP_UNKNOWN_ROUTE, 0L);
        long pvTotal = 0L;

        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            uvKeys.add(uvKey(d));
            long pv = 0L;
            for (Map.Entry<Object, Object> e : redis.opsForHash().entries(pvKey(d)).entrySet()) {
                long n = Long.parseLong(String.valueOf(e.getValue()));
                routes.merge(String.valueOf(e.getKey()), n, Long::sum);
                pv += n;
            }
            for (Map.Entry<Object, Object> e : redis.opsForHash().entries(dropKey(d)).entrySet()) {
                dropped.merge(String.valueOf(e.getKey()), Long.parseLong(String.valueOf(e.getValue())), Long::sum);
            }
            pvTotal += pv;
            days.add(new TelemetryStats.Day(d.toString(), redis.opsForHyperLogLog().size(uvKey(d)), pv));
        }
        long uvTotal = redis.opsForHyperLogLog().size(uvKeys.toArray(String[]::new));
        return new TelemetryStats(from.toString(), to.toString(), days, uvTotal, pvTotal, routes, dropped);
    }

    static String uvKey(LocalDate date) {
        return "uv:" + date.format(DAY);
    }

    static String pvKey(LocalDate date) {
        return "pv:" + date.format(DAY);
    }

    static String dropKey(LocalDate date) {
        return "pvx:" + date.format(DAY);
    }
}
