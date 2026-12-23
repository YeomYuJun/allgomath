package com.yy.allgomath.pathfinding;

import com.yy.allgomath.common.exception.InvalidParameterException;
import com.yy.allgomath.pathfinding.dto.GridPathParams;
import com.yy.allgomath.pathfinding.dto.GridPathResult;
import com.yy.allgomath.pathfinding.dto.PathRun;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PathfindingServiceTest {

    private final PathfindingService svc = new PathfindingService(new ShortestPathEngine());

    private static int[] flat(int n) {
        int[] c = new int[n];
        Arrays.fill(c, 1);
        return c;
    }

    /** 24 x 16, 물(5) 행 3~12 열 9~14, 진흙(3) 행 13~15 열 9~14. 시작과 도착은 가운데 행의 2번 열과 21번 열. */
    private static GridPathParams lake() {
        int rows = 16, cols = 24;
        int[] c = flat(rows * cols);
        for (int r = 3; r <= 12; r++) for (int x = 9; x <= 14; x++) c[r * cols + x] = 5;
        for (int r = 13; r <= 15; r++) for (int x = 9; x <= 14; x++) c[r * cols + x] = 3;
        return new GridPathParams(rows, cols, c, 8 * cols + 2, 8 * cols + 21);
    }

    @Test
    void tie_order_is_fixed_on_the_4x4_example() {
        int[] costs = {1, 1, 1, 1, 1, 0, 3, 1, 1, 1, 1, 1, 1, 1, 1, 1};
        GridPathResult r = svc.compute(new GridPathParams(4, 4, costs, 0, 15));
        assertArrayEquals(new int[]{0, 4, 1, 8, 2, 12, 9, 3, 13, 10, 7, 6, 14, 11, 15}, r.dijkstra().order());
        assertArrayEquals(new int[]{0, 4, 8, 12, 13, 14, 15}, r.astar().order());
        assertArrayEquals(new int[]{0, 1, 2, 3, 1, -1, 5, 4, 2, 3, 4, 5, 3, 4, 5, 6}, r.dijkstra().cost());
        assertArrayEquals(new int[]{0, 4, 8, 12, 13, 14, 15}, r.dijkstra().path());
        assertEquals(6, r.dijkstra().pathCost());
        assertEquals(6, r.astar().pathCost());
    }

    @Test
    void both_algorithms_agree_on_cost_and_astar_settles_fewer_cells_on_terrain() {
        GridPathResult r = svc.compute(lake());
        assertEquals(31, r.dijkstra().pathCost());
        assertEquals(31, r.astar().pathCost());
        assertEquals(328, r.dijkstra().order().length);
        assertEquals(129, r.astar().order().length);
    }

    @Test
    void walled_off_goal_is_not_found() {
        int[] costs = flat(16);
        costs[11] = 0;
        costs[14] = 0;
        GridPathResult r = svc.compute(new GridPathParams(4, 4, costs, 0, 15));
        for (PathRun run : new PathRun[]{r.dijkstra(), r.astar()}) {
            assertFalse(run.found());
            assertEquals(0, run.path().length);
            assertEquals(-1, run.pathCost());
            assertEquals(-1, run.cost()[15]);
            Set<Integer> seen = new HashSet<>();
            for (int cell : run.order()) {
                assertTrue(costs[cell] > 0);
                assertTrue(seen.add(cell));
            }
        }
    }

    @Test
    void invalid_grids_are_rejected() {
        assertThrows(InvalidParameterException.class,
                () -> svc.compute(new GridPathParams(4, 4, flat(15), 0, 15)));
        int[] big = flat(16);
        big[3] = 12;
        assertThrows(InvalidParameterException.class,
                () -> svc.compute(new GridPathParams(4, 4, big, 0, 15)));
        int[] wallStart = flat(16);
        wallStart[0] = 0;
        assertThrows(InvalidParameterException.class,
                () -> svc.compute(new GridPathParams(4, 4, wallStart, 0, 15)));
        assertThrows(InvalidParameterException.class,
                () -> svc.compute(new GridPathParams(4, 4, flat(16), -1, 15)));
    }
}
