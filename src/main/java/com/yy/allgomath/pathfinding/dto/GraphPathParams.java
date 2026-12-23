package com.yy.allgomath.pathfinding.dto;

import java.util.List;

public record GraphPathParams(int nodes, List<GraphEdge> edges, int source) {
}
