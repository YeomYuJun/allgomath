package com.yy.allgomath.mst.dto;

/** components 는 이어진 덩어리의 수다. 1 이면 신장 트리, 2 이상이면 신장 숲이다. */
public record MstResult(KruskalRun kruskal, PrimRun prim, int components) {
}
