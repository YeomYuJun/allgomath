package com.yy.allgomath.mst.dto;

import java.util.List;

public record MstParams(int nodeCount, List<MstEdge> edges, int start, boolean compress) {
}
