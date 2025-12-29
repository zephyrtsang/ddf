package com.yelink.dfs.open.v1.ocs.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author yejiarun
 * @date 2021/10/19 17:23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LineProductionDTO {

    /**
     * 工单
     */
    private Integer lineId;

    /**
     * 工单
     */
    private String lineName;

    /**
     * 物料
     */
    private String materialCode;
    private String materialName;

    /**
     * 计划数量
     */
    private Double planQuantity;

    /**
     * 产出数量
     */
    private Double produceQuantity;
}

