package com.yy.allgomath.crypto.dto;

/**
 * double-and-add 의 한 단계. op 는 double(from 을 두 배로) 또는 add(from 에 P 를 더한다).
 * from 과 with 를 잇는 직선(double 은 접선)이 곡선과 다시 만나는 점이 third 이고, third 를 x축에 대칭한 점이 sum 이다.
 * multiple 은 sum 이 P 의 몇 배인지다. 점은 [x, y] 이고 무한원점은 null 이다.
 * slope 는 직선의 기울기(finite 에서는 p 로 나눈 나머지)이고 직선이 세로이거나 작도가 없으면 null 이다.
 */
public record CurveStep(String op, int multiple, double[] from, double[] with, double[] third, double[] sum,
                        Double slope) {
}
