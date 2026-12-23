package com.yy.allgomath.mst.dto;

import java.util.List;

/** steps 는 가중치가 작은 간선부터(같으면 번호가 작은 것부터) 살펴본 순서다. 트리가 완성되면 남은 간선은 살펴보지 않는다. */
public record KruskalRun(List<KruskalStep> steps, int total, int accepted) {
}
