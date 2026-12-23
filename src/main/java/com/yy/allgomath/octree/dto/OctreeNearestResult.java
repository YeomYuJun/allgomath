package com.yy.allgomath.octree.dto;

import java.util.List;

/** truncated 가 참이면 steps 는 상한에서 끊긴 것이고 나머지 값은 끝까지 계산한 결과다. */
public record OctreeNearestResult(double[] query, List<SearchStep> steps, int nearest, double distance,
                                  int distanceCount, int opened, boolean truncated) {
}
