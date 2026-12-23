package com.yy.allgomath.pathfinding.graph;

/** 정점에서 목표까지 남은 비용의 추정값. 실제 남은 비용보다 크면 안 된다. */
@FunctionalInterface
public interface Heuristic {

    Heuristic ZERO = node -> 0L;

    long estimate(int node);
}
