package com.yelink.dfs.entity.statement.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author sunwu
 * @Date 2024/3/4 17:45
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcedureStatementVO {
    /**
     * 生产订单号
     */
    private String productOrderNumber;

    /**
     * 销售订单号
     */
    private String saleOrderNumber;
    /**
     * 产线名称
     */
    private String lineName;

    /**
     * 物料编码
     */
    private String materialCode;
    /**
     * 物料名称
     */
    private String materialName;


    /**
     * 生产订单计划数量
     */
    private Double planQuantity;
    /**
     * 生产订单完成数
     */
    private Double finishCount;

    /**
     * 工序进度
     */
    private String procedureProgress;
    private Double procedureProcess;

    private List<ProcedureVO> procedureProcessList;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class  ProcedureVO {
        /**
         * 工序名称
         */
        private String procedureName;
        /**
         * 计划数量
         */
        private Double planQuantity;
        /**
         * 产出数量
         */
        private Double produceQuantity;

        /**
         * 不良数量
         */
        private Double unqualifiedQuantity;
    }

}
