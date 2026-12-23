package com.yy.allgomath.crypto;

import com.yy.allgomath.common.exception.InvalidParameterException;
import com.yy.allgomath.crypto.dto.CurveParams;
import com.yy.allgomath.crypto.dto.CurveResult;
import com.yy.allgomath.crypto.dto.CurveStep;
import com.yy.allgomath.simulation.Computer;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 곡선 y² = x³ + ax + b 에서 kP 를 double-and-add 로 구하고 단계마다 작도에 쓰는 점들을 돌려준다.
 * finite 는 정수 연산(소수 p 로 나눈 나머지), real 은 실수 좌표다.
 */
@Service
public class CurveService implements Computer<CurveParams, CurveResult> {

    /** real 에서 P 의 가로 좌표가 가질 수 있는 절댓값의 상한. */
    static final double X_LIMIT = 10;
    /** real 에서 좌표의 절댓값이 이 값을 넘으면 그릴 수 없는 것으로 본다. */
    static final double COORD_LIMIT = 1e9;
    private static final double EPS = 1e-9;

    /** third 는 두 점을 잇는 직선이 곡선과 다시 만나는 점과 직선의 기울기 [x, y, 기울기]. 직선이 세로면 null(합이 무한원점). */
    private interface Chord {
        double[] third(double[] from, double[] with);

        double[] mirror(double[] point);
    }

    @Override
    public CurveResult compute(CurveParams params) {
        int a = params.a(), b = params.b(), k = params.k();
        if (k < 2 || k > 255) throw new InvalidParameterException("k는 2~255 사이여야 합니다.");
        if (4 * a * a * a + 27 * b * b == 0) {
            throw new InvalidParameterException("4a³ + 27b² 이 0 이면 곡선에 뾰족한 점이 생겨 덧셈을 정의할 수 없습니다.");
        }
        if ("real".equals(params.field())) return real(params);
        if ("finite".equals(params.field())) return finite(params);
        throw new InvalidParameterException("field는 real 또는 finite여야 합니다.");
    }

    private CurveResult real(CurveParams q) {
        int a = q.a(), b = q.b();
        if (q.x() == null || q.y() == null) throw new InvalidParameterException("real 에서는 x와 y가 있어야 합니다.");
        double x = q.x();
        if (!Double.isFinite(x) || !Double.isFinite(q.y()) || Math.abs(x) > X_LIMIT) {
            throw new InvalidParameterException("x는 -10~10 사이여야 합니다.");
        }
        double f = x * x * x + a * x + b;
        if (f < 0) throw new InvalidParameterException("이 x 에는 곡선 위의 점이 없습니다.");
        double[] base = {x, q.y() < 0 ? -Math.sqrt(f) : Math.sqrt(f)};
        Chord chord = new Chord() {
            @Override
            public double[] third(double[] p1, double[] p2) {
                double slope;
                if (Math.abs(p1[0] - p2[0]) < EPS) {
                    if (Math.abs(p1[1] - p2[1]) > EPS || Math.abs(p1[1]) < EPS) return null;
                    slope = (3 * p1[0] * p1[0] + a) / (2 * p1[1]);
                } else {
                    slope = (p2[1] - p1[1]) / (p2[0] - p1[0]);
                }
                double x3 = slope * slope - p1[0] - p2[0], y3 = p1[1] + slope * (x3 - p1[0]);
                if (!Double.isFinite(x3) || !Double.isFinite(y3) || Math.abs(x3) > COORD_LIMIT || Math.abs(y3) > COORD_LIMIT) {
                    throw new InvalidParameterException("점이 너무 멀리 갑니다. k 나 P 를 바꿔 주세요.");
                }
                return new double[]{x3, y3, slope};
            }

            @Override
            public double[] mirror(double[] p) {
                return new double[]{p[0], -p[1]};
            }
        };
        return run(q, 0, base, chord, null);
    }

