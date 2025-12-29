package com.yelink.dfscommon.dto.dfs;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Map;

/**
 * @Description: 产线报工参数
 * @Author: zengzhengfu
 * @Date: 2022/7/7
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class RuleSeqJumpDTO {

    /**
     * 关联单据map
     */
    @Schema(description = "relatedMap -- (如果归一方式只是按天归一,该字段可以不传) 归一方式查询的关联单据对象  \n" +
            "key为关联单号类型  value为关联单号（可以是生产工单号、销售订单号、制造单元类型编号、制造单元编号。。。多种单号）\n" +
            "目前支持的单号类型有：\n" +
            "workOrder : 生产工单 \n" +
            "productOrder : 生产订单 \n" +
            "lineModel : 制造单元类型 \n" +
            "line : 制造单元 \n" +
            "supplier : 供应商编码 \n" +
            "purchase : 采购订单 \n" +
            "purchaseReceipt : 采购收货 \n" +
            "purchaseBatch : 采购批次 \n" +
            "workOrderPackage : 生产工单+包装层级 \n")
    private Map<String, String> relatedMap;

    /**
     * 编码规则实例id
     */
    @Schema(description = "编码规则实例id", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer numberRulesId;

    /**
     * 批量跳跃序列号
     * @param jumpSize 跳跃大小
     */
    @Schema(description = "批量跳跃序列号")
    private Integer jumpSize;
}
