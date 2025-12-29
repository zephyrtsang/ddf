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
public class WorkOrderReportAutoPopUpConfigDTO implements Serializable {

    /**
     * 报工时是否有默认值
     */
    private Boolean enable;

    /**
     * 适用小程序
     */
    private List<String> applicableApplet;

    /**
     * 适用的工作中心
     */
    private List<Integer> enableWorkCenter;

    /**
     * 适用的状态变更
     */
    private List<String> enableStateChange;

}
