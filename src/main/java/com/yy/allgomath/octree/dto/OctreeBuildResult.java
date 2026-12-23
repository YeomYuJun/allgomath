package com.yy.allgomath.octree.dto;

public record OctreeBuildResult(int dims, double[][] points, TreeNodes nodes, int depth, int leaves) {
}
