package com.yelink.dfscommon.dto.wms;

import com.yelink.dfscommon.dto.CommMaterialEntitySelectDTO;
import com.yelink.dfscommon.dto.CommSelectPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/8/4 20:12
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class StockInventorySelectDTO extends CommSelectPageDTO {
    /**
     * 仓库编码
     */
    @Schema(description = "仓库编码")
    private String warehouseCode;
    /**
     * 仓库id
     */
    @Schema(description = "仓库id")
    private Integer warehouseId;
    /**
     * 库位编码
     */
    @Schema(description = "库位编码")
    private String stockLocationNum;
    /**
     * 物料编码
     */
    @Schema(description = "物料编码")
    private String materialCode;

    /**
     * 物料名称
     */
    @Schema(description = "物料名称")
    private String materialName;
    /**
     * 多个物料编码
     */
    @Schema(description = "多个物料编码")
    private List<String> materialCodes;
    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    private CommMaterialEntitySelectDTO materialFields;

    /**
     * 仓库类型
     */
    @Schema(description = "仓库类型")
    private String warehouseType;

    /**
     * 仓库权限
     */
    @Schema(description = "仓库权限")
    private Boolean isWarehouseJurisdiction;

    /**
     * 当前登陆人
     */
    @Schema(description = "当前登陆人")
    private String userName;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remarks;

    @Schema(description = "业务单元编码")
    private String businessUnitCode;
}
