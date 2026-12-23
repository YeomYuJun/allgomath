package com.yy.allgomath.pathfinding.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/** 노드는 0..nodes-1 이다. 간선의 순서가 Bellman-Ford 가 한 라운드에서 완화하는 순서다. */
public record GraphPathRequest(
        @Min(2) @Max(8) int nodes,
        @NotNull @Size(max = 56) List<@NotNull @Valid GraphEdge> edges,
        int source) {
}
