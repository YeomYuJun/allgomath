package com.yy.allgomath.pathfinding.dto;

import java.util.List;

/**
 * Bellman-Ford 한 번의 기록.
 * dist 는 마지막 완화 라운드 뒤의 거리(닿지 못하면 null), parent 는 그 거리를 준 간선의 출발 노드(없으면 -1)다.
 * cycle 은 음수 사이클의 노드를 간선 방향 순서로 담는다(없으면 빈 배열).
 * relaxations 는 살펴본 간선 수, updates 는 거리를 고친 횟수다. 둘 다 확인 라운드는 세지 않는다.
 */
public record BellmanFordRun(
        List<Round> rounds,
        Integer[] dist,
        int[] parent,
        boolean negativeCycle,
        int[] cycle,
        int relaxations,
        int updates) {

    /**
     * 모든 간선을 요청의 순서대로 한 번씩 살펴본 기록. round 는 1 부터 센다.
     * check 가 true 면 V-1 라운드 뒤의 확인 라운드라 거리를 고치지 않는다.
     */
    public record Round(int round, boolean check, List<Relaxation> steps, int updates) {
    }

    /**
     * 간선 하나를 살펴본 결과. edge 는 요청 edges 의 순번, candidate 는 dist[u] + w(u 에 닿지 못했으면 null)다.
     * updated 는 candidate 가 dist[v] 보다 작았다는 뜻이다. 확인 라운드에서는 거리를 고치지 않고 표시만 한다.
     */
    public record Relaxation(int edge, Integer candidate, boolean updated) {
    }
}
