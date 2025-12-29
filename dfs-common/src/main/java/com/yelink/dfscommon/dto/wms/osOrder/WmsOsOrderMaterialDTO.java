package com.yelink.dfscommon.dto.wms.osOrder;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema
public class WmsOsOrderMaterialDTO {
    @NotEmpty
    @Schema(description = "物料编码")
    private String code;
    @Schema(description = "物料名称")
    private String name;
    @Schema(description = "物料规格")
    private String standard;
    @Schema(description = "计划数量")
    private BigDecimal planNum;
    @Schema(description = "实际数量")
    private BigDecimal actualNum;
    @Schema(description = "物料单位")
    private String company;
    @Schema(description = "仓库有无物料 0-无 1-有")
    private Integer warehouseHaveMaterial;
    @Schema(description = "物料扩展字段")
    private String extend;
    @Schema(description = "备注")
    private String remark;
}