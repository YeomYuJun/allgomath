package com.yy.allgomath.crypto.dto;

import java.util.List;

/**
 * rounds 는 65개다. 0번은 처음 상태(a~h), i번은 i번째 라운드가 끝난 상태다. digest 는 해시.
 * other 는 compare 의 해시이고 changedBits 는 두 해시에서 다른 비트의 수다. compare 가 없으면 null 과 -1.
 */
public record ShaResult(String message, int bytes, List<ShaPoint> rounds, ShaPoint digest, ShaPoint other,
                        int changedBits) {
}
