package com.yy.allgomath.octree.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record OctreeBuildRequest(
        @NotNull String distribution,
        @Min(50) @Max(2000) int count,
        @Min(1) @Max(16) int capacity,
        @Min(2) @Max(3) int dims,
        @Min(0) int seed) {
}
