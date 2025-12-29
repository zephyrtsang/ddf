package com.yelink.dfscommon.dto.wms;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 查询采购入库信息（采购订单维度）
 * @author shenzm
 * @Date 2023/1/2 11:50
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class StockInAndOutSelectCompleteDTO {
    /**
     * 当前页
     */
    @Schema(description = "当前页")
    private Integer current;
    /**
     * 每页显示条数
     */
    @Schema(description = "每页显示条数")
    private Integer size;
    /**
     * 出入库单号
     */
    @Schema(description = "出入库单号")
    private String inventoryOrderNumber;

    /**
     * 单据列表
     */
    @Schema(description = "关联单号")
    private String orderNumber;

    /**
     * 出入库类型
     */
    @Schema(description = "出入库类型")
    private String inOrOutType;

    /**
     * 关联订单号
     */
    @Schema(description = "关联订单号")
    private String purchaseCode;

    /**
     * 供应商编码
     */
    @Schema(description = "供应商编码")
    private String supplierCode;

    /**
     * 供应商名称
     */
    @Schema(description = "供应商名称")
    private String supplierName;

    /**
     * 入库单状态，多个逗号分隔
     */
    @Schema(description = "入库单状态，多个逗号分隔")
    private String states;
}
