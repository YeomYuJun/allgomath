package com.yy.allgomath.backtracking.dto;

/**
 * steps 의 한 단계는 {종류, 칸, 막은 퀸의 칸} 이다. 칸 번호는 행 * n + 열.
 * 종류: 0 놓음, 1 충돌(그 칸을 공격하는 퀸이 있어 놓지 못함), 2 뗌, 3 해(칸은 -1).
 * 막은 퀸의 칸은 충돌에서만 값이 있고 나머지는 -1 이다.
 *
 * @param solutions 미리 놓인 퀸을 둔 채로 가능한 해의 전체 수. steps 가 잘려도 전체를 센 값이다
 * @param truncated 단계 수가 상한을 넘어 steps 가 앞부분만 담겼는가
 * @param conflict  미리 놓인 퀸끼리 서로 공격해 탐색하지 않았는가. 이때 steps 는 비고 solutions 는 0 이다
 */
public record QueensResult(int n, int[][] steps, int solutions, boolean truncated, boolean conflict) {
}
