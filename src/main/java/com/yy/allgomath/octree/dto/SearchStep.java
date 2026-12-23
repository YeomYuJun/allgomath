package com.yy.allgomath.octree.dto;

/**
 * 탐색의 한 단계. type 은 open(잎이 아닌 상자를 연다), scan(잎의 점들과 거리를 잰다),
 * prune(구와 겹치지 않는 상자들을 열지 않는다) 중 하나다.
 * node 는 open·scan 의 상자(prune 은 -1), nodes 는 prune 이 버린 상자들, points 는 scan 이 거리를 잰 점들,
 * best 와 radius 는 이 단계가 끝났을 때 가장 가까운 점과 그 거리(아직 없으면 -1)다.
 */
public record SearchStep(String type, int node, int[] nodes, int[] points, int best, double radius) {
}
