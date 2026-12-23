package com.yy.allgomath.segtree.dto;

public record SegmentTreeParams(int[] values, String op, String action,
                                Integer left, Integer right, Integer index, Integer value) {
}
