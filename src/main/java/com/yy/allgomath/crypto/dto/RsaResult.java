package com.yy.allgomath.crypto.dto;

import java.util.List;

/**
 * c = m^e mod n. encrypt 는 m 에서 c 까지, decrypt 는 c 에서 m 까지의 반복 제곱 단계다.
 * table[i] 는 i^e mod n 이고 길이는 n 이다.
 */
public record RsaResult(int n, int phi, int e, int d, int m, int c, List<RsaStep> encrypt, List<RsaStep> decrypt,
                        int[] table) {
}
