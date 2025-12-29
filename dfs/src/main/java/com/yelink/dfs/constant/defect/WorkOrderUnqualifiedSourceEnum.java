package com.yelink.dfs.constant.defect;

import lombok.Getter;

/**
 * @author idea
 */

public enum WorkOrderUnqualifiedSourceEnum {
    /**
     * 产线报工
     */
    LINE_REPORT(1),
    /**
     * 质检
     */
    QualityInspection(2)
    ;
    @Getter
    private final Integer code;

    WorkOrderUnqualifiedSourceEnum(Integer code) {
        this.code = code;
    }
}
