package com.yy.allgomath.octree;

import com.yy.allgomath.common.exception.InvalidParameterException;
import com.yy.allgomath.octree.dto.OctreeNearestParams;
import com.yy.allgomath.octree.dto.OctreeNearestResult;
import com.yy.allgomath.octree.dto.OctreeParams;
import com.yy.allgomath.simulation.Computer;
import org.springframework.stereotype.Service;

/** 같은 값으로 점과 트리를 다시 만든 뒤 찾을 위치에 가장 가까운 점을 찾고 단계를 돌려준다. */
@Service
public class OctreeNearestService implements Computer<OctreeNearestParams, OctreeNearestResult> {

    /** 응답에 남기는 단계 수의 상한. 넘어도 결과와 횟수는 끝까지 계산한 값이다. */
    static final int STEP_LIMIT = 4000;

    @Override
    public OctreeNearestResult compute(OctreeNearestParams params) {
        OctreeParams tree = params.tree();
        double[] q = params.query();
        if (q == null || q.length != tree.dims()) {
            throw new InvalidParameterException("query의 길이는 dims와 같아야 합니다.");
        }
        for (double v : q) {
            if (!Double.isFinite(v) || v < 0 || v > 1) {
                throw new InvalidParameterException("query의 값은 0~1 사이여야 합니다.");
            }
        }
        double[][] points = OctreeBuildService.pointsOf(tree);
        return Octree.build(points, tree.capacity(), tree.dims()).nearest(q, STEP_LIMIT);
    }
}
