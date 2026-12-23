package com.yy.allgomath.pathfinding;

import com.yy.allgomath.common.exception.InvalidParameterException;
import com.yy.allgomath.pathfinding.dto.GridPathParams;
import com.yy.allgomath.pathfinding.dto.GridPathResult;
import com.yy.allgomath.pathfinding.graph.GridGraph;
import com.yy.allgomath.pathfinding.graph.Heuristic;
import com.yy.allgomath.simulation.Computer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 비용이 있는 격자에서 Dijkstra 와 A* 를 한 번씩 돌려 두 기록을 함께 돌려준다. */
@Service
@RequiredArgsConstructor
public class PathfindingService implements Computer<GridPathParams, GridPathResult> {

    private final ShortestPathEngine engine;

    @Override
    public GridPathResult compute(GridPathParams params) {
        validate(params);
        GridGraph graph = new GridGraph(params.rows(), params.cols(), params.costs());
        int start = params.start(), goal = params.goal();
        return new GridPathResult(
                engine.run(graph, start, goal, Heuristic.ZERO),
                engine.run(graph, start, goal, graph.manhattanTo(goal)));
    }

    private void validate(GridPathParams p) {
        int rows = p.rows(), cols = p.cols();
        if (rows < 4 || rows > 40) throw new InvalidParameterException("rows는 4~40 사이여야 합니다.");
        if (cols < 4 || cols > 60) throw new InvalidParameterException("cols는 4~60 사이여야 합니다.");
        int n = rows * cols;
        if (n > 2400) throw new InvalidParameterException("그리드 크기는 2400 셀 이하여야 합니다.");
        int[] costs = p.costs();
        if (costs == null || costs.length != n) {
            throw new InvalidParameterException("costs 길이는 rows*cols와 같아야 합니다.");
        }
        for (int c : costs) {
            if (c < 0 || c > 9) throw new InvalidParameterException("costs의 값은 0~9 사이여야 합니다.");
        }
        int start = p.start(), goal = p.goal();
        if (start < 0 || start >= n || goal < 0 || goal >= n) {
            throw new InvalidParameterException("start/goal은 그리드 범위 안이어야 합니다.");
        }
        if (costs[start] == 0 || costs[goal] == 0) {
            throw new InvalidParameterException("start/goal은 벽일 수 없습니다.");
        }
    }
}
