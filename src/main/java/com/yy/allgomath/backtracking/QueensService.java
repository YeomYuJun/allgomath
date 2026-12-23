package com.yy.allgomath.backtracking;

import com.yy.allgomath.backtracking.dto.QueensParams;
import com.yy.allgomath.backtracking.dto.QueensResult;
import com.yy.allgomath.common.exception.InvalidParameterException;
import com.yy.allgomath.simulation.Computer;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * N-Queens 백트래킹. 미리 놓인 퀸을 둔 채 빈 행을 위에서부터, 열을 왼쪽에서부터 채우며 단계를 기록한다.
 * 기록은 STEP_LIMIT 에서 멈추고, 해의 전체 수는 기록과 따로 끝까지 센다.
 */
@Service
public class QueensService implements Computer<QueensParams, QueensResult> {

    public static final int PLACE = 0, CONFLICT = 1, REMOVE = 2, SOLUTION = 3;
    /** 8 x 8 의 해 92개를 모두 찾는 기록이 17,868 단계다. 9 x 9 부터는 잘린다. */
    static final int STEP_LIMIT = 20000;
    private static final int MIN_N = 4, MAX_N = 12;

    @Override
    public QueensResult compute(QueensParams params) {
        validate(params);
        int n = params.n();
        int[] fixed = params.queens();
        if (attackEachOther(fixed, n)) return new QueensResult(n, new int[0][], 0, false, true);

        // colOf[r] 은 r 행에 놓인 퀸의 열, 없으면 -1
        int[] colOf = new int[n];
        Arrays.fill(colOf, -1);
        for (int q : fixed) colOf[q / n] = q % n;
        int[] rows = freeRows(colOf);

        List<int[]> steps = new ArrayList<>();
        boolean complete = record(0, rows, colOf, n, steps);
        return new QueensResult(n, steps.toArray(new int[0][]), count(fixed, rows, n), !complete, false);
    }

    private static int[] freeRows(int[] colOf) {
        return java.util.stream.IntStream.range(0, colOf.length).filter(r -> colOf[r] < 0).toArray();
    }

    /** rows[k] 행부터 채운다. 단계 수가 상한에 닿아 멈췄으면 false */
    private boolean record(int k, int[] rows, int[] colOf, int n, List<int[]> steps) {
        if (k == rows.length) return add(steps, SOLUTION, -1, -1);
        int row = rows[k];
        for (int col = 0; col < n; col++) {
            int cell = row * n + col, by = attacker(colOf, n, row, col);
            if (by >= 0) {
                if (!add(steps, CONFLICT, cell, by)) return false;
                continue;
            }
            if (!add(steps, PLACE, cell, -1)) return false;
            colOf[row] = col;
            boolean went = record(k + 1, rows, colOf, n, steps);
            colOf[row] = -1;
            if (!went || !add(steps, REMOVE, cell, -1)) return false;
        }
        return true;
    }

    private static boolean add(List<int[]> steps, int type, int cell, int by) {
        if (steps.size() >= STEP_LIMIT) return false;
        steps.add(new int[]{type, cell, by});
        return true;
    }

    /** (row, col) 을 공격하는 퀸 가운데 가장 위 행의 것. 없으면 -1 */
    private static int attacker(int[] colOf, int n, int row, int col) {
        for (int r = 0; r < n; r++) {
            int c = colOf[r];
            if (c < 0 || r == row) continue;
            if (c == col || Math.abs(c - col) == Math.abs(r - row)) return r * n + c;
        }
        return -1;
    }

    private static boolean attackEachOther(int[] queens, int n) {
        for (int i = 0; i < queens.length; i++) {
            for (int j = i + 1; j < queens.length; j++) {
                int dr = Math.abs(queens[i] / n - queens[j] / n), dc = Math.abs(queens[i] % n - queens[j] % n);
                if (dr == 0 || dc == 0 || dr == dc) return true;
            }
        }
        return false;
    }

    /** 해의 전체 수. 열과 두 방향 대각선을 비트로 들고 센다 */
    private static int count(int[] fixed, int[] rows, int n) {
        int cols = 0;
        long down = 0, up = 0;
        for (int q : fixed) {
            int r = q / n, c = q % n;
            cols |= 1 << c;
            down |= 1L << (r - c + n);
            up |= 1L << (r + c);
        }
        return count(0, rows, n, cols, down, up);
    }

    private static int count(int k, int[] rows, int n, int cols, long down, long up) {
        if (k == rows.length) return 1;
        int r = rows[k], total = 0;
        for (int c = 0; c < n; c++) {
            long d = 1L << (r - c + n), u = 1L << (r + c);
            if ((cols & 1 << c) != 0 || (down & d) != 0 || (up & u) != 0) continue;
            total += count(k + 1, rows, n, cols | 1 << c, down | d, up | u);
        }
        return total;
    }

    private void validate(QueensParams p) {
        int n = p.n();
        if (n < MIN_N || n > MAX_N) throw new InvalidParameterException("n은 4~12 사이여야 합니다.");
        int[] queens = p.queens();
        if (queens == null || queens.length > n) {
            throw new InvalidParameterException("queens는 n개 이하여야 합니다.");
        }
        boolean[] used = new boolean[n * n];
        for (int q : queens) {
            if (q < 0 || q >= n * n) throw new InvalidParameterException("queens의 값은 판 안의 칸이어야 합니다.");
            if (used[q]) throw new InvalidParameterException("queens에 같은 칸이 두 번 있습니다.");
            used[q] = true;
        }
    }
}
