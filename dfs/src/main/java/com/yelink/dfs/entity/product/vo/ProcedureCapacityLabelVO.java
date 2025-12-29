package com.yelink.dfs.entity.product.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 工序定义关联的能力标签
 * @author zhuang
 * @description
 * @Date 2025/4/15
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ProcedureCapacityLabelVO {


    /**
     * 工序定义名称
     */
    private String procedureDefName;

    /**
     * 能力标签
     */
    private String capacityLabelName;

    /**
     * 能力标签优先级
     */
    private Integer priority;

    /**
     * 生产资源名称
     */
    private String productResourceName;

}

