package com.yy.allgomath.pathfinding;

import com.yy.allgomath.common.exception.InvalidParameterException;
import com.yy.allgomath.pathfinding.dto.BellmanFordRun;
import com.yy.allgomath.pathfinding.dto.FloydWarshallRun;
import com.yy.allgomath.pathfinding.dto.GraphEdge;
import com.yy.allgomath.pathfinding.dto.GraphPathParams;
import com.yy.allgomath.pathfinding.dto.GraphPathResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GraphPathServiceTest {

    private final GraphPathService svc = new GraphPathService(new GraphPathEngine());

    private static GraphEdge e(int u, int v, int w) {
        return new GraphEdge(u, v, w);
    }

    /** 간선 (0, 1, 2), (0, 2, 5), (2, 1, -4), (1, 3, 1). 0 에서 1 까지는 2 를 거친 1 이 가장 짧다. */
    private static GraphPathParams negativeEdge() {
        return new GraphPathParams(4, List.of(e(0, 1, 2), e(0, 2, 5), e(2, 1, -4), e(1, 3, 1)), 0);
    }

    /** 간선 (1, 2, -2) 와 (2, 1, 1) 이 합 -1 인 사이클이다. */
    private static GraphPathParams negativeCycle() {
        return new GraphPathParams(3, List.of(e(0, 1, 1), e(1, 2, -2), e(2, 1, 1)), 0);
    }

    @Test
    void bellman_ford_relaxes_edges_in_request_order_and_stops_after_a_round_without_updates() {
        BellmanFordRun run = svc.compute(negativeEdge()).bellmanFord();
        assertArrayEquals(new Integer[]{0, 1, 5, 2}, run.dist());
        assertArrayEquals(new int[]{-1, 2, 0, 1}, run.parent());
        assertFalse(run.negativeCycle());
        assertEquals(0, run.cycle().length);
        assertEquals(2, run.rounds().size());
        assertEquals(8, run.relaxations());
        assertEquals(4, run.updates());

        BellmanFordRun.Round first = run.rounds().get(0);
        assertEquals(4, first.updates());
        assertEquals(new BellmanFordRun.Relaxation(2, 1, true), first.steps().get(2));
        BellmanFordRun.Round second = run.rounds().get(1);
        assertFalse(second.check());
        assertEquals(0, second.updates());
    }

    @Test
    void dijkstra_answer_differs_when_a_negative_edge_reaches_a_settled_node() {
        GraphPathResult r = svc.compute(negativeEdge());
        assertArrayEquals(new Integer[]{0, 2, 5, 3}, r.dijkstra());
    }

    @Test
    void bellman_ford_marks_a_negative_cycle_in_the_check_round() {
        BellmanFordRun run = svc.compute(negativeCycle()).bellmanFord();
        assertTrue(run.negativeCycle());
        assertEquals(3, run.rounds().size());
        BellmanFordRun.Round check = run.rounds().get(2);
        assertTrue(check.check());
        assertEquals(3, check.round());
        assertTrue(check.updates() > 0);
        // 확인 라운드는 거리를 고치지 않는다
        assertArrayEquals(new Integer[]{0, -1, -2}, run.dist());
        assertArrayEquals(new int[]{2, 1}, run.cycle());
        assertEquals(6, run.relaxations());
    }

    @Test
    void floyd_warshall_fills_all_pairs_and_keeps_unreachable_pairs_null() {
        FloydWarshallRun run = svc.compute(negativeEdge()).floydWarshall();
        assertArrayEquals(new Integer[]{0, 2, 5, null}, run.start()[0]);
        assertArrayEquals(new Integer[]{0, 1, 5, 2}, run.dist()[0]);
        assertArrayEquals(new Integer[]{null, -4, 0, -3}, run.dist()[2]);
        assertNull(run.dist()[1][0]);
        assertFalse(run.negativeCycle());
        assertEquals(4, run.rounds().size());
        // k = 1 에서 (0, 3) = 3, (2, 3) = -3. k = 2 에서 (0, 1) = 1, (0, 3) = 2
        assertEquals(List.of(new FloydWarshallRun.Update(0, 3, 3), new FloydWarshallRun.Update(2, 3, -3)),
                run.rounds().get(1).updates());
        assertEquals(List.of(new FloydWarshallRun.Update(0, 1, 1), new FloydWarshallRun.Update(0, 3, 2)),
                run.rounds().get(2).updates());
        assertEquals(4, run.updates());

        assertTrue(svc.compute(negativeCycle()).floydWarshall().negativeCycle());
    }

    @Test
    void invalid_graphs_are_rejected() {
        assertThrows(InvalidParameterException.class,
                () -> svc.compute(new GraphPathParams(1, List.of(), 0)));
        assertThrows(InvalidParameterException.class,
                () -> svc.compute(new GraphPathParams(3, List.of(e(0, 3, 1)), 0)));
        assertThrows(InvalidParameterException.class,
                () -> svc.compute(new GraphPathParams(3, List.of(e(1, 1, 1)), 0)));
        assertThrows(InvalidParameterException.class,
                () -> svc.compute(new GraphPathParams(3, List.of(e(0, 1, 1), e(0, 1, 2)), 0)));
        assertThrows(InvalidParameterException.class,
                () -> svc.compute(new GraphPathParams(3, List.of(e(0, 1, 12)), 0)));
        assertThrows(InvalidParameterException.class,
                () -> svc.compute(new GraphPathParams(3, List.of(e(0, 1, 1)), 3)));
    }
}
