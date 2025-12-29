package com.yelink.dfscommon.dto.wms;

import com.yelink.dfscommon.dto.CommMaterialEntitySelectDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用于调拨单查询条件的对象
 *
 * @author zhuang
 * @Date 2022/8/15 11:18
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class StockTransferSelectDTO {

    /**
     * 调入仓库名称
     */
    @Schema(description = "调入仓库名称")
    private String inWarehouseName;

    /**
     * 调出仓库名称
     */
    @Schema(description = "调出仓库名称")
    private String outWarehouseName;

    /**
     * 审批人
     */
    @Schema(description = "审批人")
    private String approver;

    /**
     * 实际调拨开始时间
     */
    @Schema(description = "实际调拨开始时间")
    private String startTime;

    /**
     * 实际调拨结束时间
     */
    @Schema(description = "实际调拨结束时间")
    private String endTime;

    /**
     * 当前页
     */
    @Schema(description = "当前页")
    private Integer current;

    /**
     * 当前页大小
     */
    @Schema(description = "当前页大小")
    private Integer size;

    /**
     * 物料字段
     */
    @Schema(description = "物料字段")
    private CommMaterialEntitySelectDTO materialFields;

}
