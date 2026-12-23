package com.yy.allgomath.backtracking;

import com.yy.allgomath.backtracking.dto.QueensParams;
import com.yy.allgomath.backtracking.dto.QueensRequest;
import com.yy.allgomath.backtracking.dto.QueensResult;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 백트래킹 API. HTTP 변환/검증만, 연산은 {@link QueensService}. */
@RestController
@RequestMapping("/api/algorithms/backtracking")
@RequiredArgsConstructor
public class BacktrackingController {

    private final QueensService queensService;

    @PostMapping("/queens")
    public ResponseEntity<QueensResult> queens(@Valid @RequestBody QueensRequest req) {
        return ResponseEntity.ok(queensService.compute(new QueensParams(req.n(), req.queens())));
    }
}
