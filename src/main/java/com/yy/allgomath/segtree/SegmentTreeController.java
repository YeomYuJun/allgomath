package com.yy.allgomath.segtree;

import com.yy.allgomath.segtree.dto.SegmentTreeParams;
import com.yy.allgomath.segtree.dto.SegmentTreeRequest;
import com.yy.allgomath.segtree.dto.SegmentTreeResult;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 세그먼트 트리 API. HTTP 변환/검증만, 연산은 {@link SegmentTreeService}. */
@RestController
@RequestMapping("/api/algorithms/segment-tree")
@RequiredArgsConstructor
public class SegmentTreeController {

    private final SegmentTreeService segmentTreeService;

    @PostMapping("/run")
    public ResponseEntity<SegmentTreeResult> run(@Valid @RequestBody SegmentTreeRequest req) {
        return ResponseEntity.ok(segmentTreeService.compute(new SegmentTreeParams(
                req.values(), req.op(), req.action(), req.left(), req.right(), req.index(), req.value())));
    }
}
