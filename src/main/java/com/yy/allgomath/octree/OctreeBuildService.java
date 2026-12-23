package com.yy.allgomath.octree;

import com.yy.allgomath.common.exception.InvalidParameterException;
import com.yy.allgomath.octree.dto.OctreeBuildResult;
import com.yy.allgomath.octree.dto.OctreeParams;
import com.yy.allgomath.simulation.Computer;
import org.springframework.stereotype.Service;

/** 분포, 점 수, 시드로 점을 만들고 트리를 쌓아 점과 상자 배열을 돌려준다. */
@Service
public class OctreeBuildService implements Computer<OctreeParams, OctreeBuildResult> {

    @Override
    public OctreeBuildResult compute(OctreeParams params) {
        double[][] points = pointsOf(params);
        Octree tree = Octree.build(points, params.capacity(), params.dims());
        return new OctreeBuildResult(params.dims(), points, tree.toNodes(), tree.depth(), tree.leaves());
    }

    static double[][] pointsOf(OctreeParams p) {
        if (p.dims() != 2 && p.dims() != 3) throw new InvalidParameterException("dims는 2 또는 3이어야 합니다.");
        if (p.count() < 1 || p.count() > 2000) throw new InvalidParameterException("count는 2000 이하여야 합니다.");
        if (p.capacity() < 1 || p.capacity() > 16) {
            throw new InvalidParameterException("capacity는 1~16 사이여야 합니다.");
        }
        return PointCloud.generate(p.distribution(), p.count(), p.seed(), p.dims());
    }
}
