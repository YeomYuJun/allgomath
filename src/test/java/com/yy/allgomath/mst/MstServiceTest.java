package com.yy.allgomath.mst;

import com.yy.allgomath.common.exception.InvalidParameterException;
import com.yy.allgomath.mst.dto.KruskalStep;
import com.yy.allgomath.mst.dto.MstEdge;
import com.yy.allgomath.mst.dto.MstParams;
import com.yy.allgomath.mst.dto.MstResult;
import com.yy.allgomath.mst.dto.PrimStep;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MstServiceTest {

    private final MstService svc = new MstService();

    private static MstEdge e(int u, int v, int w) {
        return new MstEdge(u, v, w);
    }

    /** 0-1(1), 1-2(2), 0-2(3), 2-3(4). 최소 신장 트리는 0-1, 1-2, 2-3 이고 합은 7. */
    private static List<MstEdge> kite() {
        return List.of(e(0, 1, 1), e(1, 2, 2), e(0, 2, 3), e(2, 3, 4));
    }

    @Test
    void kruskal_takes_edges_by_weight_and_rejects_the_one_that_closes_a_cycle() {
        MstResult r = svc.compute(new MstParams(4, kite(), 0, false));
        List<KruskalStep> steps = r.kruskal().steps();
        assertEquals(4, steps.size());
        assertArrayEquals(new int[]{0, 1, 2, 3}, steps.stream().mapToInt(KruskalStep::edge).toArray());
        assertTrue(steps.get(0).accepted());
        assertArrayEquals(new int[]{0, 0, 2, 3}, steps.get(0).parent());
        assertArrayEquals(new int[]{1, 0}, steps.get(1).findU());
        assertArrayEquals(new int[]{2}, steps.get(1).findV());
        assertFalse(steps.get(2).accepted());
        assertArrayEquals(new int[]{2, 0}, steps.get(2).findV());
        assertArrayEquals(new int[]{0, 0, 0, 0}, steps.get(3).parent());
        assertEquals(7, r.kruskal().total());
        assertEquals(3, r.kruskal().accepted());
        assertEquals(1, r.components());
    }

    @Test
    void prim_grows_from_the_start_node_by_the_lightest_crossing_edge() {
        MstResult r = svc.compute(new MstParams(4, kite(), 0, false));
        List<PrimStep> steps = r.prim().steps();
        assertEquals(4, steps.size());
        assertEquals(-1, steps.get(0).edge());
        assertEquals(0, steps.get(0).node());
        assertArrayEquals(new int[]{0, 2}, steps.get(1).candidates());
        assertEquals(0, steps.get(1).edge());
        assertEquals(1, steps.get(1).node());
        assertArrayEquals(new int[]{1, 2}, steps.get(2).candidates());
        assertEquals(3, steps.get(3).edge());
        assertEquals(3, steps.get(3).node());
        assertEquals(7, r.prim().total());
    }

    @Test
    void path_compression_points_the_walked_nodes_at_the_root() {
        List<MstEdge> edges = List.of(e(0, 1, 1), e(2, 3, 2), e(1, 3, 3), e(3, 4, 4));
        KruskalStep plain = svc.compute(new MstParams(5, edges, 0, false)).kruskal().steps().get(3);
        KruskalStep packed = svc.compute(new MstParams(5, edges, 0, true)).kruskal().steps().get(3);
        assertArrayEquals(new int[]{3, 2, 0}, plain.findU());
        assertArrayEquals(new int[]{3, 2, 0}, packed.findU());
        assertArrayEquals(new int[]{0, 0, 0, 2, 0}, plain.parent());
        assertArrayEquals(new int[]{0, 0, 0, 0, 0}, packed.parent());
    }

    @Test
    void a_graph_in_two_pieces_returns_a_forest() {
        MstResult r = svc.compute(new MstParams(3, List.of(e(0, 1, 5)), 2, false));
        assertEquals(2, r.components());
        assertEquals(1, r.kruskal().accepted());
        List<PrimStep> steps = r.prim().steps();
        assertEquals(3, steps.size());
        assertEquals(2, steps.get(0).node());
        assertEquals(-1, steps.get(1).edge());
        assertEquals(0, steps.get(1).node());
        assertEquals(0, steps.get(2).edge());
        assertEquals(5, r.prim().total());
    }

    @Test
    void rejects_bad_graphs() {
        assertThrows(InvalidParameterException.class, () -> svc.compute(new MstParams(13, List.of(), 0, false)));
        assertThrows(InvalidParameterException.class, () -> svc.compute(new MstParams(3, List.of(e(0, 3, 1)), 0, false)));
        assertThrows(InvalidParameterException.class, () -> svc.compute(new MstParams(3, List.of(e(1, 1, 1)), 0, false)));
        assertThrows(InvalidParameterException.class, () -> svc.compute(new MstParams(3, List.of(e(0, 1, 0)), 0, false)));
        assertThrows(InvalidParameterException.class, () -> svc.compute(new MstParams(3, List.of(e(0, 1, 2), e(1, 0, 3)), 0, false)));
        assertThrows(InvalidParameterException.class, () -> svc.compute(new MstParams(3, List.of(), 3, false)));
    }
}
