package com.yelink.dfs.open.v1.locationMachine.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/10/27
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class FidNewestResultDTO {

    /**
     * 计划总数
     */
    @Schema(description = "计划总数")
    private Double planQuantity;

    /**
     * 投入数量
     */
    @Schema(description = "投入数量")
    private Double inputTotal;

    /**
     * 已完成数量
     */
    @Schema(description = "已完成数量")
    private Double finishCount;

    /**
     * 本工序过站数
     */
    @Schema(description = "本工序过站数")
    private Integer passCount;

    /**
     * 物料编号
     */
    @Schema(description = "物料编号")
    private String materialCode;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    private String materialName;

    /**
     * 物料规格
     */
    @Schema(description = "物料规格")
    private String standard;

    /**
     * 工单编号
     */
    @Schema(description = "工单编号")
    private String workOrderNumber;


    /**
     * 工单名称
     */
    @Schema(description = "工单名称")
    private String workOrderName;

    /**
     * 产线编号
     */
    @Schema(description = "产线编号")
    private String lineCode;

    /**
     * 产线名称
     */
    @Schema(description = "产线名称")
    private String lineName;
    /**
     * 工位编号
     */
    @Schema(description = "工位编号")
    private String fcode;

    /**
     * 工位名称
     */
    @Schema(description = "工位名称")
    private String fname;

    /**
     * 工序名称
     */
    @Schema(description = "工序名称")
    private String procedureName;

    /**
     * 工序别名
     */
    @Schema(description = "工序别名")
    private String alias;

    /**
     * 生产订单号
     */
    @Schema(description = "订单号，用逗号隔开")
    private String productOrderNumber;

    /**
     * 销售订单号
     */
    @Schema(description = "销售订单号")
    private String saleOrderNumber;


    /**
     * 维修数量
     */
    @Schema(description = "维修数量")
    private Integer maintainCount;
}
