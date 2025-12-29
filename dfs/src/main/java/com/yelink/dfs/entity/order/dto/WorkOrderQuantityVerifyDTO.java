package com.yelink.dfs.entity.order.dto;

import com.yelink.dfs.entity.product.CraftProcedureEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * 生产订单数量校验dto
 * @author sunwu
 * @Date 2022/11/4 14:59
 */
@Data
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WorkOrderQuantityVerifyDTO {

    /**
     * 生产订单编号
     */
    private String productOrderNumber;
    private String workOrderNumber;

    /**
     * 生产订单计划数量
     */
    private Double productOrderPlanQuantity;

    /**
     * 本次单据新增的物料数量
     */
    private Double addQuantity;

    /**
     * 本次单据关联的工艺工序列表
     */
    private List<CraftProcedureEntity> craftProcedureEntities;

}
