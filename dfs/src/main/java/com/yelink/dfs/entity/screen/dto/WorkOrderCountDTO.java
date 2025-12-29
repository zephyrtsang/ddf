package com.yelink.dfs.entity.screen.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuangweiqin
 * @date 2021/6/21 17:06
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class WorkOrderCountDTO {
    private Integer lineId;
    private String lineName;
    /**
     * 产线总完成数
     */
    private Double allCompleted;
    /**
     * 产线总计划数
     */
    private Double allPlanQuantity;
    /**
     * 计划数（今日）
     */
    private Double todayPlanQuantity;
    /**
     * 投入数（今日）
     */
    private Double todayInput;
    /**
     * 产出数（今日）
     */
    private Double todayOutput;
    /**
     * 在制数（今日）
     */
    private Double todayProcess;
    /**
     * 在制数（今日）
     */
    private Double todayUnqualified;

    /**
     * 投产状态的工单数量
     */
    private Long investmentStateCount;
    /**
     * 挂起状态的工单数量
     */
    private Long hangUpStateCount;
    /**
     * 今日良率
     */
    private Double todayYield;


}
