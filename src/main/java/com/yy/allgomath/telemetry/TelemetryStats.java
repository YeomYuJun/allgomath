package com.yy.allgomath.telemetry;

import java.util.List;
import java.util.Map;

/**
 * 기간 집계. uvTotal 은 기간 전체의 순 방문자 수, routes 는 경로별 페이지뷰,
 * dropped 는 집계하지 않고 버린 비컨의 사유별 수(robot, unknownRoute)다.
 */
public record TelemetryStats(String from, String to, List<Day> days, long uvTotal, long pvTotal,
                             Map<String, Long> routes, Map<String, Long> dropped) {

    public record Day(String date, long uv, long pv) {
    }
}
