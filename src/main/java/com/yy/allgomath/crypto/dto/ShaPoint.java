package com.yy.allgomath.crypto.dto;

/** 256비트 값 하나. hex 는 64자, x 는 앞 128비트, y 는 뒤 128비트를 0 이상 1 미만의 수로 읽은 값이다. */
public record ShaPoint(String hex, double x, double y) {
}
