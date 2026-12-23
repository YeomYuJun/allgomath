package com.yy.allgomath.crypto.dto;

import java.util.List;

/**
 * base 는 P, result 는 kP(무한원점이면 null). points 는 finite 에서 곡선 위의 모든 점이고 real 에서는 null 이다.
 * order 는 finite 에서 무한원점을 더한 점의 수, real 에서는 0 이다.
 */
public record CurveResult(String field, int a, int b, int p, int k, double[] base, List<CurveStep> steps,
                          double[] result, int doubles, int adds, int[][] points, int order) {
}
