package com.yy.allgomath.segtree;

import com.yy.allgomath.common.exception.InvalidParameterException;
import com.yy.allgomath.segtree.dto.SegNode;
import com.yy.allgomath.segtree.dto.SegStep;
import com.yy.allgomath.segtree.dto.SegmentTreeParams;
import com.yy.allgomath.segtree.dto.SegmentTreeResult;
import com.yy.allgomath.simulation.Computer;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** 배열로 세그먼트 트리를 만들고 연산 하나(만들기, 구간 질의, 한 칸 갱신)의 단계 기록을 돌려준다. */
@Service
public class SegmentTreeService implements Computer<SegmentTreeParams, SegmentTreeResult> {

    private static final Set<String> OPS = Set.of("sum", "min", "max");
    private static final Set<String> ACTIONS = Set.of("build", "query", "update");
    private static final int MAX_LEN = 32;
    private static final int MAX_ABS = 9999;

    @Override
    public SegmentTreeResult compute(SegmentTreeParams params) {
        validate(params);
        Run run = new Run(params.values(), params.op());
        boolean building = params.action().equals("build");
        run.build(1, 0, run.n - 1, building);
        List<SegNode> nodes = run.nodes();
        if (building) return new SegmentTreeResult(nodes, run.steps, run.tree[1]);
        if (params.action().equals("query")) {
            run.query(1, 0, run.n - 1, params.left(), params.right());
            return new SegmentTreeResult(nodes, run.steps, run.acc);
        }
        run.update(1, 0, run.n - 1, params.index(), params.value());
        return new SegmentTreeResult(nodes, run.steps, run.tree[1]);
    }

    private void validate(SegmentTreeParams p) {
        if (p.op() == null || !OPS.contains(p.op())) {
            throw new InvalidParameterException("op는 sum/min/max 중 하나여야 합니다.");
        }
        if (p.action() == null || !ACTIONS.contains(p.action())) {
            throw new InvalidParameterException("action은 build/query/update 중 하나여야 합니다.");
        }
        int[] v = p.values();
        if (v == null || v.length < 2 || v.length > MAX_LEN) {
            throw new InvalidParameterException("values 길이는 2~" + MAX_LEN + "이어야 합니다.");
        }
        for (int x : v) {
            if (Math.abs(x) > MAX_ABS) throw new InvalidParameterException("값의 절대값은 " + MAX_ABS + " 이하여야 합니다.");
        }
        if (p.action().equals("query")) {
            if (p.left() == null || p.right() == null || p.left() < 0 || p.right() >= v.length || p.left() > p.right()) {
                throw new InvalidParameterException("left/right는 0 <= left <= right < values 길이여야 합니다.");
            }
        } else if (p.action().equals("update")) {
            if (p.index() == null || p.index() < 0 || p.index() >= v.length) {
                throw new InvalidParameterException("index는 배열 범위 안이어야 합니다.");
            }
            if (p.value() == null || Math.abs(p.value()) > MAX_ABS) {
                throw new InvalidParameterException("value의 절대값은 " + MAX_ABS + " 이하여야 합니다.");
            }
        }
    }

    /** 요청 한 번의 트리와 단계 기록. */
    private static final class Run {
        final int[] values;
        final String op;
        final int n;
        final int[] tree, lo, hi;
        final List<SegStep> steps = new ArrayList<>();
        int acc;
        boolean any; // acc 에 값이 하나라도 모였는가

        Run(int[] values, String op) {
            this.values = values;
            this.op = op;
            this.n = values.length;
            this.tree = new int[4 * n];
            this.lo = new int[4 * n];
            this.hi = new int[4 * n];
            java.util.Arrays.fill(lo, -1);
        }

        int combine(int a, int b) {
            return switch (op) {
                case "min" -> Math.min(a, b);
                case "max" -> Math.max(a, b);
                default -> a + b;
            };
        }

        void build(int node, int l, int r, boolean record) {
            lo[node] = l;
            hi[node] = r;
            if (l == r) {
                tree[node] = values[l];
            } else {
                int mid = (l + r) >>> 1;
                build(node * 2, l, mid, record);
                build(node * 2 + 1, mid + 1, r, record);
                tree[node] = combine(tree[node * 2], tree[node * 2 + 1]);
            }
            if (record) steps.add(new SegStep("build", node, tree[node]));
        }

        List<SegNode> nodes() {
            List<SegNode> out = new ArrayList<>();
            for (int id = 1; id < lo.length; id++) {
                if (lo[id] >= 0) out.add(new SegNode(id, lo[id], hi[id], tree[id]));
            }
            return out;
        }

        void query(int node, int l, int r, int from, int to) {
            if (to < l || r < from) {
                steps.add(new SegStep("outside", node, tree[node]));
                return;
            }
            if (from <= l && r <= to) {
                acc = any ? combine(acc, tree[node]) : tree[node];
                any = true;
                steps.add(new SegStep("inside", node, acc));
                return;
            }
            steps.add(new SegStep("partial", node, tree[node]));
            int mid = (l + r) >>> 1;
            query(node * 2, l, mid, from, to);
            query(node * 2 + 1, mid + 1, r, from, to);
        }

        void update(int node, int l, int r, int index, int value) {
            if (l == r) {
                tree[node] = value;
                steps.add(new SegStep("set", node, value));
                return;
            }
            steps.add(new SegStep("descend", node, tree[node]));
            int mid = (l + r) >>> 1;
            if (index <= mid) update(node * 2, l, mid, index, value);
            else update(node * 2 + 1, mid + 1, r, index, value);
            tree[node] = combine(tree[node * 2], tree[node * 2 + 1]);
            steps.add(new SegStep("pull", node, tree[node]));
        }
    }
}
