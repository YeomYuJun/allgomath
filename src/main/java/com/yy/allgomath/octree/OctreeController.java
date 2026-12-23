package com.yy.allgomath.octree;

import com.yy.allgomath.octree.dto.OctreeBuildRequest;
import com.yy.allgomath.octree.dto.OctreeBuildResult;
import com.yy.allgomath.octree.dto.OctreeNearestParams;
import com.yy.allgomath.octree.dto.OctreeNearestRequest;
import com.yy.allgomath.octree.dto.OctreeNearestResult;
import com.yy.allgomath.octree.dto.OctreeParams;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 옥트리 최근접 탐색 API. HTTP 변환/검증만, 연산은 두 서비스가 한다. */
@RestController
@RequestMapping("/api/algorithms/octree")
@RequiredArgsConstructor
public class OctreeController {

    private final OctreeBuildService buildService;
    private final OctreeNearestService nearestService;

    @PostMapping("/build")
    public ResponseEntity<OctreeBuildResult> build(@Valid @RequestBody OctreeBuildRequest req) {
        return ResponseEntity.ok(buildService.compute(
                new OctreeParams(req.distribution(), req.count(), req.capacity(), req.dims(), req.seed())));
    }

    @PostMapping("/nearest")
    public ResponseEntity<OctreeNearestResult> nearest(@Valid @RequestBody OctreeNearestRequest req) {
        return ResponseEntity.ok(nearestService.compute(new OctreeNearestParams(
                new OctreeParams(req.distribution(), req.count(), req.capacity(), req.dims(), req.seed()),
                req.query())));
    }
}
