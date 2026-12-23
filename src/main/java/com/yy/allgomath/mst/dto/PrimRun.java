package com.yy.allgomath.mst.dto;

import java.util.List;

public record PrimRun(List<PrimStep> steps, int total, int accepted) {
}