    private CurveResult finite(CurveParams q) {
        int p = q.p();
        if (p < 5 || p > 97 || !Primes.isPrime(p)) throw new InvalidParameterException("p는 5~97 사이의 소수여야 합니다.");
        long a = Math.floorMod(q.a(), p), b = Math.floorMod(q.b(), p);
        if ((4 * a * a * a + 27 * b * b) % p == 0) {
            throw new InvalidParameterException("4a³ + 27b² 이 p 의 배수이면 덧셈을 정의할 수 없습니다.");
        }
        List<int[]> points = new ArrayList<>();
        for (int x = 0; x < p; x++) {
            long f = (((long) x * x % p) * x + a * x + b) % p;
            for (int y = 0; y < p; y++) if ((long) y * y % p == f) points.add(new int[]{x, y});
        }
        if (points.isEmpty()) throw new InvalidParameterException("이 곡선에는 점이 없습니다.");

        double[] base;
        if (q.x() == null && q.y() == null) {
            int[] first = points.stream().filter(pt -> pt[1] != 0).findFirst().orElse(points.get(0));
            base = new double[]{first[0], first[1]};
        } else {
            if (q.x() == null || q.y() == null) throw new InvalidParameterException("x와 y는 함께 주어야 합니다.");
            double x = q.x(), y = q.y();
            boolean on = x == Math.rint(x) && y == Math.rint(y)
                    && points.stream().anyMatch(pt -> pt[0] == x && pt[1] == y);
            if (!on) throw new InvalidParameterException("(x, y)는 곡선 위의 정수 점이어야 합니다.");
            base = new double[]{x, y};
        }
        Chord chord = new Chord() {
            @Override
            public double[] third(double[] p1, double[] p2) {
                long x1 = (long) p1[0], y1 = (long) p1[1], x2 = (long) p2[0], y2 = (long) p2[1], slope;
                if (x1 == x2) {
                    if (y1 != y2 || y1 == 0) return null;
                    slope = (3 * x1 * x1 + a) % p * Primes.inverse(2 * y1 % p, p) % p;
                } else {
                    slope = Math.floorMod(y2 - y1, p) * Primes.inverse(Math.floorMod(x2 - x1, p), p) % p;
                }
                long x3 = Math.floorMod(slope * slope - x1 - x2, p), y3 = Math.floorMod(y1 + slope * (x3 - x1), p);
                return new double[]{x3, y3, slope};
            }

            @Override
            public double[] mirror(double[] pt) {
                return new double[]{pt[0], Math.floorMod(-(long) pt[1], p)};
            }
        };
        return run(q, p, base, chord, points.toArray(new int[0][]));
    }

    /** k 의 비트를 위에서부터 읽는다. 비트마다 지금 점을 두 배로 하고, 비트가 1 이면 P 를 더한다. */
    private CurveResult run(CurveParams q, int p, double[] base, Chord chord, int[][] points) {
        List<CurveStep> steps = new ArrayList<>();
        double[] acc = base;
        int multiple = 1, doubles = 0, adds = 0;
        for (int bit = 30 - Integer.numberOfLeadingZeros(q.k()); bit >= 0; bit--) {
            multiple *= 2;
            acc = step(steps, "double", multiple, acc, acc, chord);
            doubles++;
            if ((q.k() >> bit & 1) == 1) {
                multiple += 1;
                acc = step(steps, "add", multiple, acc, base, chord);
                adds++;
            }
        }
        return new CurveResult(q.field(), q.a(), q.b(), p, q.k(), base, steps, acc, doubles, adds, points,
                points == null ? 0 : points.length + 1);
    }

    private static double[] step(List<CurveStep> steps, String op, int multiple, double[] from, double[] with, Chord chord) {
        double[] third = null, sum;
        Double slope = null;
        if (from == null) sum = with; // 무한원점에 더하면 더한 점 그대로다
        else if (with == null) sum = from;
        else {
            double[] met = chord.third(from, with);
            if (met != null) {
                third = new double[]{met[0], met[1]};
                slope = met[2];
            }
            sum = third == null ? null : chord.mirror(third);
        }
        steps.add(new CurveStep(op, multiple, from, with, third, sum, slope));
        return sum;
    }
}
