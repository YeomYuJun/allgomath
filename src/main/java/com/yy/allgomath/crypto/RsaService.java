package com.yy.allgomath.crypto;

import com.yy.allgomath.common.exception.InvalidParameterException;
import com.yy.allgomath.crypto.dto.RsaParams;
import com.yy.allgomath.crypto.dto.RsaResult;
import com.yy.allgomath.crypto.dto.RsaStep;
import com.yy.allgomath.simulation.Computer;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/** 작은 소수 둘로 RSA 키를 만들고 평문 하나의 암호화와 복호화를 반복 제곱의 단계로 돌려준다. */
@Service
public class RsaService implements Computer<RsaParams, RsaResult> {

    @Override
    public RsaResult compute(RsaParams params) {
        int p = params.p(), q = params.q(), e = params.e(), m = params.m();
        if (p < 5 || p > 67 || q < 5 || q > 67 || !Primes.isPrime(p) || !Primes.isPrime(q)) {
            throw new InvalidParameterException("p와 q는 5~67 사이의 소수여야 합니다.");
        }
        if (p == q) throw new InvalidParameterException("p와 q는 서로 달라야 합니다.");
        int n = p * q, phi = (p - 1) * (q - 1);
        if (e < 3 || e >= phi || Primes.gcd(e, phi) != 1) {
            throw new InvalidParameterException("e는 3 이상 (p-1)(q-1) 미만이고 (p-1)(q-1)과 서로소여야 합니다.");
        }
        if (m < 0 || m >= n) throw new InvalidParameterException("m은 0 이상 n 미만이어야 합니다.");

        int d = (int) Primes.inverseOf(e, phi);
        List<RsaStep> encrypt = powerSteps(m, e, n);
        int c = encrypt.get(encrypt.size() - 1).value();
        int[] table = new int[n];
        for (int i = 0; i < n; i++) table[i] = (int) Primes.power(i, e, n);
        return new RsaResult(n, phi, e, d, m, c, encrypt, powerSteps(c, d, n), table);
    }

    /** exp 의 비트를 위에서부터 읽는다. 비트마다 값을 제곱하고, 비트가 1 이면 밑을 한 번 곱한다. exp 는 2 이상이다. */
    static List<RsaStep> powerSteps(int base, int exp, int mod) {
        List<RsaStep> steps = new ArrayList<>();
        long value = base % mod;
        int exponent = 1;
        for (int bit = 30 - Integer.numberOfLeadingZeros(exp); bit >= 0; bit--) {
            value = value * value % mod;
            exponent *= 2;
            steps.add(new RsaStep("square", exponent, (int) value));
            if ((exp >> bit & 1) == 1) {
                value = value * base % mod;
                exponent += 1;
                steps.add(new RsaStep("multiply", exponent, (int) value));
            }
        }
        return steps;
    }
}
