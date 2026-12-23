package com.yy.allgomath.mst;

import com.yy.allgomath.mst.dto.MstParams;
import com.yy.allgomath.mst.dto.MstRequest;
import com.yy.allgomath.mst.dto.MstResult;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 최소 신장 트리 API. HTTP 변환/검증만, 연산은 {@link MstService}. */
@RestController
@RequestMapping("/api/algorithms/mst")
@RequiredArgsConstructor
public class MstController {

    private final MstService mstService;

    @PostMapping("/run")
    public ResponseEntity<MstResult> run(@Valid @RequestBody MstRequest req) {
        return ResponseEntity.ok(mstService.compute(
                new MstParams(req.nodeCount(), req.edges(), req.start(), req.compress())));
    }
}
