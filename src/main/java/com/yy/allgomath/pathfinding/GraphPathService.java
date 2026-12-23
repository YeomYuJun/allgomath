package com.yy.allgomath.pathfinding;

import com.yy.allgomath.common.exception.InvalidParameterException;
import com.yy.allgomath.pathfinding.dto.GraphEdge;
import com.yy.allgomath.pathfinding.dto.GraphPathParams;
import com.yy.allgomath.pathfinding.dto.GraphPathResult;
import com.yy.allgomath.simulation.Computer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** 방향 그래프에 Bellman-Ford 와 Floyd-Warshall 을 한 번씩 돌려 두 기록을 함께 돌려준다. */
@Service
@RequiredArgsConstructor
public class GraphPathService implements Computer<GraphPathParams, GraphPathResult> {

    private final GraphPathEngine engine;

    @Override
    public GraphPathResult compute(GraphPathParams params) {
        validate(params);
        int n = params.nodes(), source = params.source();
        List<GraphEdge> edges = params.edges();
        return new GraphPathResult(
                engine.bellmanFord(n, edges, source),
                engine.floydWarshall(n, edges),
                engine.dijkstra(n, edges, source));
    }

    private void validate(GraphPathParams p) {
        int n = p.nodes();
        if (n < 2 || n > 8) throw new InvalidParameterException("nodes는 2~8 사이여야 합니다.");
        List<GraphEdge> edges = p.edges();
        if (edges == null) throw new InvalidParameterException("edges가 필요합니다.");
        if (edges.size() > n * (n - 1)) {
            throw new InvalidParameterException("edges는 nodes*(nodes-1)개 이하여야 합니다.");
        }
        Set<Integer> seen = new HashSet<>();
        for (GraphEdge e : edges) {
            if (e == null) throw new InvalidParameterException("edges에 빈 항목이 있습니다.");
            if (e.u() < 0 || e.u() >= n || e.v() < 0 || e.v() >= n) {
                throw new InvalidParameterException("간선의 노드는 0~nodes-1 사이여야 합니다.");
            }
            if (e.u() == e.v()) throw new InvalidParameterException("자기 자신으로 가는 간선은 받지 않습니다.");
            if (e.w() < -9 || e.w() > 9) throw new InvalidParameterException("가중치는 -9~9 사이여야 합니다.");
            if (!seen.add(e.u() * n + e.v())) {
                throw new InvalidParameterException("같은 방향의 간선이 두 번 있습니다.");
            }
        }
        if (p.source() < 0 || p.source() >= n) {
            throw new InvalidParameterException("source는 0~nodes-1 사이여야 합니다.");
        }
    }
}
