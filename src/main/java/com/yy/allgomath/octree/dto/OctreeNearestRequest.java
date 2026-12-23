package com.yy.allgomath.octree.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** 서버가 트리를 저장하지 않으므로 탐색 요청도 점을 다시 만들 값(분포, 점 수, 시드)을 함께 받는다. */
public record OctreeNearestRequest(
        @NotNull String distribution,
        @Min(50) @Max(2000) int count,
        @Min(1) @Max(16) int capacity,
        @Min(2) @Max(3) int dims,
        @Min(0) int seed,
        @NotNull @Size(min = 2, max = 3) double[] query) {
}
