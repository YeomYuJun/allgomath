package com.yy.allgomath.mst.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/** 무방향 간선. u, v 는 노드 번호(0부터), w 는 가중치. */
public record MstEdge(
        @Min(0) @Max(11) int u,
        @Min(0) @Max(11) int v,
        @Min(1) @Max(99) int w) {
}
