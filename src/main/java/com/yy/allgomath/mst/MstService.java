package com.yy.allgomath.mst;

import com.yy.allgomath.common.exception.InvalidParameterException;
import com.yy.allgomath.mst.dto.KruskalRun;
import com.yy.allgomath.mst.dto.KruskalStep;
import com.yy.allgomath.mst.dto.MstEdge;
import com.yy.allgomath.mst.dto.MstParams;
import com.yy.allgomath.mst.dto.MstResult;
import com.yy.allgomath.mst.dto.PrimRun;
import com.yy.allgomath.mst.dto.PrimStep;
import com.yy.allgomath.simulation.Computer;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

/** 가중치 그래프에서 Kruskal 과 Prim 을 한 번씩 돌려 두 기록을 함께 돌려준다. 이어지지 않은 그래프는 숲을 돌려준다. */
@Service
public class MstService implements Computer<MstParams, MstResult> {

    private static final int MAX_NODES = 12;
    private static final int MAX_EDGES = 30;
    private static final int MAX_WEIGHT = 99;

    @Override
    public MstResult compute(MstParams params) {
        validate(params);
        KruskalRun kruskal = kruskal(params);
        return new MstResult(kruskal, prim(params), params.nodeCount() - kruskal.accepted());
    }

    /** 가벼운 순(같으면 번호가 작은 순)의 간선 번호 */
    private static List<Integer> byWeight(List<MstEdge> edges, IntStream indexes) {
        return indexes.boxed()
                .sorted(Comparator.<Integer>comparingInt(i -> edges.get(i).w()).thenComparingInt(i -> i))
                .toList();
    }

    private KruskalRun kruskal(MstParams p) {
        int n = p.nodeCount();
        List<MstEdge> edges = p.edges();
        int[] parent = IntStream.range(0, n).toArray();
        int[] size = new int[n];
        java.util.Arrays.fill(size, 1);
        List<KruskalStep> steps = new ArrayList<>();
        int total = 0, accepted = 0;

        for (int i : byWeight(edges, IntStream.range(0, edges.size()))) {
            if (accepted == n - 1) break;
            MstEdge e = edges.get(i);
            // 두 경로를 같은 parent 배열에서 먼저 읽고, 압축은 그 뒤에 한다
            int[] pathU = pathToRoot(parent, e.u()), pathV = pathToRoot(parent, e.v());
            int a = pathU[pathU.length - 1], b = pathV[pathV.length - 1];
            if (p.compress()) {
                for (int x : pathU) parent[x] = a;
                for (int x : pathV) parent[x] = b;
            }
            boolean join = a != b;
            if (join) {
                // 작은 쪽을 큰 쪽 아래에 붙인다. 크기가 같으면 번호가 큰 대표를 작은 대표 아래에 붙인다
                boolean under = size[a] < size[b] || (size[a] == size[b] && a > b);
                int child = under ? a : b, root = under ? b : a;
                parent[child] = root;
                size[root] += size[child];
                total += e.w();
                accepted++;
            }
            steps.add(new KruskalStep(i, join, pathU, pathV, parent.clone()));
        }
        return new KruskalRun(steps, total, accepted);
    }

    private static int[] pathToRoot(int[] parent, int x) {
        List<Integer> path = new ArrayList<>();
        path.add(x);
        while (parent[x] != x) {
            x = parent[x];
            path.add(x);
        }
        return path.stream().mapToInt(Integer::intValue).toArray();
    }

    private PrimRun prim(MstParams p) {
        int n = p.nodeCount();
        List<MstEdge> edges = p.edges();
        boolean[] in = new boolean[n];
        List<PrimStep> steps = new ArrayList<>();
        int total = 0, accepted = 0, next = p.start();

        while (next >= 0) {
            in[next] = true;
            steps.add(new PrimStep(-1, next, new int[0]));
            while (true) {
                List<Integer> crossing = byWeight(edges, IntStream.range(0, edges.size())
                        .filter(i -> in[edges.get(i).u()] != in[edges.get(i).v()]));
                if (crossing.isEmpty()) break;
                MstEdge e = edges.get(crossing.get(0));
                int node = in[e.u()] ? e.v() : e.u();
                in[node] = true;
                total += e.w();
                accepted++;
                steps.add(new PrimStep(crossing.get(0), node, crossing.stream().mapToInt(Integer::intValue).toArray()));
            }
            // 나가는 간선이 없으면 아직 들어오지 않은 가장 작은 번호의 노드에서 새 덩어리를 시작한다
            next = IntStream.range(0, n).filter(i -> !in[i]).findFirst().orElse(-1);
        }
        return new PrimRun(steps, total, accepted);
    }

    private void validate(MstParams p) {
        int n = p.nodeCount();
        if (n < 1 || n > MAX_NODES) throw new InvalidParameterException("nodeCount는 1~" + MAX_NODES + " 사이여야 합니다.");
        List<MstEdge> edges = p.edges();
        if (edges == null || edges.size() > MAX_EDGES) {
            throw new InvalidParameterException("edges는 " + MAX_EDGES + "개 이하여야 합니다.");
        }
        if (p.start() < 0 || p.start() >= n) throw new InvalidParameterException("start는 노드 범위 안이어야 합니다.");
        Set<Integer> seen = new HashSet<>();
        for (MstEdge e : edges) {
            if (e == null) throw new InvalidParameterException("edges에 빈 값이 있습니다.");
            if (e.u() < 0 || e.u() >= n || e.v() < 0 || e.v() >= n) {
                throw new InvalidParameterException("간선의 끝점은 노드 범위 안이어야 합니다.");
            }
            if (e.u() == e.v()) throw new InvalidParameterException("간선의 두 끝점은 달라야 합니다.");
            if (e.w() < 1 || e.w() > MAX_WEIGHT) {
                throw new InvalidParameterException("가중치는 1~" + MAX_WEIGHT + " 사이여야 합니다.");
            }
            if (!seen.add(Math.min(e.u(), e.v()) * MAX_NODES + Math.max(e.u(), e.v()))) {
                throw new InvalidParameterException("같은 두 노드를 잇는 간선이 둘 이상입니다.");
            }
        }
    }
}
