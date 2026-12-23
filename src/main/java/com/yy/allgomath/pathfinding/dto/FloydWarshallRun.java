package com.yy.allgomath.pathfinding.dto;

import java.util.List;

/**
 * Floyd-Warshall 한 번의 기록.
 * start 는 처음 행렬(대각선 0, 간선이 있으면 그 가중치, 없으면 null), dist 는 마지막 행렬이다.
 * negativeCycle 은 마지막 행렬의 대각선에 음수가 있다는 뜻이다. updates 는 칸을 고친 횟수다.
 */
public record FloydWarshallRun(
        Integer[][] start,
        List<Round> rounds,
        Integer[][] dist,
        boolean negativeCycle,
        int updates) {

    /** 경유 노드 k 로 고친 칸들. 행, 열 순서로 살펴본 순서 그대로다. */
    public record Round(int k, List<Update> updates) {
    }

    /** dist[i][j] 가 dist[i][k] + dist[k][j] = value 로 줄었다. */
    public record Update(int i, int j, int value) {
    }
}
