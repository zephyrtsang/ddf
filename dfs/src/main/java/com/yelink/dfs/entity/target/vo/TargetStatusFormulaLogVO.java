package com.yelink.dfs.entity.target.vo;

import lombok.Data;
import lombok.ToString;

/**
 * @author idea
 */
@Data
@ToString
public class TargetStatusFormulaLogVO {

    /**
     * 指标名称
     */
    private String targetName;

    /**
     * 两个指标的关联方式
     */
    private String targetRelation;

    /**
     * 是否为true
     */
    private Boolean flag;

}
