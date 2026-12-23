package com.yy.allgomath.mst.dto;

/**
 * Kruskal 이 간선 하나를 살펴본 기록.
 * edge 는 요청의 간선 번호, findU 와 findV 는 두 끝점에서 대표까지 parent 를 따라간 노드들(끝점부터 대표까지),
 * accepted 는 두 대표가 달라 채택했는지, parent 는 이 단계가 끝난 뒤(경로 압축과 합치기 뒤)의 parent 배열이다.
 */
public record KruskalStep(int edge, boolean accepted, int[] findU, int[] findV, int[] parent) {
}
