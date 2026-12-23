package com.yy.allgomath.crypto;

/** 작은 정수의 소수 판정과 나머지 연산. */
final class Primes {

    private Primes() {
    }

    static boolean isPrime(int n) {
        if (n < 2) return false;
        for (int d = 2; (long) d * d <= n; d++) if (n % d == 0) return false;
        return true;
    }

    static int gcd(int a, int b) {
        return b == 0 ? a : gcd(b, a % b);
    }

    /** base^exp mod mod. mod 는 2^31 보다 작다. */
    static long power(long base, long exp, long mod) {
        long result = 1 % mod, b = Math.floorMod(base, mod);
        for (long e = exp; e > 0; e >>= 1) {
            if ((e & 1) == 1) result = result * b % mod;
            b = b * b % mod;
        }
        return result;
    }

    /** mod 가 소수일 때 v 의 곱셈 역원. */
    static long inverse(long v, long mod) {
        return power(v, mod - 2, mod);
    }

    /** a 와 mod 가 서로소일 때 a 의 곱셈 역원(확장 유클리드). */
    static long inverseOf(long a, long mod) {
        long r0 = mod, r1 = Math.floorMod(a, mod), t0 = 0, t1 = 1;
        while (r1 != 0) {
            long quot = r0 / r1, r = r0 - quot * r1, t = t0 - quot * t1;
            r0 = r1;
            r1 = r;
            t0 = t1;
            t1 = t;
        }
        return Math.floorMod(t0, mod);
    }
}
