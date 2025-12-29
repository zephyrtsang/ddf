package com.yelink.dfs.entity.screen.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 工单工序统计
 *
 * @author shiqidi
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class WorkOrderProcedureCount2VO {
    /**
     * 工单号
     */
    private String workOrderNumber;
    /**
     * 物料
     */
    private String materialCode;
    private String materialName;


    /**
     * 工位上详细生产情况
     */
    private List<ProductDetail> productDetails;


    @Data
    @Builder
    public static class ProductDetail {
        
        /**
         * 工艺工序
         */
        private Integer craftProcedureId;
        private String craftProcedureName;

        /**
         * 过站数
         */
        private Double crossingQuantity;

        /**
         * 不良数
         */
        private Double unqualifiedQuantity;

        /**
         * 近似排序
         */
        private Integer seq;
    }
}
