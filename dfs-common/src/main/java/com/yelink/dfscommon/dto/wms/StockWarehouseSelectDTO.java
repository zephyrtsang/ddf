package com.yelink.dfscommon.dto.wms;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/8/1 11:50
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class StockWarehouseSelectDTO {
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
     * 仓库编号
     */
    @Schema(description = "仓库编号")
    private String warehouseCode;
    /**
     * 仓库名称
     */
    @Schema(description = "仓库名称")
    private String warehouseName;
    /**
     * 多个仓库编号
     */
    @Schema(description = "多个仓库编号")
    private List<String> warehouseCodes;
    /**
     * 多个仓库id
     */
    @Schema(description = "多个仓库编号")
    private List<Integer> warehouseIds;
    /**
     * 库单状态
     */
    @Schema(description = "库单状态")
    private Integer state;
    /**
     * 库单状态，多个逗号分隔
     */
    @Schema(description = "库单状态，多个逗号分隔")
    private String states;

    /**
     * 库房类型
     */
    @Schema(description = "库房类型")
    private String warehouseType;

    /**
     * 库房类型，多个逗号分隔
     */
    @Schema(description = "库房类型，多个逗号分隔")
    private List<String> warehouseTypes;
}
