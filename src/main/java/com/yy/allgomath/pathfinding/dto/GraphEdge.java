package com.yy.allgomath.pathfinding.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/** u 에서 v 로 가는 방향 간선. w 는 음수일 수 있다. */
public record GraphEdge(
        @Min(0) @Max(7) int u,
        @Min(0) @Max(7) int v,
        @Min(-9) @Max(9) int w) {
}
