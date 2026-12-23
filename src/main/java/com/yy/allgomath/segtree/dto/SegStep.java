package com.yy.allgomath.segtree.dto;

/**
 * 단계 하나. node 는 {@link SegNode#id()}.
 * build: 노드에 value 를 담는다(자식이 먼저 나온다).
 * inside: 질의 구간에 완전히 포함된 노드. value 는 이 노드까지 모은 결과.
 * partial: 일부만 겹쳐 두 자식으로 내려가는 노드. outside: 겹치지 않는 노드. 둘의 value 는 노드의 값.
 * descend: 갱신할 잎으로 내려가며 지나는 노드. set: 잎의 값을 value 로 바꾼다. pull: 노드를 value 로 다시 계산한다.
 */
public record SegStep(String type, int node, int value) {
}
