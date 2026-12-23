package com.yy.allgomath.crypto.dto;

/**
 * 반복 제곱의 한 단계. op 는 square(값을 제곱) 또는 multiply(밑을 한 번 곱한다).
 * 이 단계가 끝났을 때 value 는 밑의 exponent 제곱을 n 으로 나눈 나머지다.
 */
public record RsaStep(String op, int exponent, int value) {
}
