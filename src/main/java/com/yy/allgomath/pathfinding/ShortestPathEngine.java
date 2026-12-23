package com.yy.allgomath.pathfinding;

import com.yy.allgomath.pathfinding.dto.PathRun;
import com.yy.allgomath.pathfinding.graph.Heuristic;
import com.yy.allgomath.pathfinding.graph.WeightedGraph;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.PriorityQueue;

/**
 * 우선순위 큐 최단 경로 탐색. 추정이 0 이면 Dijkstra, 아니면 A* 다. 그래프의 모양(격자인지)을 모른다.
 *
 * <p>큐는 (f, h, seq) 가 작은 것부터 꺼낸다. f = g + h, seq 는 큐에 넣은 순번이다.
 * f 가 같으면 목표에 가까운 쪽, 그것도 같으면 먼저 넣은 쪽이 나와서 같은 입력의 기록이 늘 같다.
 * 새 비용이 기존 값보다 엄밀히 작을 때만 고치므로 비용이 같은 길에서는 먼저 찾은 부모가 남는다.
 */
@Component
public class ShortestPathEngine {

    private static final long UNSEEN = Long.MAX_VALUE;

    public PathRun run(WeightedGraph graph, int source, int target, Heuristic h) {
        int n = graph.size();
        long[] g = new long[n];
        int[] parent = new int[n];
        boolean[] settled = new boolean[n];
        int[] cost = new int[n];
        Arrays.fill(g, UNSEEN);
        Arrays.fill(parent, -1);
        Arrays.fill(cost, -1);

        // 원소: {f, h, seq, 정점}
        PriorityQueue<long[]> open = new PriorityQueue<>((a, b) -> {
            if (a[0] != b[0]) return Long.compare(a[0], b[0]);
            if (a[1] != b[1]) return Long.compare(a[1], b[1]);
            return Long.compare(a[2], b[2]);
        });
        long[] seq = {0};
        int[] order = new int[n];
        int orderLen = 0;
        boolean found = false;

        g[source] = 0;
        long h0 = h.estimate(source);
        open.add(new long[]{h0, h0, seq[0]++, source});

        while (!open.isEmpty()) {
            int u = (int) open.poll()[3];
            if (settled[u]) continue;
            settled[u] = true;
            order[orderLen++] = u;
            cost[u] = (int) g[u];
            if (u == target) {
                found = true;
                break;
            }
            long gu = g[u];
            graph.forEachEdge(u, (to, weight) -> {
                long ng = gu + weight;
                if (settled[to] || ng >= g[to]) return;
                g[to] = ng;
                parent[to] = u;
                long ht = h.estimate(to);
                open.add(new long[]{ng + ht, ht, seq[0]++, to});
            });
        }

        int[] path = new int[0];
        if (found) {
            int len = 0;
            for (int c = target; c != -1; c = parent[c]) len++;
            path = new int[len];
            for (int c = target, i = len - 1; c != -1; c = parent[c]) path[i--] = c;
        }
        return new PathRun(Arrays.copyOf(order, orderLen), cost, path, found ? cost[target] : -1, found);
    }
}
