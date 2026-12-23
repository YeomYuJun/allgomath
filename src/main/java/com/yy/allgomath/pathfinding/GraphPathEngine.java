package com.yy.allgomath.pathfinding;

import com.yy.allgomath.pathfinding.dto.BellmanFordRun;
import com.yy.allgomath.pathfinding.dto.FloydWarshallRun;
import com.yy.allgomath.pathfinding.dto.GraphEdge;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 음수 가중치가 있을 수 있는 방향 그래프의 최단 거리. 입력은 검증된 것으로 본다.
 * 닿지 못한 거리는 null 이다. 음수가 정상 값이라 -1 같은 표시값을 쓰지 않는다.
 */
@Component
public class GraphPathEngine {

    /**
     * 라운드마다 간선을 주어진 순서대로 완화한다. 고친 거리는 같은 라운드의 뒤 간선이 바로 쓴다.
     * 고친 것이 없는 라운드가 나오면 거기서 끝낸다. V-1 라운드가 모두 거리를 고쳤으면
     * 확인 라운드를 한 번 더 돌려 아직 줄어드는 간선을 표시한다. 그런 간선이 있으면 음수 사이클이 있다.
     */
    public BellmanFordRun bellmanFord(int n, List<GraphEdge> edges, int source) {
        Integer[] dist = new Integer[n];
        int[] parent = new int[n];
        Arrays.fill(parent, -1);
        dist[source] = 0;

        List<BellmanFordRun.Round> rounds = new ArrayList<>();
        int relaxations = 0, updates = 0;
        boolean settled = false;
        for (int round = 1; round <= n - 1 && !settled; round++) {
            List<BellmanFordRun.Relaxation> steps = new ArrayList<>();
            int changed = 0;
            for (int e = 0; e < edges.size(); e++) {
                GraphEdge edge = edges.get(e);
                Integer candidate = dist[edge.u()] == null ? null : dist[edge.u()] + edge.w();
                boolean better = candidate != null && (dist[edge.v()] == null || candidate < dist[edge.v()]);
                if (better) {
                    dist[edge.v()] = candidate;
                    parent[edge.v()] = edge.u();
                    changed++;
                }
                steps.add(new BellmanFordRun.Relaxation(e, candidate, better));
            }
            rounds.add(new BellmanFordRun.Round(round, false, steps, changed));
            relaxations += edges.size();
            updates += changed;
            settled = changed == 0;
        }

        int[] cycle = new int[0];
        boolean negativeCycle = false;
        if (!settled) {
            List<BellmanFordRun.Relaxation> steps = new ArrayList<>();
            int still = 0;
            for (int e = 0; e < edges.size(); e++) {
                GraphEdge edge = edges.get(e);
                Integer candidate = dist[edge.u()] == null ? null : dist[edge.u()] + edge.w();
                boolean better = candidate != null && (dist[edge.v()] == null || candidate < dist[edge.v()]);
                if (better && still++ == 0) cycle = cycleThrough(parent, edge.u(), edge.v());
                steps.add(new BellmanFordRun.Relaxation(e, candidate, better));
            }
            rounds.add(new BellmanFordRun.Round(n, true, steps, still));
            negativeCycle = still > 0;
        }
        return new BellmanFordRun(rounds, dist, parent, negativeCycle, cycle, relaxations, updates);
    }

    /**
     * 확인 라운드에서 u -> v 가 아직 줄어들 때의 음수 사이클. v 의 부모를 u 로 놓고 부모를 n 번 거슬러 오르면
     * 사이클 안의 노드에 닿는다. 거기서 한 바퀴 돈 것을 뒤집어 간선 방향 순서로 돌려준다.
     */
    private int[] cycleThrough(int[] parent, int u, int v) {
        int n = parent.length;
        int[] p = parent.clone();
        p[v] = u;
        int x = v;
        for (int i = 0; i < n; i++) {
            x = p[x];
            if (x < 0) return new int[0];
        }
        List<Integer> back = new ArrayList<>();
        int cur = x;
        do {
            back.add(cur);
            cur = p[cur];
            if (cur < 0 || back.size() > n) return new int[0];
        } while (cur != x);
        int[] forward = new int[back.size()];
        for (int i = 0; i < forward.length; i++) forward[i] = back.get(forward.length - 1 - i);
        return forward;
    }

    /** k 를 0 부터 차례로 경유 노드로 넣으며 모든 쌍 (i, j) 를 행, 열 순서로 살펴본다. */
    public FloydWarshallRun floydWarshall(int n, List<GraphEdge> edges) {
        Integer[][] d = new Integer[n][n];
        for (int i = 0; i < n; i++) d[i][i] = 0;
        for (GraphEdge edge : edges) d[edge.u()][edge.v()] = edge.w();
        Integer[][] start = copy(d);

        List<FloydWarshallRun.Round> rounds = new ArrayList<>();
        int updates = 0;
        for (int k = 0; k < n; k++) {
            List<FloydWarshallRun.Update> changed = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    if (d[i][k] == null || d[k][j] == null) continue;
                    int via = d[i][k] + d[k][j];
                    if (d[i][j] != null && via >= d[i][j]) continue;
                    d[i][j] = via;
                    changed.add(new FloydWarshallRun.Update(i, j, via));
                }
            }
            rounds.add(new FloydWarshallRun.Round(k, changed));
            updates += changed.size();
        }

        boolean negativeCycle = false;
        for (int i = 0; i < n; i++) negativeCycle |= d[i][i] < 0;
        return new FloydWarshallRun(start, rounds, copy(d), negativeCycle, updates);
    }

    /**
     * 확정하지 않은 노드 중 거리가 가장 작은 것(같으면 번호가 작은 것)을 확정하고, 확정한 노드는 다시 고치지 않는다.
     * 음수 간선이 있으면 답이 틀릴 수 있다. 그 틀린 답을 비교용으로 돌려준다.
     */
    public Integer[] dijkstra(int n, List<GraphEdge> edges, int source) {
        Integer[] dist = new Integer[n];
        boolean[] done = new boolean[n];
        dist[source] = 0;
        for (int count = 0; count < n; count++) {
            int u = -1;
            for (int i = 0; i < n; i++) {
                if (!done[i] && dist[i] != null && (u < 0 || dist[i] < dist[u])) u = i;
            }
            if (u < 0) break;
            done[u] = true;
            for (GraphEdge edge : edges) {
                if (edge.u() != u || done[edge.v()]) continue;
                int candidate = dist[u] + edge.w();
                if (dist[edge.v()] == null || candidate < dist[edge.v()]) dist[edge.v()] = candidate;
            }
        }
        return dist;
    }

    private static Integer[][] copy(Integer[][] m) {
        Integer[][] out = new Integer[m.length][];
        for (int i = 0; i < m.length; i++) out[i] = m[i].clone();
        return out;
    }
}
