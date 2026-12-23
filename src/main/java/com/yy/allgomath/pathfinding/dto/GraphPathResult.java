package com.yy.allgomath.pathfinding.dto;

/**
 * 같은 그래프에 두 알고리즘을 돌린 기록.
 * dijkstra 는 노드를 한 번 확정하면 다시 고치지 않는 Dijkstra 가 내는 거리다(닿지 못하면 null).
 * 음수 간선이 있으면 bellmanFord.dist 와 다를 수 있고, 화면이 그 차이를 보여 준다.
 */
public record GraphPathResult(BellmanFordRun bellmanFord, FloydWarshallRun floydWarshall, Integer[] dijkstra) {
}
