package com.yy.allgomath.pathfinding;

import com.yy.allgomath.pathfinding.dto.GraphPathParams;
import com.yy.allgomath.pathfinding.dto.GraphPathRequest;
import com.yy.allgomath.pathfinding.dto.GraphPathResult;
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

/** 최단 경로 API(격자, 방향 그래프). HTTP 변환/검증만, 연산은 {@link PathfindingService} 와 {@link GraphPathService}. */
@RestController
@RequestMapping("/api/algorithms/pathfinding")
@RequiredArgsConstructor
public class PathfindingController {

    private final PathfindingService pathfindingService;
    private final GraphPathService graphPathService;

    @PostMapping("/grid")
    public ResponseEntity<GridPathResult> grid(@Valid @RequestBody GridPathRequest req) {
        return ResponseEntity.ok(pathfindingService.compute(
                new GridPathParams(req.rows(), req.cols(), req.costs(), req.start(), req.goal())));
    }

    @PostMapping("/graph")
    public ResponseEntity<GraphPathResult> graph(@Valid @RequestBody GraphPathRequest req) {
        return ResponseEntity.ok(graphPathService.compute(
                new GraphPathParams(req.nodes(), req.edges(), req.source())));
    }
}
