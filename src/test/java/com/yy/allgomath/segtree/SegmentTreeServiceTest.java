package com.yy.allgomath.segtree;

import com.yy.allgomath.common.exception.InvalidParameterException;
import com.yy.allgomath.segtree.dto.SegNode;
import com.yy.allgomath.segtree.dto.SegStep;
import com.yy.allgomath.segtree.dto.SegmentTreeParams;
import com.yy.allgomath.segtree.dto.SegmentTreeResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SegmentTreeServiceTest {

    private static final int[] EIGHT = {5, 3, 8, 6, 2, 7, 4, 1};

    private final SegmentTreeService svc = new SegmentTreeService();

    private static SegmentTreeParams query(String op, int left, int right) {
        return new SegmentTreeParams(EIGHT, op, "query", left, right, null, null);
    }

    private static int[] nodesOf(List<SegStep> steps) {
        return steps.stream().mapToInt(SegStep::node).toArray();
    }

    private static int[] valuesOf(List<SegStep> steps) {
        return steps.stream().mapToInt(SegStep::value).toArray();
    }

    private static String[] typesOf(List<SegStep> steps) {
        return steps.stream().map(SegStep::type).toArray(String[]::new);
    }

    @Test
    void sum_query_visits_nodes_in_depth_first_order_and_classifies_them() {
        SegmentTreeResult r = svc.compute(query("sum", 1, 6));
        assertEquals(30, r.result());
        assertEquals(15, r.nodes().size());
        assertEquals(new SegNode(1, 0, 7, 36), r.nodes().get(0));
        assertEquals(new SegNode(5, 2, 3, 14), r.nodes().get(4));
        assertArrayEquals(new int[]{1, 2, 4, 8, 9, 5, 3, 6, 7, 14, 15}, nodesOf(r.steps()));
        assertArrayEquals(new String[]{"partial", "partial", "partial", "outside", "inside", "inside",
                "partial", "inside", "partial", "inside", "outside"}, typesOf(r.steps()));
        // inside 의 value 는 그 노드까지 모은 합이다
        assertArrayEquals(new int[]{36, 22, 8, 5, 3, 17, 14, 26, 5, 30, 1}, valuesOf(r.steps()));
    }

    @Test
    void min_and_max_queries_return_the_range_value() {
        assertEquals(2, svc.compute(query("min", 1, 6)).result());
        assertEquals(8, svc.compute(query("max", 1, 6)).result());
        SegmentTreeResult whole = svc.compute(query("min", 0, 7));
        assertEquals(1, whole.result());
        assertEquals(1, whole.steps().size());
        assertEquals("inside", whole.steps().get(0).type());
    }

    @Test
    void update_walks_down_to_the_leaf_and_recomputes_up_to_the_root() {
        SegmentTreeResult r = svc.compute(new SegmentTreeParams(EIGHT, "sum", "update", null, null, 2, 1));
        assertArrayEquals(new String[]{"descend", "descend", "descend", "set", "pull", "pull", "pull"}, typesOf(r.steps()));
        assertArrayEquals(new int[]{1, 2, 5, 10, 5, 2, 1}, nodesOf(r.steps()));
        assertArrayEquals(new int[]{36, 22, 14, 1, 7, 15, 29}, valuesOf(r.steps()));
        assertEquals(29, r.result());
        // nodes 는 바꾸기 전의 트리다
        assertEquals(36, r.nodes().get(0).value());
    }

    @Test
    void build_records_children_before_their_parent_when_the_length_is_not_a_power_of_two() {
        SegmentTreeResult r = svc.compute(new SegmentTreeParams(new int[]{4, 9, 2}, "max", "build", null, null, null, null));
        assertArrayEquals(new int[]{4, 5, 2, 3, 1}, nodesOf(r.steps()));
        assertArrayEquals(new int[]{4, 9, 9, 2, 9}, valuesOf(r.steps()));
        assertEquals(5, r.nodes().size());
        assertEquals(new SegNode(3, 2, 2, 2), r.nodes().get(2));
        assertEquals(9, r.result());
    }

    @Test
    void invalid_requests_are_rejected() {
        assertThrows(InvalidParameterException.class, () -> svc.compute(query("sum", 4, 2)));
        assertThrows(InvalidParameterException.class, () -> svc.compute(query("sum", 0, 8)));
        assertThrows(InvalidParameterException.class, () -> svc.compute(query("xor", 0, 3)));
        assertThrows(InvalidParameterException.class,
                () -> svc.compute(new SegmentTreeParams(EIGHT, "sum", "query", null, null, null, null)));
        assertThrows(InvalidParameterException.class,
                () -> svc.compute(new SegmentTreeParams(EIGHT, "sum", "update", null, null, 8, 1)));
        assertThrows(InvalidParameterException.class,
                () -> svc.compute(new SegmentTreeParams(new int[]{1}, "sum", "build", null, null, null, null)));
    }
}
