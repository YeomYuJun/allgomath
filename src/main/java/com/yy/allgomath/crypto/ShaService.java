package com.yy.allgomath.crypto;

import com.yy.allgomath.common.exception.InvalidParameterException;
import com.yy.allgomath.crypto.dto.ShaParams;
import com.yy.allgomath.crypto.dto.ShaPoint;
import com.yy.allgomath.crypto.dto.ShaResult;
import com.yy.allgomath.simulation.Computer;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** 한 블록에 들어가는 입력의 SHA-256 을 라운드마다의 상태와 함께 돌려준다. */
@Service
public class ShaService implements Computer<ShaParams, ShaResult> {

    /** 한 블록(64바이트)에서 1바이트의 끝 표시와 8바이트의 길이를 뺀 입력의 최대 길이. */
    static final int MAX_BYTES = 55;

    private static final int[] INIT = {
            0x6a09e667, 0xbb67ae85, 0x3c6ef372, 0xa54ff53a, 0x510e527f, 0x9b05688c, 0x1f83d9ab, 0x5be0cd19};
    private static final int[] K = {
            0x428a2f98, 0x71374491, 0xb5c0fbcf, 0xe9b5dba5, 0x3956c25b, 0x59f111f1, 0x923f82a4, 0xab1c5ed5,
            0xd807aa98, 0x12835b01, 0x243185be, 0x550c7dc3, 0x72be5d74, 0x80deb1fe, 0x9bdc06a7, 0xc19bf174,
            0xe49b69c1, 0xefbe4786, 0x0fc19dc6, 0x240ca1cc, 0x2de92c6f, 0x4a7484aa, 0x5cb0a9dc, 0x76f988da,
            0x983e5152, 0xa831c66d, 0xb00327c8, 0xbf597fc7, 0xc6e00bf3, 0xd5a79147, 0x06ca6351, 0x14292967,
            0x27b70a85, 0x2e1b2138, 0x4d2c6dfc, 0x53380d13, 0x650a7354, 0x766a0abb, 0x81c2c92e, 0x92722c85,
            0xa2bfe8a1, 0xa81a664b, 0xc24b8b70, 0xc76c51a3, 0xd192e819, 0xd6990624, 0xf40e3585, 0x106aa070,
            0x19a4c116, 0x1e376c08, 0x2748774c, 0x34b0bcb5, 0x391c0cb3, 0x4ed8aa4a, 0x5b9cca4f, 0x682e6ff3,
            0x748f82ee, 0x78a5636f, 0x84c87814, 0x8cc70208, 0x90befffa, 0xa4506ceb, 0xbef9a3f7, 0xc67178f2};

    @Override
    public ShaResult compute(ShaParams params) {
        if (params.message() == null) throw new InvalidParameterException("message가 있어야 합니다.");
        byte[] input = bytesOf(params.message());
        List<ShaPoint> rounds = new ArrayList<>(65);
        int[] digest = hash(input, rounds);
        ShaPoint other = null;
        int changed = -1;
        if (params.compare() != null) {
            int[] before = hash(bytesOf(params.compare()), null);
            other = pointOf(before);
            changed = 0;
            for (int i = 0; i < 8; i++) changed += Integer.bitCount(digest[i] ^ before[i]);
        }
        return new ShaResult(params.message(), input.length, rounds, pointOf(digest), other, changed);
    }

    private static byte[] bytesOf(String text) {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        if (bytes.length > MAX_BYTES) throw new InvalidParameterException("입력은 UTF-8 로 55바이트까지입니다.");
        return bytes;
    }

    /** 해시의 워드 8개. rounds 가 있으면 처음 상태와 라운드마다의 상태 65개를 담는다. */
    static int[] hash(byte[] input, List<ShaPoint> rounds) {
        byte[] block = new byte[64];
        System.arraycopy(input, 0, block, 0, input.length);
        block[input.length] = (byte) 0x80;
        long bits = input.length * 8L;
        for (int i = 0; i < 8; i++) block[63 - i] = (byte) (bits >>> (8 * i));

        int[] w = new int[64];
        for (int i = 0; i < 16; i++) {
            w[i] = (block[i * 4] & 0xff) << 24 | (block[i * 4 + 1] & 0xff) << 16
                    | (block[i * 4 + 2] & 0xff) << 8 | (block[i * 4 + 3] & 0xff);
        }
        for (int i = 16; i < 64; i++) {
            int s0 = Integer.rotateRight(w[i - 15], 7) ^ Integer.rotateRight(w[i - 15], 18) ^ (w[i - 15] >>> 3);
            int s1 = Integer.rotateRight(w[i - 2], 17) ^ Integer.rotateRight(w[i - 2], 19) ^ (w[i - 2] >>> 10);
            w[i] = w[i - 16] + s0 + w[i - 7] + s1;
        }

        int[] s = INIT.clone(); // a b c d e f g h
        if (rounds != null) rounds.add(pointOf(s));
        for (int i = 0; i < 64; i++) {
            int big1 = Integer.rotateRight(s[4], 6) ^ Integer.rotateRight(s[4], 11) ^ Integer.rotateRight(s[4], 25);
            int choose = (s[4] & s[5]) ^ (~s[4] & s[6]);
            int t1 = s[7] + big1 + choose + K[i] + w[i];
            int big0 = Integer.rotateRight(s[0], 2) ^ Integer.rotateRight(s[0], 13) ^ Integer.rotateRight(s[0], 22);
            int majority = (s[0] & s[1]) ^ (s[0] & s[2]) ^ (s[1] & s[2]);
            int t2 = big0 + majority;
            s = new int[]{t1 + t2, s[0], s[1], s[2], s[3] + t1, s[4], s[5], s[6]};
            if (rounds != null) rounds.add(pointOf(s));
        }
        int[] out = new int[8];
        for (int i = 0; i < 8; i++) out[i] = INIT[i] + s[i];
        return out;
    }

    /** 워드 8개를 64자 hex 와 좌표로. 좌표는 각 절반의 앞 53비트로 정한다(double 이 담는 만큼). */
    static ShaPoint pointOf(int[] words) {
        StringBuilder hex = new StringBuilder(64);
        for (int v : words) hex.append(String.format("%08x", v));
        return new ShaPoint(hex.toString(), fraction(words[0], words[1]), fraction(words[4], words[5]));
    }

    private static double fraction(int high, int low) {
        long top = ((long) high << 32 | (low & 0xffffffffL)) >>> 11;
        return top / (double) (1L << 53);
    }
}
