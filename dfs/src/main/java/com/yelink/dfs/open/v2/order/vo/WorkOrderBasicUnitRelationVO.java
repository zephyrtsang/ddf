package com.yelink.dfs.open.v2.order.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 工单绑定的生产基本单元列表
 *
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderBasicUnitRelationVO {

    @Schema(description = "生产基本单元类型id（表示制造单元类型id/设备类型id/班组类型id）")
    private Integer productionBasicUnitTypeId;

    @Schema(description = "生产基本单元类型编码（表示制造单元类型编码/设备类型编码/班组类型编码）")
    private String productionBasicUnitTypeCode;

    @Schema(description = "生产基本单元类型名称（表示制造单元类型/设备类型/班组类型）")
    private String productionBasicUnitTypeName;

    @Schema(description = "生产基本单元id")
    private Integer productionBasicUnitId;

    @Schema(description = "生产基本单元编码")
    private String productionBasicUnitCode;

    @Schema(description = "生产基本单元名称")
    private String productionBasicUnitName;

    @Schema(description = "是否正在投产当前工单")
    private Boolean isProducing;

    @Schema(description = "被占用的工单号")
    private String occupiedWorkOrderNumber;

}