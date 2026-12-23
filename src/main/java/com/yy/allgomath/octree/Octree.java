package com.yy.allgomath.octree;

import com.yy.allgomath.common.exception.ComputationException;
import com.yy.allgomath.octree.dto.OctreeNearestResult;
import com.yy.allgomath.octree.dto.SearchStep;
import com.yy.allgomath.octree.dto.TreeNodes;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 0~1 상자를 2^dims 개로 거듭 쪼갠 트리(dims 2 는 쿼드트리, 3 은 옥트리).
 *
 * <p>점을 받은 순서대로 넣는다. 점을 넣은 잎의 점 수가 capacity 를 넘고 깊이가 {@link #MAX_DEPTH} 미만이면
 * 자식을 만들어 점을 넣은 순서대로 나눠 담고, 넘는 자식은 이어서 쪼갠다. 축마다 좌표가 상자의 가운데 이상이면 위쪽 자식이다.
 * 깊이 {@link #MAX_DEPTH} 의 잎은 더 쪼개지 않으므로 같은 좌표의 점이 아무리 많아도 분할이 끝난다.
 */
public final class Octree {

    public static final int MAX_DEPTH = 6;
    public static final int MAX_NODES = 24_000;

    private static final class Node {
        int parent, octant, born, depth;
        int firstChild = -1;
        double[] min;
        double size;
        int[] pts = new int[4];
        int count;

        void add(int p) {
            if (count == pts.length) pts = Arrays.copyOf(pts, count * 2);
            pts[count++] = p;
        }
    }

    private final double[][] points;
    private final int capacity;
    private final int dims;
    private final int fan;
    private final List<Node> nodes = new ArrayList<>();

    private Octree(double[][] points, int capacity, int dims) {
        this.points = points;
        this.capacity = capacity;
        this.dims = dims;
        this.fan = 1 << dims;
    }

    public static Octree build(double[][] points, int capacity, int dims) {
        Octree t = new Octree(points, capacity, dims);
        Node root = new Node();
        root.parent = -1;
        root.min = new double[dims];
        root.size = 1.0;
        t.nodes.add(root);
        for (int i = 0; i < points.length; i++) {
            int n = 0;
            while (t.nodes.get(n).firstChild >= 0) n = t.nodes.get(n).firstChild + t.octantOf(t.nodes.get(n), points[i]);
            t.nodes.get(n).add(i);
            t.split(n, i + 1);
        }
        return t;
    }

    private int octantOf(Node box, double[] p) {
        int o = 0;
        double half = box.size / 2;
        for (int d = 0; d < dims; d++) if (p[d] >= box.min[d] + half) o |= 1 << d;
        return o;
    }

    private void split(int index, int born) {
        Node box = nodes.get(index);
        if (box.count <= capacity || box.depth >= MAX_DEPTH) return;
        if (nodes.size() + fan > MAX_NODES) {
            throw new ComputationException("상자가 " + MAX_NODES + "개를 넘었습니다.");
        }
        int first = nodes.size();
        double half = box.size / 2;
        for (int o = 0; o < fan; o++) {
            Node child = new Node();
            child.parent = index;
            child.octant = o;
            child.born = born;
            child.depth = box.depth + 1;
            child.size = half;
            child.min = new double[dims];
            for (int d = 0; d < dims; d++) child.min[d] = box.min[d] + ((o >> d & 1) == 1 ? half : 0);
            nodes.add(child);
        }
        box.firstChild = first;
        for (int i = 0; i < box.count; i++) nodes.get(first + octantOf(box, points[box.pts[i]])).add(box.pts[i]);
        box.pts = new int[0];
        box.count = 0;
        for (int o = 0; o < fan; o++) split(first + o, born);
    }

    public int size() {
        return nodes.size();
    }

    public int depth() {
        int d = 0;
        for (Node n : nodes) d = Math.max(d, n.depth);
        return d;
    }

    public int leaves() {
        int c = 0;
        for (Node n : nodes) if (n.firstChild < 0) c++;
        return c;
    }

    /** 잎이면 담긴 점의 번호들(넣은 순서), 아니면 빈 배열. */
    public int[] pointsIn(int node) {
        Node n = nodes.get(node);
        return Arrays.copyOf(n.pts, n.count);
    }

    public int depthOf(int node) {
        return nodes.get(node).depth;
    }

    public TreeNodes toNodes() {
        int n = nodes.size();
        int[] parent = new int[n], octant = new int[n], born = new int[n], firstChild = new int[n];
        for (int i = 0; i < n; i++) {
            Node b = nodes.get(i);
            parent[i] = b.parent;
            octant[i] = b.octant;
            born[i] = b.born;
            firstChild[i] = b.firstChild;
        }
        return new TreeNodes(parent, octant, born, firstChild);
    }

    /**
     * q 에 가장 가까운 점을 찾고 단계를 기록한다. 단계는 stepLimit 개까지만 남기고 계산은 끝까지 한다.
     *
     * <p>잎이 아닌 상자에서는 자식을 (q 에서 자식 상자까지의 거리 제곱, octant) 가 작은 순서로 본다.
     * 그 거리 제곱이 지금 가장 가까운 거리 제곱 이상이면 그 자식과 남은 자식을 모두 버린다
     * (가까운 순서라 뒤의 자식은 더 멀고, 구에 꼭 닿는 상자에는 엄밀히 더 가까운 점이 없다).
     * 거리가 같은 점은 먼저 잰 쪽이 남는다.
     */
    public OctreeNearestResult nearest(double[] q, int stepLimit) {
        Search s = new Search(q, stepLimit);
        s.visit(0);
        return new OctreeNearestResult(q, s.steps, s.best, s.best < 0 ? -1 : Math.sqrt(s.r2),
                s.distanceCount, s.opened, s.truncated);
    }

    private final class Search {
        final double[] q;
        final int limit;
        final List<SearchStep> steps = new ArrayList<>();
        int best = -1;
        double r2 = Double.POSITIVE_INFINITY;
        int distanceCount, opened;
        boolean truncated;

        Search(double[] q, int limit) {
            this.q = q;
            this.limit = limit;
        }

        void record(String type, int node, int[] boxes, int[] pts) {
            if (steps.size() >= limit) {
                truncated = true;
                return;
            }
            steps.add(new SearchStep(type, node, boxes, pts, best, best < 0 ? -1 : Math.sqrt(r2)));
        }

        double boxDist2(Node b) {
            double sum = 0;
            for (int d = 0; d < dims; d++) {
                double gap = Math.max(Math.max(b.min[d] - q[d], 0), q[d] - (b.min[d] + b.size));
                sum += gap * gap;
            }
            return sum;
        }

        void visit(int index) {
            Node box = nodes.get(index);
            opened++;
            if (box.firstChild < 0) {
                for (int i = 0; i < box.count; i++) {
                    double[] p = points[box.pts[i]];
                    double d2 = 0;
                    for (int d = 0; d < dims; d++) d2 += (p[d] - q[d]) * (p[d] - q[d]);
                    distanceCount++;
                    if (d2 < r2) {
                        r2 = d2;
                        best = box.pts[i];
                    }
                }
                record("scan", index, new int[0], Arrays.copyOf(box.pts, box.count));
                return;
            }
            record("open", index, new int[0], new int[0]);
            Integer[] order = new Integer[fan];
            double[] dist = new double[fan];
            for (int o = 0; o < fan; o++) {
                order[o] = o;
                dist[o] = boxDist2(nodes.get(box.firstChild + o));
            }
            Arrays.sort(order, (a, b) -> dist[a] != dist[b] ? Double.compare(dist[a], dist[b]) : a - b);
            for (int i = 0; i < fan; i++) {
                if (dist[order[i]] >= r2) {
                    int[] rest = new int[fan - i];
                    for (int k = i; k < fan; k++) rest[k - i] = box.firstChild + order[k];
                    record("prune", -1, rest, new int[0]);
                    return;
                }
                visit(box.firstChild + order[i]);
            }
        }
    }
}
