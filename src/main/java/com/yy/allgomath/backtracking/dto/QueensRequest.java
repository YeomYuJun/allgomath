package com.yy.allgomath.backtracking.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** queens 는 미리 놓인 퀸의 칸 번호(행 * n + 열)다. 탐색은 이 퀸들을 옮기지 않는다. */
public record QueensRequest(
        @Min(4) @Max(12) int n,
        @NotNull @Size(max = 12) int[] queens) {
}
