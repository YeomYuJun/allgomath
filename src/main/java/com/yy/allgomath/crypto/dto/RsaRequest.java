package com.yy.allgomath.crypto.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/** 서로 다른 소수 p, q 와 공개 지수 e, 평문 m. n = pq 는 최대 61 × 67 = 4087 이다. */
public record RsaRequest(
        @Min(5) @Max(67) int p,
        @Min(5) @Max(67) int q,
        @Min(3) @Max(4000) int e,
        @Min(0) @Max(4086) int m) {
}
