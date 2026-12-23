package com.yy.allgomath.pathfinding.graph;

/** 정점이 0..size-1 인 가중치 그래프. 간선은 저장하지 않고 요청받을 때 낸다. */
public interface WeightedGraph {

    int size();

    void forEachEdge(int u, EdgeVisitor visitor);

    @FunctionalInterface
    interface EdgeVisitor {
        void visit(int to, int weight);
    }
}
