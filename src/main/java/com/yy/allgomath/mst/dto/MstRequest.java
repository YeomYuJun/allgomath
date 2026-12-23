package com.yy.allgomath.mst.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/** start 는 Prim 이 시작하는 노드, compress 는 Kruskal 의 find 가 경로 압축을 하는지다. */
public record MstRequest(
        @Min(1) @Max(12) int nodeCount,
        @NotNull @Size(max = 30) List<@NotNull @Valid MstEdge> edges,
        @Min(0) @Max(11) int start,
        boolean compress) {
}
