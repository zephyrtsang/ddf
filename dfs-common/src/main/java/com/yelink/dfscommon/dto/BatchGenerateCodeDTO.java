package com.yelink.dfscommon.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuang
 * @date 2022/6/21 15:26
 */

@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BatchGenerateCodeDTO {

    /**
     * 单号
     */
    @Schema(description = "单号")
    private String orderNumber;

    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

    /**
     * 特征参数skuId
     */
    @Schema(description = "特征参数skuId")
    private Integer skuId;

    /**
     * 计划数量
     */
    @Schema(description = "计划数量")
    private Double planQuantity;

    /**
     * 已生成数量
     */
    @Schema(description = "已生成数量")
    private Double existQuantity;

    /**
     * 生成数量
     */
    @Schema(description = "生成数量")
    private Double quantity;

    /**
     * 编码规则id
     */
    @Schema(description = "编码规则id")
    private Integer ruleId;

    /**
     * 关联类型 (1, "生产流水码", "productFlowCode"),
     *          (2, "生产成品码", "finishedProductCode"),
     *          (3, "采购单品码", "purchaseSingleProductCode"),
     *          (4, "订单流水码", "orderProductCode");
     */
    @Schema(description = "关联类型")
    private Integer type;

    /**
     * 产线编号
     */
    @Schema(description = "产线编号")
    private String lineCode;

    /**
     * 用户
     */
    @Schema(description = "用户")
    private String userName;

    /**
     * 产线模型编号
     */
    @Schema(description = "产线编号")
    private String lineModelCode;

    /**
     * 状态
     */
    private Integer orderState;

}
