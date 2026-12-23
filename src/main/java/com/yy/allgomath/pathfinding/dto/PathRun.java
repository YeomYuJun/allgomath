package com.yy.allgomath.pathfinding.dto;

/**
 * 탐색 한 번의 기록.
 * order 는 확정한 정점을 확정한 순서대로, cost 는 정점마다 확정된 비용(확정하지 않았으면 -1),
 * path 는 시작에서 목표까지(닿지 못하면 빈 배열), pathCost 는 그 비용(닿지 못하면 -1)이다.
 */
public record PathRun(int[] order, int[] cost, int[] path, int pathCost, boolean found) {
}
