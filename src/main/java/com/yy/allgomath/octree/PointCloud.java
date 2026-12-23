package com.yy.allgomath.octree;

import com.yy.allgomath.common.exception.InvalidParameterException;

import java.util.Random;

/**
 * 0~1 상자 안의 점을 분포, 점 수, 시드로 만든다. 같은 값이면 같은 점이 나온다.
 * 난수는 Random.nextDouble() 만 쓰고 정규 난수는 Box-Muller 식으로 직접 계산한다(nextGaussian 의 구현에 기대지 않는다).
 * 좌표는 0~1 로 자른 뒤 소수 넷째 자리로 반올림한다. 응답에 나간 값과 서버가 거리를 재는 값이 같아진다.
 */
public final class PointCloud {

    private static final int CLUSTERS = 5;
    private static final double SPREAD = 0.06;
    private static final double RADIUS = 0.4;

    private PointCloud() {
    }

    public static double[][] generate(String distribution, int count, int seed, int dims) {
        if (distribution == null) throw new InvalidParameterException("distribution이 필요합니다.");
        Random rnd = new Random(seed);
        double[][] pts = new double[count][dims];
        switch (distribution) {
            case "uniform" -> {
                for (double[] p : pts) for (int d = 0; d < dims; d++) p[d] = rnd.nextDouble();
            }
            case "clustered" -> {
                double[][] centers = new double[CLUSTERS][dims];
                for (double[] c : centers) for (int d = 0; d < dims; d++) c[d] = 0.15 + 0.7 * rnd.nextDouble();
                for (double[] p : pts) {
                    double[] c = centers[Math.min(CLUSTERS - 1, (int) (rnd.nextDouble() * CLUSTERS))];
                    for (int d = 0; d < dims; d++) p[d] = c[d] + SPREAD * normal(rnd);
                }
            }
            case "surface" -> {
                for (double[] p : pts) {
                    double len = 0;
                    for (int d = 0; d < dims; d++) {
                        p[d] = normal(rnd);
                        len += p[d] * p[d];
                    }
                    len = Math.sqrt(len);
                    for (int d = 0; d < dims; d++) p[d] = len == 0 ? 0.5 : 0.5 + RADIUS * p[d] / len;
                }
            }
            default -> throw new InvalidParameterException(
                    "distribution은 uniform, clustered, surface 중 하나여야 합니다.");
        }
        for (double[] p : pts) {
            for (int d = 0; d < dims; d++) {
                p[d] = Math.round(Math.max(0, Math.min(1, p[d])) * 10000.0) / 10000.0;
            }
        }
        return pts;
    }

    /** 균등 난수 둘로 표준 정규 난수 하나. 1 - u 로 0 의 로그를 피한다. */
    private static double normal(Random rnd) {
        double u1 = 1.0 - rnd.nextDouble();
        double u2 = rnd.nextDouble();
        return Math.sqrt(-2.0 * Math.log(u1)) * Math.cos(2.0 * Math.PI * u2);
    }
}
