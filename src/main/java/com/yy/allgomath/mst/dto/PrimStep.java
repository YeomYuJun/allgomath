package com.yy.allgomath.mst.dto;

/**
 * Prim 이 노드 하나를 트리에 넣은 기록.
 * candidates 는 고르기 직전에 트리에서 밖으로 나가는 간선 번호들(가벼운 순), edge 는 그중 고른 간선, node 는 새로 들어온 노드다.
 * 시작 노드와, 나가는 간선이 없어 새 덩어리를 시작한 노드는 edge 가 -1 이고 candidates 가 비어 있다.
 */
public record PrimStep(int edge, int node, int[] candidates) {
}
