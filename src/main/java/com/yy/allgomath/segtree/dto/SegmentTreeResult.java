package com.yy.allgomath.segtree.dto;

import java.util.List;

/**
 * nodes 는 요청의 values 로 만든 트리(id 오름차순). update 에서는 값을 바꾸기 전의 트리다.
 * result 는 query 면 구간의 값, build 와 update 면 끝난 뒤 뿌리의 값이다.
 */
public record SegmentTreeResult(List<SegNode> nodes, List<SegStep> steps, int result) {
}
