package com.yy.allgomath.backtracking;

import com.yy.allgomath.backtracking.dto.QueensParams;
import com.yy.allgomath.backtracking.dto.QueensResult;
import com.yy.allgomath.common.exception.InvalidParameterException;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class QueensServiceTest {

    private final QueensService svc = new QueensService();

    private static long countOf(QueensResult r, int type) {
        return Arrays.stream(r.steps()).filter(s -> s[0] == type).count();
    }

    @Test
    void step_order_is_fixed_on_the_4x4_board() {
        QueensResult r = svc.compute(new QueensParams(4, new int[0]));
        int[][] head = {
                {0, 0, -1}, {1, 4, 0}, {1, 5, 0}, {0, 6, -1},
                {1, 8, 0}, {1, 9, 6}, {1, 10, 0}, {1, 11, 6}, {2, 6, -1}, {0, 7, -1}};
        for (int i = 0; i < head.length; i++) assertArrayEquals(head[i], r.steps()[i], "step " + i);
        assertEquals(2, r.solutions());
        assertEquals(2, countOf(r, QueensService.SOLUTION));
        assertFalse(r.truncated());
        assertFalse(r.conflict());
    }

    @Test
    void full_8x8_search_fits_in_the_step_limit() {
        QueensResult r = svc.compute(new QueensParams(8, new int[0]));
        assertEquals(92, r.solutions());
        assertFalse(r.truncated());
        assertEquals(92, countOf(r, QueensService.SOLUTION));
        assertEquals(2056, countOf(r, QueensService.PLACE));
        assertEquals(countOf(r, QueensService.PLACE), countOf(r, QueensService.REMOVE));
        assertEquals(17868, r.steps().length);
    }

    @Test
    void placed_queens_stay_and_their_rows_are_skipped() {
        QueensResult r = svc.compute(new QueensParams(8, new int[]{0}));
        assertEquals(4, r.solutions());
        assertEquals(4, countOf(r, QueensService.SOLUTION));
        for (int[] s : r.steps()) {
            if (s[0] != QueensService.SOLUTION) assertTrue(s[1] >= 8, "row 0 is not searched");
        }
    }

    @Test
    void long_search_is_cut_but_solutions_are_counted_to_the_end() {
        QueensResult r = svc.compute(new QueensParams(12, new int[0]));
        assertTrue(r.truncated());
        assertEquals(QueensService.STEP_LIMIT, r.steps().length);
        assertEquals(14200, r.solutions());
    }

    @Test
    void queens_that_attack_each_other_are_not_searched() {
        QueensResult r = svc.compute(new QueensParams(4, new int[]{0, 5}));
        assertTrue(r.conflict());
        assertEquals(0, r.steps().length);
        assertEquals(0, r.solutions());
    }

    @Test
    void invalid_boards_are_rejected() {
        assertThrows(InvalidParameterException.class, () -> svc.compute(new QueensParams(3, new int[0])));
        assertThrows(InvalidParameterException.class, () -> svc.compute(new QueensParams(13, new int[0])));
        assertThrows(InvalidParameterException.class, () -> svc.compute(new QueensParams(4, new int[]{16})));
        assertThrows(InvalidParameterException.class, () -> svc.compute(new QueensParams(4, new int[]{-1})));
        assertThrows(InvalidParameterException.class, () -> svc.compute(new QueensParams(4, new int[]{1, 1})));
        assertThrows(InvalidParameterException.class, () -> svc.compute(new QueensParams(4, new int[]{1, 7, 8, 14, 3})));
        assertThrows(InvalidParameterException.class, () -> svc.compute(new QueensParams(4, null)));
    }
}
