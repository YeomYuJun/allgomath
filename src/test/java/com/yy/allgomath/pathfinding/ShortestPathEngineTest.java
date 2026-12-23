package com.yy.allgomath.pathfinding;

import com.yy.allgomath.pathfinding.dto.PathRun;
import com.yy.allgomath.pathfinding.graph.Heuristic;
import com.yy.allgomath.pathfinding.graph.WeightedGraph;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShortestPathEngineTest {

    /** edges[u] = {to, weight, to, weight, ...} 인 방향 그래프. */
    private static WeightedGraph graph(int[][] edges) {
        return new WeightedGraph() {
            @Override
            public int size() {
                return edges.length;
            }

            @Override
            public void forEachEdge(int u, EdgeVisitor visitor) {
                for (int i = 0; i < edges[u].length; i += 2) visitor.visit(edges[u][i], edges[u][i + 1]);
            }
        };
    }

    @Test
    void directed_graph_shortest_cost_without_a_grid() {
        // 0 -> 1 (7), 0 -> 2 (2), 2 -> 1 (3), 1 -> 3 (1), 2 -> 3 (8), 3 -> 4 (2)
        WeightedGraph g = graph(new int[][]{{1, 7, 2, 2}, {3, 1}, {1, 3, 3, 8}, {4, 2}, {}});
        PathRun r = new ShortestPathEngine().run(g, 0, 4, Heuristic.ZERO);
        assertTrue(r.found());
        assertEquals(8, r.pathCost());
        assertArrayEquals(new int[]{0, 2, 1, 3, 4}, r.path());
    }

    @Test
    void unreachable_target_is_not_found() {
        WeightedGraph g = graph(new int[][]{{1, 1}, {}, {0, 1}});
        PathRun r = new ShortestPathEngine().run(g, 0, 2, Heuristic.ZERO);
        assertFalse(r.found());
        assertEquals(-1, r.pathCost());
        assertArrayEquals(new int[]{0, 1}, r.order());
    }
}
