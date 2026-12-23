package com.yy.allgomath.segtree.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * action 이 query 면 left, right(0부터 세는 양 끝, 둘 다 포함)를, update 면 index 와 value 를 쓴다. build 는 둘 다 쓰지 않는다.
 * update 의 values 는 값을 바꾸기 전의 배열이다.
 */
public record SegmentTreeRequest(
        @NotNull @Size(min = 2, max = 32) int[] values,
        @NotNull @Pattern(regexp = "sum|min|max") String op,
        @NotNull @Pattern(regexp = "build|query|update") String action,
        Integer left,
        Integer right,
        Integer index,
        Integer value) {
}
