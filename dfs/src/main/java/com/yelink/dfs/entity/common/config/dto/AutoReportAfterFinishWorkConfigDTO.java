package com.yelink.dfs.entity.common.config.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * 业务配置-完工后自动报工配置
 *
 * @author Chensn
 * @Date 2023/02/01 18:12
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AutoReportAfterFinishWorkConfigDTO implements Serializable {

    /**
     * 完工时是否自动报工,1启用、0未启用
     */
    private Boolean enable;

    /**
     * 允许自动报工的工作中心
     */
    private List<Integer> enableWorkCenter;

    /**
     * 允许自动报工的工序
     */
    private List<String> enableProcedure;

    /**
     * 满足条件时是否弹窗确认
     */
    private Boolean popUpDisplayEnable;
}
