package com.yelink.dfs.entity.common.config.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * 业务配置-生产工单报工默认值配置
 *
 * @author
 * @Date 2023/02/01 18:12
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderReportDefaultValueConfigDTO implements Serializable {

    /**
     * 报工时是否有默认值
     */
    private Boolean enable;

    /**
     * 默认取值逻辑
     */
    private String defaultValueLogic;

    /**
     * 适用的工作中心
     */
    private List<Integer> enableWorkCenter;

    /**
     * 固定值
     */
    private Double fixedValue;

}
