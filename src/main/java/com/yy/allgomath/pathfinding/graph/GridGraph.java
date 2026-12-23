package com.yy.allgomath.pathfinding.graph;

/**
 * 격자를 4방향 그래프로 본다. 칸 번호는 행 * cols + 열이다.
 * 간선 u -> v 의 가중치는 costs[v] 이고, costs 가 0 인 칸(벽)으로 가는 간선은 내지 않는다.
 */
public final class GridGraph implements WeightedGraph {

    /** 위, 아래, 왼쪽, 오른쪽. 이 순서가 동률일 때 꺼내는 순서를 정한다. */
    private static final int[][] N4 = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    private final int rows;
    private final int cols;
    private final int[] costs;

    public GridGraph(int rows, int cols, int[] costs) {
        this.rows = rows;
        this.cols = cols;
        this.costs = costs;
    }

    @Override
    public int size() {
        return rows * cols;
    }

    @Override
    public void forEachEdge(int u, EdgeVisitor visitor) {
        int r = u / cols, c = u % cols;
        for (int[] d : N4) {
            int nr = r + d[0], nc = c + d[1];
            if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) continue;
            int v = nr * cols + nc;
            if (costs[v] > 0) visitor.visit(v, costs[v]);
        }
    }

    /** 벽이 아닌 칸의 최소 비용. 지나갈 칸이 없으면 0. */
    public int minCost() {
        int m = Integer.MAX_VALUE;
        for (int c : costs) if (c > 0 && c < m) m = c;
        return m == Integer.MAX_VALUE ? 0 : m;
    }

    /** 맨해튼 거리에 최소 비용을 곱한 추정. 한 걸음의 비용이 최소 비용 이상이라 실제 남은 비용을 넘지 않는다. */
    public Heuristic manhattanTo(int goal) {
        int gr = goal / cols, gc = goal % cols;
        long m = minCost();
        return node -> (Math.abs(node / cols - gr) + Math.abs(node % cols - gc)) * m;
    }
}
