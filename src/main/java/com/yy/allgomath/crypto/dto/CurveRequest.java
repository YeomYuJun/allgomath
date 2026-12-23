package com.yy.allgomath.crypto.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * 곡선 y² = x³ + ax + b 위의 점 P 를 k 번 더한다. field 는 real(실수) 또는 finite(소수 p 로 나눈 나머지).
 * real 에서는 x 가 P 의 가로 좌표이고 y 는 부호만 쓴다(0 이상이면 위쪽 가지). p 는 쓰지 않는다.
 * finite 에서는 x, y 가 곡선 위의 정수 점이어야 하고, 둘 다 비우면 서버가 점을 고른다.
 */
public record CurveRequest(
        @NotNull String field,
        @Min(-10) @Max(10) int a,
        @Min(-10) @Max(10) int b,
        @Min(0) @Max(97) int p,
        @Min(2) @Max(255) int k,
        Double x,
        Double y) {
}
