package com.yy.allgomath.octree;

import com.yy.allgomath.common.exception.InvalidParameterException;
import com.yy.allgomath.octree.dto.OctreeBuildResult;
import com.yy.allgomath.octree.dto.OctreeNearestParams;
import com.yy.allgomath.octree.dto.OctreeNearestResult;
import com.yy.allgomath.octree.dto.OctreeParams;
import com.yy.allgomath.octree.dto.SearchStep;
import com.yy.allgomath.octree.dto.TreeNodes;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class OctreeServiceTest {

    private final OctreeBuildService buildSvc = new OctreeBuildService();
    private final OctreeNearestService nearestSvc = new OctreeNearestService();

    private static int bruteForce(double[][] pts, double[] q) {
        int best = -1;
        double r2 = Double.POSITIVE_INFINITY;
        for (int i = 0; i < pts.length; i++) {
            double d2 = 0;
            for (int d = 0; d < q.length; d++) d2 += (pts[i][d] - q[d]) * (pts[i][d] - q[d]);
            if (d2 < r2) {
                r2 = d2;
                best = i;
            }
        }
        return best;
    }

    private static double dist(double[] a, double[] b) {
        double d2 = 0;
        for (int d = 0; d < a.length; d++) d2 += (a[d] - b[d]) * (a[d] - b[d]);
        return Math.sqrt(d2);
    }

    @Test
    void nearest_matches_brute_force_for_every_distribution_and_dimension() {
        double[][] queries = {{0.62, 0.41, 0.5}, {0.5, 0.5, 0.5}, {0, 1, 0.3}, {0.97, 0.02, 0.88}};
        for (String dist : new String[]{"uniform", "clustered", "surface"}) {
            for (int dims = 2; dims <= 3; dims++) {
                for (int seed : new int[]{1, 7, 42}) {
                    for (int capacity : new int[]{1, 4, 16}) {
                        OctreeParams p = new OctreeParams(dist, 400, capacity, dims, seed);
                        OctreeBuildResult built = buildSvc.compute(p);
                        for (double[] full : queries) {
                            double[] q = Arrays.copyOf(full, dims);
                            OctreeNearestResult r = nearestSvc.compute(new OctreeNearestParams(p, q));
                            int want = bruteForce(built.points(), q);
                            // 거리가 같은 점이 둘이면 번호가 다를 수 있어 거리로 견준다.
                            assertEquals(dist(built.points()[want], q), r.distance(), 1e-12);
                            assertTrue(r.distanceCount() <= 400);
                            int scanned = 0;
                            for (SearchStep s : r.steps()) scanned += s.points().length;
                            assertEquals(r.distanceCount(), scanned);
                        }
                    }
                }
            }
        }
    }

    @Test
    void same_request_gives_same_points_and_seed_changes_them() {
        OctreeParams p = new OctreeParams("clustered", 300, 4, 3, 7);
        OctreeBuildResult a = buildSvc.compute(p), b = buildSvc.compute(p);
        assertTrue(Arrays.deepEquals(a.points(), b.points()));
        assertArrayEquals(a.nodes().parent(), b.nodes().parent());
        OctreeBuildResult c = buildSvc.compute(new OctreeParams("clustered", 300, 4, 3, 8));
        assertFalse(Arrays.deepEquals(a.points(), c.points()));
        for (double[] pt : a.points()) {
            assertEquals(3, pt.length);
            for (double v : pt) assertTrue(v >= 0 && v <= 1);
        }
    }

    @Test
    void six_point_example_fixes_split_and_visit_order() {
        double[][] pts = {{0.2, 0.2}, {0.8, 0.3}, {0.3, 0.7}, {0.7, 0.8}, {0.6, 0.6}, {0.9, 0.9}};
        Octree tree = Octree.build(pts, 2, 2);
        TreeNodes n = tree.toNodes();
        assertArrayEquals(new int[]{-1, 0, 0, 0, 0, 4, 4, 4, 4}, n.parent());
        assertArrayEquals(new int[]{0, 0, 1, 2, 3, 0, 1, 2, 3}, n.octant());
        assertArrayEquals(new int[]{0, 3, 3, 3, 3, 6, 6, 6, 6}, n.born());
        assertArrayEquals(new int[]{1, -1, -1, -1, 5, -1, -1, -1, -1}, n.firstChild());
        assertEquals(2, tree.depth());
        assertEquals(7, tree.leaves());

        OctreeNearestResult r = tree.nearest(new double[]{0.55, 0.7}, 4000);
        String[] types = {"open", "open", "scan", "scan", "prune", "scan", "prune"};
        int[] boxes = {0, 4, 5, 7, -1, 3, -1};
        assertEquals(types.length, r.steps().size());
        for (int i = 0; i < types.length; i++) {
            assertEquals(types[i], r.steps().get(i).type());
            assertEquals(boxes[i], r.steps().get(i).node());
        }
        assertArrayEquals(new int[]{6, 8}, r.steps().get(4).nodes());
        assertArrayEquals(new int[]{2, 1}, r.steps().get(6).nodes());
        assertEquals(-1, r.steps().get(1).best());
        assertEquals(4, r.nearest());
        assertEquals(0.1118, r.distance(), 1e-4);
        assertEquals(3, r.distanceCount());
        assertEquals(5, r.opened());
        assertFalse(r.truncated());
    }

    @Test
    void identical_points_stop_splitting_at_max_depth() {
        double[][] pts = new double[50][];
        for (int i = 0; i < 50; i++) pts[i] = new double[]{0.3, 0.3, 0.3};
        Octree tree = Octree.build(pts, 4, 3);
        assertEquals(6, tree.depth());
        assertEquals(49, tree.size());
        int full = 0;
        for (int i = 0; i < tree.size(); i++) {
            int held = tree.pointsIn(i).length;
            if (held > 0) {
                full++;
                assertEquals(50, held);
                assertEquals(6, tree.depthOf(i));
            }
        }
        assertEquals(1, full);
    }

    @Test
    void step_record_is_cut_at_the_limit_but_the_result_is_exact() {
        OctreeParams p = new OctreeParams("surface", 2000, 1, 3, 7);
        double[] q = {0.5, 0.5, 0.5};
        OctreeNearestResult r = nearestSvc.compute(new OctreeNearestParams(p, q));
        assertTrue(r.truncated());
        assertEquals(OctreeNearestService.STEP_LIMIT, r.steps().size());
        double[][] pts = buildSvc.compute(p).points();
        assertEquals(dist(pts[bruteForce(pts, q)], q), r.distance(), 1e-12);
    }

    @Test
    void invalid_parameters_are_rejected() {
        OctreeParams ok = new OctreeParams("uniform", 100, 4, 2, 1);
        assertThrows(InvalidParameterException.class,
                () -> buildSvc.compute(new OctreeParams("spiral", 100, 4, 2, 1)));
        assertThrows(InvalidParameterException.class,
                () -> nearestSvc.compute(new OctreeNearestParams(ok, new double[]{0.5, 0.5, 0.5})));
        assertThrows(InvalidParameterException.class,
                () -> nearestSvc.compute(new OctreeNearestParams(ok, new double[]{0.5, 1.2})));
        assertThrows(InvalidParameterException.class,
                () -> nearestSvc.compute(new OctreeNearestParams(ok, new double[]{Double.NaN, 0.5})));
    }
}
