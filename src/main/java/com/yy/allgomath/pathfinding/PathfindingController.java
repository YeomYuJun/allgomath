package com.yy.allgomath.pathfinding;

import com.yy.allgomath.pathfinding.dto.GridPathParams;
import com.yy.allgomath.pathfinding.dto.GridPathRequest;
import com.yy.allgomath.pathfinding.dto.GridPathResult;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 격자 최단 경로 API. HTTP 변환/검증만, 연산은 {@link PathfindingService}. */
@RestController
@RequestMapping("/api/algorithms/pathfinding")
@RequiredArgsConstructor
public class PathfindingController {

    private final PathfindingService pathfindingService;

    @PostMapping("/grid")
    public ResponseEntity<GridPathResult> grid(@Valid @RequestBody GridPathRequest req) {
        return ResponseEntity.ok(pathfindingService.compute(
                new GridPathParams(req.rows(), req.cols(), req.costs(), req.start(), req.goal())));
    }
}
