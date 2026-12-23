package com.yy.allgomath.crypto;

import com.yy.allgomath.common.exception.InvalidParameterException;
import com.yy.allgomath.crypto.dto.CurveParams;
import com.yy.allgomath.crypto.dto.CurveResult;
import com.yy.allgomath.crypto.dto.CurveStep;
import com.yy.allgomath.crypto.dto.RsaParams;
import com.yy.allgomath.crypto.dto.RsaResult;
import com.yy.allgomath.crypto.dto.RsaStep;
import com.yy.allgomath.crypto.dto.ShaParams;
import com.yy.allgomath.crypto.dto.ShaResult;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CryptoServiceTest {

    private final CurveService curve = new CurveService();
    private final RsaService rsa = new RsaService();
    private final ShaService sha = new ShaService();

    /** y² = x³ + 2x + 2 (mod 17), P = (5, 1). 점은 무한원점까지 19개이고 P 의 위수도 19 다. */
    private CurveResult mod17(int k) {
        return curve.compute(new CurveParams("finite", 2, 2, 17, k, 5.0, 1.0));
    }

    @Test
    void finite_curve_multiples_match_the_known_table() {
        double[][] want = {null, null, {6, 3}, {10, 6}, {3, 1}, {9, 16}, {16, 13}, {0, 6}, {13, 7}, {7, 6}, {7, 11}};
        for (int k = 2; k < want.length; k++) assertArrayEquals(want[k], mod17(k).result(), "k=" + k);
        CurveResult r = mod17(2);
        assertEquals(19, r.order());
        assertEquals(18, r.points().length);
        assertArrayEquals(new double[]{5, 1}, r.base());
        assertArrayEquals(new double[]{5, 16}, mod17(18).result());
        assertNull(mod17(19).result());
        assertArrayEquals(new double[]{5, 1}, mod17(20).result());
    }

    @Test
    void finite_curve_steps_follow_the_bits_and_stay_on_the_curve() {
        CurveResult r = mod17(13); // 1101
        String[] ops = {"double", "add", "double", "double", "add"};
        int[] multiples = {2, 3, 6, 12, 13};
        assertEquals(ops.length, r.steps().size());
        assertEquals(3, r.doubles());
        assertEquals(2, r.adds());
        for (int i = 0; i < ops.length; i++) {
            CurveStep s = r.steps().get(i);
            assertEquals(ops[i], s.op());
            assertEquals(multiples[i], s.multiple());
            for (double[] pt : new double[][]{s.from(), s.with(), s.third(), s.sum()}) {
                long x = (long) pt[0], y = (long) pt[1];
                assertEquals((x * x * x + 2 * x + 2) % 17, y * y % 17);
            }
            assertEquals(s.third()[0], s.sum()[0]);
            assertEquals(17, s.third()[1] + s.sum()[1]);
        }
        assertArrayEquals(r.result(), r.steps().get(4).sum());
    }

    @Test
    void finite_curve_picks_a_base_point_when_none_is_given() {
        CurveResult r = curve.compute(new CurveParams("finite", 2, 2, 17, 2, null, null));
        assertArrayEquals(new double[]{0, 6}, r.base());
    }

    @Test
    void real_curve_doubling_is_the_tangent_construction() {
        // y² = x³ − x + 1, P = (0, 1). 접선의 기울기는 −1/2 이고 다시 만나는 점은 (0.25, 0.875) 다
        CurveResult r = curve.compute(new CurveParams("real", -1, 1, 0, 2, 0.0, 1.0));
        assertNull(r.points());
        assertEquals(1, r.steps().size());
        CurveStep s = r.steps().get(0);
        assertArrayEquals(new double[]{0, 1}, s.from(), 1e-12);
        assertArrayEquals(new double[]{0.25, 0.875}, s.third(), 1e-12);
        assertArrayEquals(new double[]{0.25, -0.875}, r.result(), 1e-12);

        CurveResult lower = curve.compute(new CurveParams("real", -1, 1, 0, 2, 0.0, -1.0));
        assertArrayEquals(new double[]{0.25, 0.875}, lower.result(), 1e-12);

        CurveResult far = curve.compute(new CurveParams("real", -1, 1, 0, 11, 0.0, 1.0));
        double[] p = far.result();
        assertEquals(p[0] * p[0] * p[0] - p[0] + 1, p[1] * p[1], 1e-5 * Math.max(1, p[1] * p[1]));
    }

    @Test
    void invalid_curves_are_rejected() {
        CurveParams[] bad = {
                new CurveParams("complex", -1, 1, 0, 2, 0.0, 1.0),
                new CurveParams("real", 0, 0, 0, 2, 1.0, 1.0),
                new CurveParams("real", -1, 1, 0, 2, -3.0, 1.0),
                new CurveParams("real", -1, 1, 0, 2, null, null),
                new CurveParams("real", -1, 1, 0, 1, 0.0, 1.0),
                new CurveParams("finite", 2, 2, 15, 2, null, null),
                new CurveParams("finite", 2, 2, 17, 2, 5.0, 2.0),
                new CurveParams("finite", 2, 2, 17, 2, 5.5, 1.0),
        };
        for (CurveParams p : bad) assertThrows(InvalidParameterException.class, () -> curve.compute(p));
    }

    @Test
    void rsa_matches_the_textbook_example() {
        RsaResult r = rsa.compute(new RsaParams(61, 53, 17, 65));
        assertEquals(3233, r.n());
        assertEquals(3120, r.phi());
        assertEquals(2753, r.d());
        assertEquals(2790, r.c());
        assertEquals(3233, r.table().length);
        assertEquals(2790, r.table()[65]);
        assertEquals(0, r.table()[0]);
        assertEquals(1, r.table()[1]);

        // 17 = 10001(2): 제곱 네 번에 곱하기 한 번
        List<RsaStep> enc = r.encrypt();
        String[] ops = {"square", "square", "square", "square", "multiply"};
        int[] exponents = {2, 4, 8, 16, 17};
        assertEquals(ops.length, enc.size());
        for (int i = 0; i < ops.length; i++) {
            assertEquals(ops[i], enc.get(i).op());
            assertEquals(exponents[i], enc.get(i).exponent());
        }
        assertEquals(65 * 65 % 3233, enc.get(0).value());
        RsaStep last = r.decrypt().get(r.decrypt().size() - 1);
        assertEquals(2753, last.exponent());
        assertEquals(65, last.value());
    }

    @Test
    void rsa_decrypts_every_message_back() {
        for (int[] key : new int[][]{{5, 7, 5}, {11, 13, 7}, {61, 67, 7}}) {
            for (int m = 0; m < key[0] * key[1]; m += 37) {
                RsaResult r = rsa.compute(new RsaParams(key[0], key[1], key[2], m));
                assertEquals(1, (long) r.e() * r.d() % r.phi());
                assertEquals(m, r.decrypt().get(r.decrypt().size() - 1).value());
            }
        }
    }

    @Test
    void invalid_rsa_keys_are_rejected() {
        RsaParams[] bad = {
                new RsaParams(61, 61, 17, 65), new RsaParams(60, 53, 17, 65), new RsaParams(61, 71, 17, 65),
                new RsaParams(61, 53, 15, 65), new RsaParams(61, 53, 3120, 65), new RsaParams(61, 53, 17, 3233),
        };
        for (RsaParams p : bad) assertThrows(InvalidParameterException.class, () -> rsa.compute(p));
    }

    @Test
    void sha_digest_matches_message_digest() throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        String[] inputs = {"", "a", "abc", "AllgoMath", "한글 입력", "1234567890123456789012345678901234567890123456789012345"};
        for (String in : inputs) {
            ShaResult r = sha.compute(new ShaParams(in, null));
            assertEquals(HexFormat.of().formatHex(md.digest(in.getBytes(StandardCharsets.UTF_8))), r.digest().hex());
            assertEquals(65, r.rounds().size());
            assertEquals("6a09e667bb67ae853c6ef372a54ff53a510e527f9b05688c1f83d9ab5be0cd19", r.rounds().get(0).hex());
            assertNull(r.other());
            assertEquals(-1, r.changedBits());
            r.rounds().forEach(p -> assertTrue(p.x() >= 0 && p.x() < 1 && p.y() >= 0 && p.y() < 1));
        }
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
                sha.compute(new ShaParams("abc", null)).digest().hex());
    }

    @Test
    void sha_point_reads_the_two_halves_as_fractions() {
        // 처음 상태의 앞 절반은 6a09e667bb67ae85 로, 뒤 절반은 510e527f9b05688c 로 시작한다
        ShaResult r = sha.compute(new ShaParams("abc", null));
        assertEquals(0x6a09e667bb67ae85L / Math.pow(2, 64), r.rounds().get(0).x(), 1e-12);
        assertEquals(0x510e527f9b05688cL / Math.pow(2, 64), r.rounds().get(0).y(), 1e-12);
    }

    @Test
    void sha_counts_changed_bits_against_the_compared_input() {
        ShaResult same = sha.compute(new ShaParams("abc", "abc"));
        assertEquals(0, same.changedBits());
        assertEquals(same.digest().hex(), same.other().hex());
        ShaResult r = sha.compute(new ShaParams("abc", "abd"));
        assertNotEquals(r.digest().hex(), r.other().hex());
        assertTrue(r.changedBits() > 64 && r.changedBits() < 192);
    }

    @Test
    void sha_rejects_inputs_longer_than_one_block() {
        assertThrows(InvalidParameterException.class, () -> sha.compute(new ShaParams("a".repeat(56), null)));
        // 한글은 글자당 3바이트다
        assertThrows(InvalidParameterException.class, () -> sha.compute(new ShaParams("가".repeat(19), null)));
        assertThrows(InvalidParameterException.class, () -> sha.compute(new ShaParams("abc", "a".repeat(56))));
    }
}
