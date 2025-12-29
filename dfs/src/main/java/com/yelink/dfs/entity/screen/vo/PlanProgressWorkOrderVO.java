package com.yelink.dfs.entity.screen.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author sunwu
 * @Date 2022/9/23 15:46
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class PlanProgressWorkOrderVO {
    //本大屏根据生产计划与进度修改而来，用于展示对应产品在工单维度的计划与生产进度
    //1.产品名称：生产的产品名称
    //2.状态：产品生产工单的状态
    //3.工单编号：生产工单编号
    //4.计划数量：工单计划数量
    //5.合格率：对应工单目前在质检返工中产生的流水号去重剩余的工单取和，除以工单的完成数量
    //6.投产率：工单首个工序过站数 除以  计划数量

    /**
     * 产品名称
     */
    private String productName;
    /**
     * 状态
     */
    private Integer state;
    /**
     * 工单编号
     */
    private String workOrderNumber;
    /**
     * 计划数量
     */
    private Double planQuantity;
    /**
     * 合格率
     */
    private Double passRate;
    /**
     * 投产率
     */
    private Double productionRate;


}
