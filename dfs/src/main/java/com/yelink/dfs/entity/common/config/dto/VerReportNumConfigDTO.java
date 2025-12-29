package com.yelink.dfs.entity.common.config.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;
import java.util.List;

/**
 * 业务配置-报工数量校验配置
 *
 * @author Chensn
 * @Date 2023/02/01 18:12
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class VerReportNumConfigDTO implements Serializable {

    /**
     * 是否启用报工数量校验配置
     */
    private Boolean enable;

    /**
     * 完成数大于计划数校验方式 -- 无-null 提示语-Tips 限制语-Limit
     */
    private String verCompletedEnable;

    /**
     * 完成数大于计划数提示语
     */
    private String verCompletedTips;

    /**
     * 完成数大于计划数限制语
     */
    private String verCompletedLimit;

    /**
         * 完成数超额校验方式 -- 无-null 提示语-Tips 限制语-Limit
     */
    private String verExcessCompletedEnable;

    /**
     * 完成数超额比例
     */
    private Double verExcessCompletedRatio;

    /**
     * 完成数超额提示语
     */
    private String verExcessCompletedTips;

    /**
     * 完成数超额限制语
     */
    private String verExcessCompletedLimit;

    /**
     * 适用小程序 web端 工单报工 订单报工 ["web","yelink.workOrder.report.com","yelink.workorder.report"]
     */
    private List<String> applicableApplet;


    /**
     * 投入数大于上工序完成数校验方式 -- 无-null 提示语-Tips 限制语-Limit
     */
    private String inputOverLastCompletedEnable;

    /**
     * 投入数大于上工序完成数提示语
     */
    private String inputOverLastCompletedTips;

    /**
     * 投入数大于上工序完成数限制语
     */
    private String inputOverLastCompletedLimit;

    /**
     * 完成数大于投入数校验方式 -- 无-null 提示语-Tips 限制语-Limit
     */
    private String completedOverInputEnable;

    /**
     * 完成数大于投入数提示语
     */
    private String completedOverInputTips;

    /**
     * 完成数大于投入数限制语
     */
    private String completedOverInputLimit;

    /**
     * 完成数大于上工序完成数校验方式 -- 无-null 提示语-Tips 限制语-Limit
     */
    private String completedOverLastCompletedEnable;

    /**
     * 完成数大于上工序完成数提示语
     */
    private String completedOverLastCompletedTips;

    /**
     * 完成数大于上工序完成数限制语
     */
    private String completedOverLastCompletedLimit;

    /**
     * 上工序未完成后工序不允许报工校验方式 -- 无-null 提示语-Tips 限制语-Limit
     */
    private String verSupNoFinishNextNoReportEnable;

    /**
     * 上工序未完成后工序不允许报工提示语
     */
    private String verSupNoFinishNextNoReportTips;

    /**
     * 上工序未完成后工序不允许报工限制语
     */
    private String verSupNoFinishNextNoReportLimit;

    /**
     * 适用工序[1,2,3]
     */
    private List<Integer> applicableProcedure;

}
