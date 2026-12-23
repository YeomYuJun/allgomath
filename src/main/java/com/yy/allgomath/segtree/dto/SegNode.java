package com.yy.allgomath.segtree.dto;

/** 트리의 노드 하나. id 는 뿌리가 1 이고 자식이 2*id, 2*id+1 이다. lo~hi 는 맡은 배열 구간(둘 다 포함). */
public record SegNode(int id, int lo, int hi, int value) {
}
