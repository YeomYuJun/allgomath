package com.yy.allgomath.octree.dto;

/**
 * 상자마다 한 칸씩인 배열 넷. 뿌리는 0번이다.
 * parent 는 부모 번호(뿌리 -1), octant 는 부모 안의 자리(비트 0 은 x 가 가운데 이상, 비트 1 은 y, 비트 2 는 z),
 * born 은 이 상자가 생겼을 때까지 넣은 점의 수, firstChild 는 번호가 이어진 자식 2^dims 개 중 첫 번호(잎은 -1)다.
 */
public record TreeNodes(int[] parent, int[] octant, int[] born, int[] firstChild) {
}
