package com.yy.allgomath.pathfinding.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** costs[i] 는 칸 i(행 * cols + 열)에 들어가는 비용이다. 0 은 벽, 1~9 는 지나갈 수 있는 칸. */
public record GridPathRequest(
        @Min(4) @Max(40) int rows,
        @Min(4) @Max(60) int cols,
        @NotNull @Size(max = 2400) int[] costs,
        int start,
        int goal) {
}
