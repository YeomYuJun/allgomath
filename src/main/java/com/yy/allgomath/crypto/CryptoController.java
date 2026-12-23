package com.yy.allgomath.crypto;

import com.yy.allgomath.crypto.dto.CurveParams;
import com.yy.allgomath.crypto.dto.CurveRequest;
import com.yy.allgomath.crypto.dto.CurveResult;
import com.yy.allgomath.crypto.dto.RsaParams;
import com.yy.allgomath.crypto.dto.RsaRequest;
import com.yy.allgomath.crypto.dto.RsaResult;
import com.yy.allgomath.crypto.dto.ShaParams;
import com.yy.allgomath.crypto.dto.ShaRequest;
import com.yy.allgomath.crypto.dto.ShaResult;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 암호 계산의 단계 기록 API. HTTP 변환/검증만, 연산은 세 서비스가 한다. */
@RestController
@RequestMapping("/api/algorithms/crypto")
@RequiredArgsConstructor
public class CryptoController {

    private final CurveService curveService;
    private final RsaService rsaService;
    private final ShaService shaService;

    @PostMapping("/curve")
    public ResponseEntity<CurveResult> curve(@Valid @RequestBody CurveRequest req) {
        return ResponseEntity.ok(curveService.compute(
                new CurveParams(req.field(), req.a(), req.b(), req.p(), req.k(), req.x(), req.y())));
    }

    @PostMapping("/rsa")
    public ResponseEntity<RsaResult> rsa(@Valid @RequestBody RsaRequest req) {
        return ResponseEntity.ok(rsaService.compute(new RsaParams(req.p(), req.q(), req.e(), req.m())));
    }

    @PostMapping("/sha")
    public ResponseEntity<ShaResult> sha(@Valid @RequestBody ShaRequest req) {
        return ResponseEntity.ok(shaService.compute(new ShaParams(req.message(), req.compare())));
    }
}
