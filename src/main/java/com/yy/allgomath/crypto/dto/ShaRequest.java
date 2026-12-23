package com.yy.allgomath.crypto.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** message 는 UTF-8 로 55바이트까지(한 블록). compare 를 주면 그 입력의 해시와 달라진 비트 수를 함께 돌려준다. */
public record ShaRequest(
        @NotNull @Size(max = 55) String message,
        @Size(max = 55) String compare) {
}
